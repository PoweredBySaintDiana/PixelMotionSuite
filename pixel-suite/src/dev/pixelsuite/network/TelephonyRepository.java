package dev.pixelsuite.network;

import android.app.ActivityManager;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;
import android.os.UserManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import java.nio.charset.StandardCharsets;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Runs inside SystemUI, using SystemUI's granted privileged phone permissions.
 * Call every public operation on a background thread. Only USER policy is changed.
 */
public final class TelephonyRepository {
    private static final int REASON_USER = TelephonyManager.ALLOWED_NETWORK_TYPES_REASON_USER;
    private static final String PREFS_NAME = "pixel_network_tile_original_v1";
    private static final Object WRITE_LOCK = new Object();

    private final Context context;
    private final SubscriptionManager subscriptions;
    private final TelephonyManager baseTelephony;
    private final SharedPreferences preferences;

    public TelephonyRepository(Context context) {
        Context appContext = context.getApplicationContext();
        if (appContext == null) appContext = context;
        this.context = appContext;
        Context storage = appContext.createDeviceProtectedStorageContext();
        subscriptions = appContext.getSystemService(SubscriptionManager.class);
        baseTelephony = appContext.getSystemService(TelephonyManager.class);
        if (subscriptions == null || baseTelephony == null) {
            throw new IllegalStateException("系统未提供蜂窝网络服务");
        }
        preferences = storage.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static final class SimInfo {
        public final int id;
        public final int slot;
        public final String label;

        SimInfo(int id, int slot, String label) {
            this.id = id;
            this.slot = slot;
            this.label = label;
        }
    }

    public static final class Snapshot {
        public final int subId;
        public final long allowedMask;
        /** -1 means the hardware capability query was unavailable; 0 means none. */
        public final long supportedMask;
        public final boolean hasOriginal;
        public final long savedOriginalMask;

        Snapshot(int subId, long allowedMask, long supportedMask,
                 boolean hasOriginal, long savedOriginalMask) {
            this.subId = subId;
            this.allowedMask = allowedMask;
            this.supportedMask = supportedMask;
            this.hasOriginal = hasOriginal;
            this.savedOriginalMask = savedOriginalMask;
        }

        public String label() {
            return NetworkModes.classify(allowedMask);
        }

        public boolean supports(NetworkModes.Mode mode) {
            return mode.supports(supportedMask);
        }
    }

    public List<SimInfo> getActiveSims() {
        requireWorkerThread();
        List<SubscriptionInfo> active = subscriptions.getActiveSubscriptionInfoList();
        if (active == null || active.isEmpty()) return Collections.emptyList();
        List<SimInfo> result = new ArrayList<>();
        for (SubscriptionInfo info : active) {
            if (!SubscriptionManager.isValidSubscriptionId(info.getSubscriptionId())) continue;
            int slot = info.getSimSlotIndex();
            String name = text(info.getDisplayName());
            if (name.length() == 0) name = text(info.getCarrierName());
            String slotName = slot >= 0 ? "SIM " + (slot + 1) : "SIM";
            result.add(new SimInfo(info.getSubscriptionId(), slot,
                    name.length() == 0 ? slotName : slotName + " · " + name));
        }
        Collections.sort(result, new Comparator<SimInfo>() {
            @Override public int compare(SimInfo first, SimInfo second) {
                int bySlot = Integer.compare(first.slot, second.slot);
                return bySlot != 0 ? bySlot : Integer.compare(first.id, second.id);
            }
        });
        return Collections.unmodifiableList(result);
    }

    /** Uses the current data SIM, with the only active SIM as a fallback. */
    public int getDefaultSubId() {
        requireWorkerThread();
        int current = SubscriptionManager.getDefaultDataSubscriptionId();
        List<SimInfo> active = getActiveSims();
        for (SimInfo info : active) if (info.id == current) return current;
        return active.size() == 1 ? active.get(0).id : SubscriptionManager.INVALID_SUBSCRIPTION_ID;
    }

    public Snapshot read(int subId) {
        requireWorkerThread();
        synchronized (WRITE_LOCK) {
            SubscriptionInfo info = requireActive(subId);
            TelephonyManager telephony = forSubscription(subId);
            String identity = identityOrNull(info, telephony);
            return snapshot(subId, telephony, identity);
        }
    }

    public Snapshot apply(int subId, NetworkModes.Mode mode) {
        requireWorkerThread();
        if (mode == null) throw new IllegalArgumentException("未选择网络模式");
        synchronized (WRITE_LOCK) {
            requireWriteAllowed();
            SubscriptionInfo info = requireActive(subId);
            TelephonyManager telephony = forSubscription(subId);
            String identity = requireIdentity(info, telephony);
            long previous = allowedMask(telephony);
            long supported = supportedMask(telephony);
            long target = mode.supportedMask(supported);
            if (NetworkModes.normalize(previous) == NetworkModes.normalize(target)) {
                return snapshot(subId, telephony, identity);
            }

            String key = prefix(subId);
            if (!hasOriginal(key, identity)) {
                // commit is deliberately synchronous: never change the radio if saving fails.
                boolean saved = preferences.edit()
                        .putString(key + "identity", identity)
                        .putLong(key + "mask", previous)
                        .commit();
                if (!saved) throw new IllegalStateException("无法保存原网络设置，已取消切换");
            }
            verifyIdentity(subId, telephony, identity);
            requireWriteAllowed();
            telephony.setAllowedNetworkTypesForReason(REASON_USER, target);
            verifyIdentity(subId, telephony, identity);
            long actual = allowedMask(telephony);
            if (NetworkModes.normalize(actual) != NetworkModes.normalize(target)) {
                throw new IllegalStateException("系统未确认目标网络模式，原设置已保留，可选择恢复");
            }
            return snapshot(subId, telephony, identity);
        }
    }

    public Snapshot restore(int subId) {
        requireWorkerThread();
        synchronized (WRITE_LOCK) {
            requireWriteAllowed();
            SubscriptionInfo info = requireActive(subId);
            TelephonyManager telephony = forSubscription(subId);
            String identity = requireIdentity(info, telephony);
            String key = prefix(subId);
            if (!hasOriginal(key, identity)) {
                throw new IllegalStateException("这张 SIM 没有可恢复的原网络设置");
            }
            long original = preferences.getLong(key + "mask", 0L);
            if (original <= 0L) throw new IllegalStateException("保存的原设置无效，已取消恢复");
            verifyIdentity(subId, telephony, identity);
            requireWriteAllowed();
            telephony.setAllowedNetworkTypesForReason(REASON_USER, original);
            verifyIdentity(subId, telephony, identity);
            long actual = allowedMask(telephony);
            if (NetworkModes.normalize(actual) != NetworkModes.normalize(original)) {
                throw new IllegalStateException("系统未确认恢复结果，恢复记录已保留");
            }
            if (!preferences.edit().remove(key + "identity").remove(key + "mask").commit()) {
                throw new IllegalStateException("原网络设置已恢复，但无法清除恢复记录");
            }
            return snapshot(subId, telephony, identity);
        }
    }

    private Snapshot snapshot(int subId, TelephonyManager telephony, String identity) {
        String key = prefix(subId);
        boolean saved = hasOriginal(key, identity);
        return new Snapshot(subId, allowedMask(telephony), supportedMask(telephony),
                saved, saved ? preferences.getLong(key + "mask", 0L) : 0L);
    }

    private boolean hasOriginal(String key, String identity) {
        return identity != null && preferences.contains(key + "mask")
                && identity.equals(preferences.getString(key + "identity", null))
                && preferences.getLong(key + "mask", 0L) > 0L;
    }

    private SubscriptionInfo requireActive(int subId) {
        if (!SubscriptionManager.isValidSubscriptionId(subId)) {
            throw new IllegalStateException("请先选择有效的 SIM");
        }
        SubscriptionInfo info = subscriptions.getActiveSubscriptionInfo(subId);
        if (info == null) throw new IllegalStateException("所选 SIM 已停用或移除，请重新打开菜单");
        return info;
    }

    private TelephonyManager forSubscription(int subId) {
        return baseTelephony.createForSubscriptionId(subId);
    }

    private long allowedMask(TelephonyManager telephony) {
        long mask = telephony.getAllowedNetworkTypesForReason(REASON_USER);
        if (mask <= 0L) throw new IllegalStateException("无法读取有效的原网络设置");
        return mask;
    }

    private long supportedMask(TelephonyManager telephony) {
        try {
            Method method = TelephonyManager.class.getMethod("getSupportedRadioAccessFamily");
            Object value = method.invoke(telephony);
            if (!(value instanceof Number)) return -1L;
            long mask = ((Number) value).longValue();
            return mask < 0L ? -1L : NetworkModes.normalize(mask);
        } catch (ReflectiveOperationException | SecurityException | LinkageError unavailable) {
            // Query failure is different from a confirmed lack of support.
            return -1L;
        }
    }

    private void verifyIdentity(int subId, TelephonyManager telephony, String expected) {
        String current = requireIdentity(requireActive(subId), telephony);
        if (!expected.equals(current)) {
            throw new IllegalStateException("SIM 已发生变化，已停止操作，请重新打开菜单");
        }
    }

    private String requireIdentity(SubscriptionInfo info, TelephonyManager telephony) {
        String identity = identityOrNull(info, telephony);
        if (identity == null) {
            throw new IllegalStateException("无法识别此 SIM，不能安全保存或恢复原网络设置");
        }
        return identity;
    }

    private String identityOrNull(SubscriptionInfo info, TelephonyManager telephony) {
        String iccid;
        try {
            iccid = text(info.getIccId());
        } catch (SecurityException unavailable) {
            iccid = "";
        }
        if (iccid.length() == 0) {
            try {
                iccid = text(telephony.getSimSerialNumber());
            } catch (SecurityException ignored) {
                // A missing stable identity must never permit restoration to a reused subId.
                return null;
            }
        }
        if (iccid.length() == 0) return null;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(iccid.getBytes(StandardCharsets.UTF_8));
            char[] hex = "0123456789abcdef".toCharArray();
            StringBuilder result = new StringBuilder(hash.length * 2);
            for (byte value : hash) {
                int unsigned = value & 0xff;
                result.append(hex[unsigned >>> 4]).append(hex[unsigned & 0x0f]);
            }
            return result.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("系统缺少 SHA-256，已取消 SIM 识别", impossible);
        }
    }

    private static String prefix(int subId) {
        return "sub." + subId + ".";
    }

    /** Rechecked next to each write, since a queued operation may outlive its menu. */
    private void requireWriteAllowed() {
        try {
            Method method = ActivityManager.class.getMethod("getCurrentUser");
            Object value = method.invoke(null);
            if (!(value instanceof Integer) || ((Integer) value).intValue() != 0) {
                throw new IllegalStateException("仅支持在主用户中更改蜂窝网络设置");
            }
        } catch (ReflectiveOperationException | SecurityException | LinkageError unavailable) {
            throw new IllegalStateException("无法确认当前用户，已取消网络操作", unavailable);
        }
        KeyguardManager keyguard = context.getSystemService(KeyguardManager.class);
        if (keyguard == null || keyguard.isKeyguardLocked()) {
            throw new IllegalStateException("请先解锁设备，再更改网络设置");
        }
        UserManager users = context.getSystemService(UserManager.class);
        if (users == null || users.hasUserRestriction(UserManager.DISALLOW_CONFIG_MOBILE_NETWORKS)) {
            throw new IllegalStateException("当前用户或设备管理员禁止更改蜂窝网络设置");
        }
    }

    private static String text(CharSequence value) {
        return value == null ? "" : value.toString().trim();
    }

    private static void requireWorkerThread() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            throw new IllegalStateException("蜂窝网络操作必须在后台线程执行");
        }
    }
}
