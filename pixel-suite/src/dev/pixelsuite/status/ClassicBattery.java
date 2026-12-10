package dev.pixelsuite.status;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.WeakHashMap;

/** Android 17 phone status bar adapter for the extracted Android 10 ThemedBatteryDrawable. */
public final class ClassicBattery {
    private static final String VIEW = "com.android.systemui.statusbar.pipeline.shared.ui.view.";
    private static final String PERCENT = "status_bar_show_battery_percent";
    private static final String USER_SWITCHED = "android.intent.action.USER_SWITCHED";
    // A row owns children whose parent is the map key: values must also be weak.
    private static final WeakHashMap<View, WeakReference<Session>> SESSIONS = new WeakHashMap<>();
    private static boolean installed;
    private static boolean warned;
    private static volatile Api activeApi;

    private ClassicBattery() { }

    public static synchronized void install(ClassLoader loader) {
        if (installed) return;
        // The Android 17 home status bar composes its battery directly; the
        // bindable view adapter below is only a compatibility path.
        ClassicBatteryCompose.install(loader);
        try {
            final Api api = new Api(loader);
            activeApi = api;
            // Do not retry partially registered hooks. Install the entry hook last.
            installed = true;
            XposedBridge.hookMethod(api.setVisibleState, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Session session = session(p.thisObject);
                    if (!p.hasThrowable() && session != null) session.visibility();
                }
            });
            XposedBridge.hookMethod(api.darkChanged, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Session session = session(p.thisObject);
                    if (p.hasThrowable() || session == null) return;
                    session.areas = new ArrayList<>((Collection<?>) p.args[0]);
                    session.rawTint = (Integer) p.args[1];
                    session.refresh();
                }
            });
            XposedBridge.hookMethod(api.staticColor, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Session session = session(p.thisObject);
                    if (p.hasThrowable() || session == null) return;
                    session.areas = null;
                    session.rawTint = (Integer) p.args[0];
                    session.refresh();
                }
            });
            // setVisibleState updates a flow; this collector later changes the actual
            // Compose/dot visibility. Observe both ends without replacing the binding.
            XposedBridge.hookMethod(api.visibilityEmission, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.hasThrowable()) return;
                    try {
                        Session session = session(api.emissionTarget.get(p.thisObject));
                        if (session != null) session.visibility();
                    } catch (Throwable error) { warn(error); }
                }
            });
            XC_MethodHook batteryChanged = new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (!p.hasThrowable()) api.capture(p.thisObject);
                }
            };
            // Observe the existing controller's callback dispatch and broadcast/demo
            // boundaries. Never create another controller, receiver for battery, or poll.
            for (Method method : api.batteryEvents) XposedBridge.hookMethod(method, batteryChanged);
            for (Constructor<?> constructor : api.controller.getDeclaredConstructors())
                XposedBridge.hookMethod(constructor, batteryChanged);
            XposedBridge.hookMethod(api.init, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.hasThrowable() || !"battery".equals(p.args[0])
                            || !(p.thisObject instanceof FrameLayout) || session(p.thisObject) != null) return;
                    FrameLayout host = (FrameLayout) p.thisObject;
                    Session session = new Session(api, host);
                    synchronized (SESSIONS) { SESSIONS.put(host, new WeakReference<>(session)); }
                    host.addOnAttachStateChangeListener(session);
                    if (host.isAttachedToWindow()) session.onViewAttachedToWindow(host);
                }
            });
        } catch (Throwable error) { warn(error); }
    }

    private static Session session(Object view) {
        synchronized (SESSIONS) {
            WeakReference<Session> reference = SESSIONS.get(view);
            return reference == null ? null : reference.get();
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Method method(Class<?> type, String name, Class<?>... args) throws NoSuchMethodException {
        Method method = type.getDeclaredMethod(name, args);
        method.setAccessible(true);
        return method;
    }

    private static Method optional(Class<?> type, String name, Class<?>... args) {
        try { return method(type, name, args); }
        catch (NoSuchMethodException ignored) { return null; }
    }

    private static synchronized void warn(Throwable error) {
        if (warned) return;
        warned = true;
        Log.w("PixelClassicBattery", "Battery adapter unavailable; retaining native battery", error);
    }

    /** Check the entire attached ancestry: keyguard/QS can also have a statusIcons ID. */
    private static boolean statusBarHost(View host) {
        boolean allowed = false;
        for (ViewParent parent = host.getParent(); parent instanceof View; parent = parent.getParent()) {
            View ancestor = (View) parent;
            for (Class<?> type = ancestor.getClass(); type != null; type = type.getSuperclass()) {
                String name = type.getName();
                if (name.contains("Keyguard") || name.startsWith("com.android.systemui.qs.")
                        || name.contains("QuickStatusBarHeader") || name.contains("ShadeHeader")
                        || name.startsWith("com.android.systemui.statusbar.events.")) return false;
                if (name.equals("com.android.systemui.statusbar.phone.PhoneStatusBarView")) allowed = true;
            }
            if (ancestor.getId() == View.NO_ID) continue;
            try {
                String id = ancestor.getResources().getResourceEntryName(ancestor.getId());
                if (id.equals("keyguard_status_bar") || id.equals("qs_header")
                        || id.equals("shade_header") || id.equals("quick_qs_panel")) return false;
                if (id.equals("statusIcons")) allowed = true;
            } catch (android.content.res.Resources.NotFoundException ignored) { }
        }
        return allowed;
    }

    static State batteryState() { return activeApi == null ? null : activeApi.state; }

    static final class State {
        final int level;
        final boolean charging, powerSave, unknown, received;

        State(int level, boolean charging, boolean powerSave, boolean unknown, boolean received) {
            this.level = level;
            this.charging = charging;
            this.powerSave = powerSave;
            this.unknown = unknown;
            this.received = received;
        }

        boolean same(State other) {
            return level == other.level && charging == other.charging && powerSave == other.powerSave
                    && unknown == other.unknown && received == other.received;
        }
    }

    private static final class Api implements Runnable {
        final Class<?> controller;
        final Method init, getVisibleState, setVisibleState, darkChanged, staticColor, tint, visibilityEmission;
        final Method getIntForUser, observeForUser;
        final Field compose, dot, emissionTarget, level, charging, powerSave, unknown, received;
        final Method[] batteryEvents;
        final Handler main = new Handler(Looper.getMainLooper());
        volatile State state = new State(-1, false, false, false, false);
        boolean pending;

        Api(ClassLoader loader) throws ReflectiveOperationException {
            Class<?> single = Class.forName(VIEW + "SingleBindableStatusBarComposeIconView", false, loader);
            Class<?> modern = Class.forName(VIEW + "ModernStatusBarView", false, loader);
            Class<?> function = Class.forName("kotlin.jvm.functions.Function0", false, loader);
            init = method(single, "initView", String.class, function);
            compose = field(single, "composeView");
            dot = field(single, "dotView");
            getVisibleState = method(modern, "getVisibleState");
            setVisibleState = method(modern, "setVisibleState", int.class, boolean.class);
            darkChanged = method(modern, "onDarkChangedWithContrast", ArrayList.class, int.class, int.class);
            staticColor = method(modern, "setStaticDrawableColor", int.class, int.class);
            Class<?> dispatcher = Class.forName("com.android.systemui.plugins.DarkIconDispatcher", false, loader);
            tint = method(dispatcher, "getTint", Collection.class, View.class, int.class);
            Class<?> collector = Class.forName(VIEW + "SingleBindableStatusBarComposeIconView"
                    + "$Companion$withDefaultBinding$1$1$1$1", false, loader);
            visibilityEmission = method(collector, "emit", Object.class,
                    Class.forName("kotlin.coroutines.Continuation", false, loader));
            emissionTarget = field(collector, "$shouldBeVisibleLatestVal");
            controller = Class.forName("com.android.systemui.statusbar.policy.BatteryControllerImpl", false, loader);
            level = field(controller, "mLevel");
            charging = field(controller, "mCharging");
            powerSave = field(controller, "mPowerSave");
            unknown = field(controller, "mStateUnknown");
            received = field(controller, "mHasReceivedBattery");
            batteryEvents = new Method[] {
                method(controller, "onReceive", Context.class, Intent.class),
                method(controller, "fireBatteryLevelChanged"),
                method(controller, "firePowerSaveChanged"),
                method(controller, "fireBatteryUnknownStateChanged"),
                method(controller, "dispatchDemoCommand", Bundle.class, String.class),
                method(controller, "addCallback", Object.class),
                method(controller, "updatePowerSave"),
                method(controller, "onDemoModeFinished")
            };
            getIntForUser = optional(Settings.System.class, "getIntForUser",
                    ContentResolver.class, String.class, int.class, int.class);
            observeForUser = optional(ContentResolver.class, "registerContentObserver",
                    Uri.class, boolean.class, ContentObserver.class, int.class);
            deoptimize(loader, "com.android.systemui.statusbar.pipeline.battery.data.repository."
                    + "BatteryRepositoryImpl$batteryState$1", "invokeSuspend");
        }

        void capture(Object owner) {
            try {
                State next = new State(level.getInt(owner), charging.getBoolean(owner), powerSave.getBoolean(owner),
                        unknown.getBoolean(owner), received.getBoolean(owner));
                synchronized (this) {
                    if (next.same(state)) return;
                    state = next;
                    if (pending) return;
                    pending = true;
                }
                main.post(this);
            } catch (Throwable error) { warn(error); }
        }

        @Override public void run() {
            synchronized (this) { pending = false; }
            ClassicBatteryCompose.batteryChanged();
            ArrayList<Session> sessions = new ArrayList<>();
            synchronized (SESSIONS) {
                for (WeakReference<Session> reference : SESSIONS.values()) {
                    Session session = reference.get();
                    if (session != null && session.api == this) sessions.add(session);
                }
            }
            for (Session session : sessions) session.refresh();
        }

        boolean showPercent(Context context) throws ReflectiveOperationException {
            // USER_CURRENT = -2. The public API remains usable on a host without hidden helpers.
            return getIntForUser == null ? Settings.System.getInt(context.getContentResolver(), PERCENT, 0) != 0
                    : (Integer) getIntForUser.invoke(null, context.getContentResolver(), PERCENT, 0, -2) != 0;
        }
    }

    static void deoptimize(ClassLoader loader, String name, String target) {
        // Optional LSPosed extension: older hook providers do not expose it.
        try {
            Method deopt = XposedBridge.class.getMethod("deoptimizeMethod", java.lang.reflect.Member.class);
            for (Method caller : Class.forName(name, false, loader).getDeclaredMethods())
                if (caller.getName().equals(target)) deopt.invoke(null, caller);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
    }

    private static final class Session implements View.OnAttachStateChangeListener, View.OnLayoutChangeListener, Runnable {
        final Api api;
        final FrameLayout host;
        View compose, dot;
        LinearLayout row;
        ImageView image;
        TextView percent;
        Drawable drawable;
        ViewGroup.LayoutParams originalParams;
        int originalAccessibility;
        boolean originalFocusable, originalTouchFocusable;
        boolean collapsed, failed, showPercent, receiverRegistered;
        SettingObserver observer;
        UserReceiver userReceiver;
        ArrayList<?> areas;
        int rawTint = 0xffffffff;

        Session(Api api, FrameLayout host) { this.api = api; this.host = host; }

        @Override public void onViewAttachedToWindow(View view) {
            // initView normally runs detached. Check scope only after all parents exist.
            host.post(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            close();
            failed = false;
        }

        @Override public void run() { refresh(); }

        void refresh() {
            if (Looper.myLooper() != Looper.getMainLooper()) { api.main.post(this); return; }
            if (failed || !host.isAttachedToWindow()) return;
            try {
                if (!statusBarHost(host)) { close(); return; }
                if (row == null) start();
                State state = api.state;
                // Q has no unknown-state glyph. Leave that rendering, and startup before
                // the first real battery broadcast, entirely to the native Compose view.
                if (!state.received || state.unknown || state.level < 0) {
                    row.setVisibility(View.GONE);
                    restore();
                    return;
                }
                int color = areas == null ? rawTint : (Integer) api.tint.invoke(null, areas, host, rawTint);
                // Android 17's second tint is inverse contrast, not Q's empty battery fill.
                int background = (color & 0x00ffffff) | (Math.round((color >>> 24) * 0.3f) << 24);
                int level = Math.max(0, Math.min(100, state.level));
                StatusIconAssets.setBattery(drawable, level, state.charging, state.powerSave, color, background);
                percent.setTextColor(color);
                String text = NumberFormat.getPercentInstance().format(level / 100.0);
                if (!text.contentEquals(percent.getText())) percent.setText(text);
                percent.setVisibility(showPercent ? View.VISIBLE : View.GONE);
                row.setContentDescription(description(state, level, text));
                collapse();
                syncVisibility();
            } catch (Throwable error) { fail(error); }
        }

        void start() throws ReflectiveOperationException {
            compose = (View) api.compose.get(host);
            dot = (View) api.dot.get(host);
            if (compose == null || dot == null || compose.getParent() != host || dot.getParent() != host)
                throw new IllegalStateException("Unexpected battery child hierarchy");
            drawable = StatusIconAssets.battery(host.getContext(), rawTint);
            if (drawable == null) throw new IllegalStateException("Original Q battery asset unavailable");
            row = new LinearLayout(host.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBaselineAligned(false);
            row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            row.setVisibility(View.GONE);
            image = new ImageView(host.getContext());
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            image.setScaleType(ImageView.ScaleType.FIT_XY);
            image.setImageDrawable(drawable);
            int iconSize=StatusIconSizing.pixels(host);
            row.addView(image, new LinearLayout.LayoutParams(Math.round(iconSize*0.6f), iconSize));
            percent = StatusPercentText.create(host.getContext());
            percent.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            percent.setSingleLine(true);
            percent.setIncludeFontPadding(false);
            StatusPercentText.apply(percent);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            textParams.setMarginStart(dp(4));
            row.addView(percent, textParams);
            host.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL));
            host.addOnLayoutChangeListener(this);
            showPercent = api.showPercent(host.getContext());
            observer = new SettingObserver(this);
            ContentResolver resolver = host.getContext().getContentResolver();
            Uri uri = Settings.System.getUriFor(PERCENT);
            if (api.observeForUser == null) resolver.registerContentObserver(uri, false, observer);
            else api.observeForUser.invoke(resolver, uri, false, observer, -1); // USER_ALL
            userReceiver = new UserReceiver(this);
            host.getContext().registerReceiver(userReceiver, new IntentFilter(USER_SWITCHED), Context.RECEIVER_NOT_EXPORTED);
            receiverRegistered = true;
        }

        int dp(int value) { return Math.max(1, Math.round(value * host.getResources().getDisplayMetrics().density)); }

        CharSequence description(State state, int level, String fallback) {
            String name = state.charging ? "accessibility_battery_level_charging" : "accessibility_battery_level";
            int id = host.getResources().getIdentifier(name, "string", "com.android.systemui");
            return id == 0 ? fallback : host.getResources().getString(id, level);
        }

        void settingChanged() {
            if (row == null || failed || !host.isAttachedToWindow()) return;
            try { showPercent = api.showPercent(host.getContext()); refresh(); }
            catch (Throwable error) { fail(error); }
        }

        void collapse() {
            if (collapsed) return;
            originalParams = compose.getLayoutParams();
            if (!(originalParams instanceof FrameLayout.LayoutParams))
                throw new IllegalStateException("Unexpected battery layout parameters");
            originalAccessibility = compose.getImportantForAccessibility();
            originalFocusable = compose.isFocusable();
            originalTouchFocusable = compose.isFocusableInTouchMode();
            FrameLayout.LayoutParams zero = new FrameLayout.LayoutParams((FrameLayout.LayoutParams) originalParams);
            zero.width = zero.height = 0;
            zero.setMargins(0, 0, 0, 0);
            zero.setMarginStart(0);
            zero.setMarginEnd(0);
            // Mark before mutations so a partial failure also restores the original.
            collapsed = true;
            compose.setLayoutParams(zero);
            compose.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            compose.setFocusableInTouchMode(false);
            compose.setFocusable(false);
        }

        void restore() {
            if (!collapsed) return;
            compose.setLayoutParams(originalParams);
            compose.setImportantForAccessibility(originalAccessibility);
            compose.setFocusable(originalFocusable);
            compose.setFocusableInTouchMode(originalTouchFocusable);
            collapsed = false;
            originalParams = null;
        }

        void visibility() {
            if (Looper.myLooper() != Looper.getMainLooper()) { api.main.post(this); return; }
            try { syncVisibility(); }
            catch (Throwable error) { fail(error); }
        }

        void syncVisibility() throws ReflectiveOperationException {
            if (row == null || !collapsed) return;
            boolean icon = (Integer) api.getVisibleState.invoke(host) == 0
                    && compose.getVisibility() == View.VISIBLE && dot.getVisibility() != View.VISIBLE;
            // INVISIBLE retains the native icon width in dot/hidden states. The original
            // dot is never removed, resized or recolored by this adapter.
            row.setVisibility(icon ? View.VISIBLE : View.INVISIBLE);
            row.setAlpha(compose.getAlpha());
        }

        @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                int oldL, int oldT, int oldR, int oldB) {
            if (percent != null) StatusPercentText.apply(percent);
            // Recompute a region tint once actual attached screen bounds are available.
            if (areas != null) refresh();
            else visibility();
        }

        void fail(Throwable error) { failed = true; close(); warn(error); }

        void close() {
            // Each cleanup is independent, including failures partway through start().
            host.removeCallbacks(this);
            api.main.removeCallbacks(this);
            try { restore(); } catch (Throwable error) { warn(error); }
            host.removeOnLayoutChangeListener(this);
            if (observer != null) {
                try { host.getContext().getContentResolver().unregisterContentObserver(observer); }
                catch (Throwable error) { warn(error); }
                observer = null;
            }
            if (receiverRegistered) {
                try { host.getContext().unregisterReceiver(userReceiver); }
                catch (Throwable error) { warn(error); }
                receiverRegistered = false;
            }
            userReceiver = null;
            try {
                if (image != null) image.setImageDrawable(null);
                if (row != null && row.getParent() == host) host.removeView(row);
            } catch (Throwable error) { warn(error); }
            row = null;
            image = null;
            percent = null;
            drawable = null;
            compose = dot = null;
        }
    }

    private static final class SettingObserver extends ContentObserver {
        final WeakReference<Session> session;
        SettingObserver(Session session) { super(session.api.main); this.session = new WeakReference<>(session); }
        @Override public void onChange(boolean selfChange) {
            Session current = session.get();
            if (current != null) current.settingChanged();
        }
    }

    private static final class UserReceiver extends BroadcastReceiver {
        final WeakReference<Session> session;
        UserReceiver(Session session) { this.session = new WeakReference<>(session); }
        @Override public void onReceive(Context context, Intent intent) {
            Session current = session.get();
            if (current != null && USER_SWITCHED.equals(intent.getAction())) current.settingChanged();
        }
    }
}
