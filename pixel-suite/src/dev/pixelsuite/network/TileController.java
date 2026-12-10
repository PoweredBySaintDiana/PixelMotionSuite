package dev.pixelsuite.network;

import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.widget.AdapterView;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import de.robv.android.xposed.XposedHelpers;

final class TileController {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "PixelNetworkTile-radio"); thread.setDaemon(true); return thread;
    });
    private final WeakReference<Object> tile;
    private final Context context;
    private final Object icon;
    private final Map<String, Object> networkIcons = new HashMap<>();
    private final boolean owner;
    private final AtomicBoolean refreshing = new AtomicBoolean();
    private volatile boolean destroyed, listening, busy;
    private volatile int selectedSubId = -1;
    private volatile String subtitle = "长按选择网络制式";
    private volatile String networkLabel = "读取中";
    private volatile String allowedLabel = "";
    private volatile boolean hasSim;
    private TelephonyRepository repository; // Access only on WORKER.
    private NetworkMonitor monitor; // Access only on WORKER.
    private AlertDialog menu, confirmation; // Access only on MAIN.
    private LinearLayout menuHost;
    private boolean menuLoading;
    private int menuRequest;

    TileController(Object tile, Context context, Object icon, boolean owner) {
        this.tile = new WeakReference<>(tile); this.context = context; this.icon = icon; this.owner = owner;
        if (!owner) subtitle = "仅主用户可用";
    }

    void start() { refresh(); }

    void setListening(boolean value) {
        listening = value;
        WORKER.execute(() -> {
            if (destroyed || !listening) {
                if (monitor != null) monitor.stop();
            } else if (owner) {
                monitor().start(); refresh();
            }
        });
    }

    void destroy() {
        destroyed = true; listening = false;
        WORKER.execute(() -> { if (monitor != null) monitor.stop(); });
        MAIN.post(() -> {
            menuRequest++;
            if (confirmation != null) confirmation.dismiss();
            if (menu != null) menu.dismiss();
        });
    }

    String tileLabel() { return owner ? "网络 · " + networkLabel : "网络模式"; }

    private synchronized Object currentIcon() {
        String label = networkLabel;
        if (!("2G".equals(label) || "3G".equals(label) || "4G".equals(label)
                || "4G+".equals(label) || "5G".equals(label) || "5G+".equals(label))) return icon;
        Object result = networkIcons.get(label);
        if (result == null) {
            try { result = SystemUiHook.networkIcon(context, label); networkIcons.put(label, result); }
            catch (Throwable error) { SystemUiHook.log(error); return icon; }
        }
        return result;
    }

    void renderState(Object state) {
        Object currentIcon = currentIcon();
        SystemUiHook.setField(state, "label", tileLabel());
        SystemUiHook.setField(state, "secondaryLabel", busy ? "正在应用…" : subtitle);
        SystemUiHook.setField(state, "contentDescription", "网络模式，当前网络：" + networkLabel + "，" + subtitle + "，长按选择制式");
        SystemUiHook.setField(state, "stateDescription", "当前网络：" + networkLabel + "，允许制式：" + allowedLabel);
        SystemUiHook.setField(state, "icon", currentIcon);
        SystemUiHook.setField(state, "iconSupplier", (Supplier<Object>) () -> currentIcon);
        SystemUiHook.setField(state, "state", owner ? (hasSim ? 2 : 1) : 0);
        SystemUiHook.setField(state, "handlesLongClick", true);
        SystemUiHook.setField(state, "hasLongClickEffect", true);
        SystemUiHook.setField(state, "handlesSecondaryClick", false);
        SystemUiHook.setField(state, "dualTarget", false);
        SystemUiHook.setField(state, "isTransient", busy);
        SystemUiHook.setField(state, "expandedAccessibilityClassName", Button.class.getName());
    }

    void openMenu(Object expandable) {
        MAIN.post(() -> {
            Object source = isLocked() ? null : expandable;
            withUnlocked(() -> {
                if (destroyed || menuLoading || (menu != null && menu.isShowing())) return;
                if (!owner) { toast("仅主用户可修改蜂窝网络模式"); return; }
                if (busy) { toast("正在切换，请稍候"); return; }
                loadMenu(selectedSubId, source);
            });
        });
    }

    private TelephonyRepository repo() {
        if (repository == null) repository = new TelephonyRepository(context);
        return repository;
    }

    private NetworkMonitor monitor() {
        if (monitor == null) monitor = new NetworkMonitor(context, WORKER, new NetworkMonitor.Listener() {
            @Override public void onNetworkChanged(int subId, String label) {
                if (destroyed || !listening || subId != selectedSubId || label.equals(networkLabel)) return;
                networkLabel = label; refreshTile();
            }
            @Override public void onSubscriptionsChanged() { refresh(); }
        });
        return monitor;
    }

    private static int choose(List<TelephonyRepository.SimInfo> sims, int preferred, int defaultId) {
        for (TelephonyRepository.SimInfo sim : sims) if (sim.id == preferred) return preferred;
        for (TelephonyRepository.SimInfo sim : sims) if (sim.id == defaultId) return defaultId;
        return sims.isEmpty() ? -1 : sims.get(0).id;
    }

    private void refresh() {
        if (destroyed || busy || !owner || !refreshing.compareAndSet(false, true)) return;
        WORKER.execute(() -> {
            try {
                if (destroyed) return;
                List<TelephonyRepository.SimInfo> sims = repo().getActiveSims();
                int id = choose(sims, selectedSubId, repo().getDefaultSubId());
                if (id < 0) {
                    selectedSubId = -1; hasSim = false; networkLabel = "无 SIM";
                    subtitle = "未检测到可用 SIM"; allowedLabel = "";
                } else {
                    if (selectedSubId != id) networkLabel = "读取中";
                    selectedSubId = id; hasSim = true; subtitle = simLabel(sims, id);
                    try { allowedLabel = repo().read(id).label(); }
                    catch (Throwable error) { allowedLabel = "读取失败"; SystemUiHook.log(error); }
                }
                if (monitor != null) monitor.select(id);
            } catch (Throwable error) {
                networkLabel = "读取失败"; subtitle = "长按重试"; SystemUiHook.log(error);
            } finally {
                refreshing.set(false); refreshTile();
            }
        });
    }

    private void loadMenu(int preferred) {
        loadMenu(preferred, null);
    }

    private void loadMenu(int preferred, Object source) {
        if (destroyed) return;
        menuLoading = true;
        int request = ++menuRequest;
        WORKER.execute(() -> {
            try {
                List<TelephonyRepository.SimInfo> sims = repo().getActiveSims();
                int id = choose(sims, preferred, repo().getDefaultSubId());
                TelephonyRepository.Snapshot snapshot = id >= 0 ? repo().read(id) : null;
                MAIN.post(() -> {
                    if (request != menuRequest || destroyed) return;
                    menuLoading = false;
                    if (isLocked()) { toast("请解锁后重新打开菜单"); return; }
                    if (selectedSubId != id) networkLabel = "读取中";
                    selectedSubId = id; subtitle = id >= 0 ? simLabel(sims, id) : "未检测到可用 SIM";
                    hasSim = id >= 0; allowedLabel = snapshot == null ? "" : snapshot.label();
                    WORKER.execute(() -> { if (!destroyed && monitor != null) monitor.select(selectedSubId); });
                    refreshTile();
                    try { showMenu(sims, snapshot, source); }
                    catch (Throwable error) { SystemUiHook.log(error); toast("无法打开菜单，请查看 LSPosed 日志"); }
                });
            } catch (Throwable error) {
                MAIN.post(() -> {
                    if (request != menuRequest || destroyed) return;
                    menuLoading = false; toastError(error);
                });
            }
        });
    }

    private void showMenu(List<TelephonyRepository.SimInfo> sims, TelephonyRepository.Snapshot snapshot, Object source) {
        if (menu == null || !menu.isShowing()) {
            menu = SystemUiHook.newDialog(context);
            menuHost = new LinearLayout(context);
            menuHost.setOrientation(LinearLayout.VERTICAL);
            menu.setView(menuHost);
            menu.setTitle("网络模式");
            menu.setButton(DialogInterface.BUTTON_NEGATIVE, "关闭", (d, w) -> {});
            menu.setOnDismissListener(d -> { menuRequest++; menuLoading = false; menu = null; menuHost = null; });
        }
        LinearLayout body = new LinearLayout(context); body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(24), dp(8), dp(24), dp(8));
        ScrollView scroll = new ScrollView(context); scroll.addView(body);
        if (snapshot == null) {
            text(body, "未检测到可用 SIM。请插卡或启用 SIM 后重试。");
        } else {
            Spinner picker = new Spinner(context);
            String[] names = new String[sims.size()]; int selection = 0;
            for (int i = 0; i < sims.size(); i++) {
                names[i] = sims.get(i).label;
                if (sims.get(i).id == snapshot.subId) selection = i;
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            picker.setAdapter(adapter); picker.setSelection(selection); body.addView(picker);
            picker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(AdapterView<?> p, View v, int position, long id) {
                    if (position < sims.size() && sims.get(position).id != selectedSubId && !menuLoading)
                        loadMenu(sims.get(position).id);
                }
                @Override public void onNothingSelected(AdapterView<?> p) {}
            });
            text(body, "当前允许：" + snapshot.label() + "\n选择的 SIM 仅决定操作对象，不改变默认上网卡。");
            RadioGroup choices = new RadioGroup(context);
            for (NetworkModes.Mode mode : NetworkModes.Mode.values()) {
                RadioButton button = new RadioButton(context); button.setText(mode.label);
                button.setId(View.generateViewId());
                boolean supported = snapshot.supports(mode);
                button.setEnabled(supported);
                if (!supported) button.setText(mode.label + "（设备不支持）");
                button.setMinHeight(dp(48)); choices.addView(button);
                if (supported && NetworkModes.normalize(snapshot.allowedMask) == mode.supportedMask(snapshot.supportedMask))
                    choices.check(button.getId());
                button.setOnClickListener(v -> chooseMode(snapshot.subId, mode));
            }
            body.addView(choices);
            Button restore = new Button(context); restore.setText("恢复此 SIM 的原设置");
            restore.setEnabled(snapshot.hasOriginal);
            restore.setOnClickListener(v -> submit(snapshot.subId, null)); body.addView(restore);
            text(body, "5G/4G 保留 LTE，兼容 NSA。仅 5G 需要 SA，可能无服务。仅 3G 在退网地区可能无服务。\n这里显示允许制式；实际连接受运营商和信号影响。");
        }
        menuHost.removeAllViews(); menuHost.addView(scroll);
        if (!menu.isShowing()) SystemUiHook.showMenu(menu, source);
    }

    private void chooseMode(int subId, NetworkModes.Mode mode) {
        if (menuLoading || busy || subId != selectedSubId || destroyed) return;
        try {
        if (confirmation != null && confirmation.isShowing()) return;
        if (mode == NetworkModes.Mode.THREE_G || mode == NetworkModes.Mode.FIVE_G_SA) {
            confirmation = SystemUiHook.newDialog(context);
            confirmation.setTitle("切换为" + mode.label + "？");
            confirmation.setMessage(mode == NetworkModes.Mode.FIVE_G_SA
                    ? "仅 5G 需要运营商支持 SA，NSA 网络无法使用，可能导致无服务。可再次打开磁贴恢复原设置。"
                    : "当地运营商若已关闭 3G，切换后可能无服务。可再次打开磁贴恢复原设置。");
            confirmation.setOnCancelListener(d -> { if (menu != null && !destroyed) loadMenu(subId); });
            confirmation.setButton(DialogInterface.BUTTON_NEGATIVE, "取消", (d, w) -> {
                if (menu != null && !destroyed) loadMenu(subId);
            });
            confirmation.setButton(DialogInterface.BUTTON_POSITIVE, "切换", (d, w) -> submit(subId, mode));
            confirmation.show();
        } else submit(subId, mode);
        } catch (Throwable error) { toastError(error); }
    }

    private void submit(int subId, NetworkModes.Mode mode) {
        if (menuLoading || subId != selectedSubId) return;
        withUnlocked(() -> {
            if (busy || destroyed || menuLoading || subId != selectedSubId) return;
            busy = true; refreshTile();
            if (menu != null) menu.dismiss();
            WORKER.execute(() -> {
                try {
                    if (destroyed || isLocked()) throw new IllegalStateException("请解锁后重试");
                    TelephonyRepository.Snapshot result = mode == null ? repo().restore(subId) : repo().apply(subId, mode);
                    allowedLabel = result.label(); selectedSubId = subId;
                    MAIN.post(() -> { if (!destroyed) toast(mode == null ? "已恢复原设置" : "已设置允许制式：" + result.label()); });
                } catch (Throwable error) {
                    MAIN.post(() -> { if (!destroyed) toastError(error); });
                } finally {
                    busy = false; refreshTile(); refresh();
                }
            });
        });
    }

    private boolean isLocked() {
        KeyguardManager keyguard = context.getSystemService(KeyguardManager.class);
        return keyguard == null || keyguard.isKeyguardLocked();
    }

    private void withUnlocked(Runnable action) {
        try {
        if (destroyed) return;
        if (!isLocked()) { action.run(); return; }
        Object current = tile.get();
        Object starter = current == null ? null : SystemUiHook.field(current, "mActivityStarter");
        if (starter != null) {
            try {
                XposedHelpers.callMethod(starter, "postQSRunnableDismissingKeyguard", (Runnable) () ->
                    MAIN.post(() -> {
                        try { if (!destroyed && !isLocked()) action.run(); }
                        catch (Throwable error) { toastError(error); }
                    }));
                return;
            } catch (Throwable error) { SystemUiHook.log(error); }
        }
        toast("请先解锁手机，再打开网络模式菜单");
        } catch (Throwable error) { toastError(error); }
    }

    private void refreshTile() {
        if (destroyed) return;
        Object current = tile.get();
        if (current != null) {
            try { XposedHelpers.callMethod(current, "refreshState"); }
            catch (Throwable error) { SystemUiHook.log(error); }
        }
    }
    private int dp(int value) { return (int) (value * context.getResources().getDisplayMetrics().density + .5f); }
    private void text(LinearLayout body, String value) {
        TextView text = new TextView(context); text.setText(value); text.setTextSize(14);
        text.setPadding(0, dp(12), 0, dp(12)); body.addView(text);
    }
    private static String simLabel(List<TelephonyRepository.SimInfo> sims, int id) {
        for (TelephonyRepository.SimInfo sim : sims) if (sim.id == id) return sim.label;
        return "SIM";
    }
    private void toast(String message) {
        try { Toast.makeText(context, message, Toast.LENGTH_LONG).show(); }
        catch (Throwable error) { SystemUiHook.log(error); }
    }
    private void toastError(Throwable error) {
        SystemUiHook.log(error);
        String message = error instanceof SecurityException ? "系统未授予切换权限，请查看 LSPosed 日志" : error.getMessage();
        toast(message == null || message.trim().isEmpty() ? "操作失败，请查看 LSPosed 日志" : message);
    }
}
