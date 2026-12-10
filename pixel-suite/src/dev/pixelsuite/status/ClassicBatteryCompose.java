package dev.pixelsuite.status;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.WeakHashMap;

/** Home, shade header and keyguard status bar batteries; excludes QS tiles and event chips. */
public final class ClassicBatteryCompose {
    private static final String ROOT = "com.android.systemui.statusbar.pipeline.shared.ui.composable.StatusBarRootKt";
    private static final String BATTERY = "com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt";
    private static final ThreadLocal<Boolean> ROOT_CALL = new ThreadLocal<>();
    private static final ThreadLocal<Call> BATTERY_CALL = new ThreadLocal<>();
    private static final ThreadLocal<Integer> HEADER_COLOR = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> KEYGUARD_CALL = new ThreadLocal<>();
    // A remembered bridge holds its model, so never use it as a strong weak-map value.
    private static final WeakHashMap<Object, Boolean> MODELS = new WeakHashMap<>();
    private static final WeakHashMap<Object, Integer> HEADERS = new WeakHashMap<>();
    private static final ArrayList<WeakReference<BatteryRow>> ROWS = new ArrayList<>();
    private static boolean installed, warned, reported;

    private ClassicBatteryCompose() { }

    public static synchronized void install(ClassLoader loader) {
        if (installed) return;
        try {
            final Api api = new Api(loader);
            installed = true;
            XC_MethodHook scope = new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    p.setObjectExtra("classicBattery.root", ROOT_CALL.get());
                    ROOT_CALL.set(Boolean.TRUE);
                }
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Boolean previous = (Boolean) p.getObjectExtra("classicBattery.root");
                    if (previous == null) ROOT_CALL.remove(); else ROOT_CALL.set(previous);
                }
            };
            XposedBridge.hookMethod(api.root, scope);
            XposedBridge.hookMethod(api.unified, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    Call previous = BATTERY_CALL.get();
                    p.setObjectExtra("classicBattery.call", previous);
                    Boolean keyguard = KEYGUARD_CALL.get();
                    p.setObjectExtra("classicBattery.keyguardAtUnified", keyguard);
                    KEYGUARD_CALL.remove();
                    boolean home = Boolean.TRUE.equals(ROOT_CALL.get()) || Boolean.TRUE.equals(keyguard);
                    synchronized (MODELS) {
                        if (home) MODELS.put(p.args[0], Boolean.TRUE);
                        else home = MODELS.containsKey(p.args[0]);
                    }
                    Integer headerColor = HEADER_COLOR.get();
                    p.setObjectExtra("classicBattery.headerAtUnified", headerColor);
                    HEADER_COLOR.remove();
                    synchronized (HEADERS) {
                        if (headerColor != null) HEADERS.put(p.args[0], headerColor);
                        else headerColor = HEADERS.get(p.args[0]);
                    }
                    // Clear an enclosing call for nested, unrelated batteries too.
                    if (home || headerColor != null) BATTERY_CALL.set(new Call(p.args[0], p.args[1], headerColor));
                    else BATTERY_CALL.remove();
                }
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Call previous = (Call) p.getObjectExtra("classicBattery.call");
                    if (previous == null) BATTERY_CALL.remove(); else BATTERY_CALL.set(previous);
                    Integer headerColor = (Integer) p.getObjectExtra("classicBattery.headerAtUnified");
                    if (headerColor == null) HEADER_COLOR.remove(); else HEADER_COLOR.set(headerColor);
                    Boolean keyguard = (Boolean) p.getObjectExtra("classicBattery.keyguardAtUnified");
                    if (keyguard == null) KEYGUARD_CALL.remove(); else KEYGUARD_CALL.set(keyguard);
                }
            });
            XposedBridge.hookMethod(api.layout, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                    Call call = BATTERY_CALL.get();
                    if (call == null || Looper.myLooper() != Looper.getMainLooper()) return;
                    Object composer = p.args[7];
                    // Own one replace group. UnifiedBattery's restart group and all of
                    // its native model/semantics/bounds state remain untouched.
                    api.start.invoke(composer, 0x504d5342);
                    try {
                        Object remembered = api.remembered.invoke(composer);
                        Bridge bridge;
                        if (remembered instanceof Bridge && ((Bridge) remembered).call.model == call.model)
                            bridge = (Bridge) remembered;
                        else {
                            bridge = new Bridge(api, call);
                            api.remember.invoke(composer, bridge);
                        }
                        bridge.call = call;
                        boolean nativeLayout = Boolean.TRUE.equals(api.getState.invoke(bridge.failure));
                        if (!nativeLayout) {
                            try {
                                // Read native snapshots in this composition: level,
                                // percentage policy, attribution and dark-area provider
                                // can all invalidate the owning UnifiedBattery scope.
                                Object level = api.invoke0.invoke(p.args[1]);
                                Object glyphs = api.invoke0.invoke(p.args[3]);
                                api.invoke0.invoke(p.args[4]);
                                if (!(level instanceof Number)) nativeLayout = true;
                                else {
                                    bridge.level = Math.max(0, Math.min(100, ((Number) level).intValue()));
                                    bridge.percent = glyphs instanceof java.util.List && !((java.util.List<?>) glyphs).isEmpty();
                                    bridge.attribution = p.args[0];
                                    bridge.description = (String) p.args[6];
                                    bridge.darkArea = api.invoke0.invoke(call.dark);
                                    Context context = (Context) api.consume.invoke(composer, api.localContext);
                                    bridge.prepare(context);
                                }
                            } catch (Throwable error) { bridge.disable(error); nativeLayout = true; }
                        }
                        if (nativeLayout) {
                            XposedBridge.invokeOriginalMethod(api.layout, null, p.args);
                        } else {
                            // Keep the factory stable to retain the view. A fresh update
                            // callback makes AndroidView observe changed percentage and
                            // semantics immediately, even when its modifier is unchanged.
                            api.androidView.invoke(null, bridge.factory, p.args[5], api.function(bridge, false), composer, 0, 0);
                        }
                        p.setResult(null);
                    } finally { api.end.invoke(composer); }
                }
            });
            // These are the actual, small direct callers in the supplied Android 17
            // APK. No framework-wide deoptimization or Compose internals are changed.
            ClassicBattery.deoptimize(loader, ROOT + "$$ExternalSyntheticLambda6", "invoke");
            ClassicBattery.deoptimize(loader, BATTERY, "UnifiedBattery");
            ClassicBattery.deoptimize(loader, BATTERY + "$$ExternalSyntheticLambda5", "invoke");
            ClassicBattery.deoptimize(loader, "com.android.systemui.statusbar.pipeline.battery.ui.composable."
                    + "UnifiedBatteryKt$$ExternalSyntheticLambda7", "invoke");
            installHeader(loader);
            installKeyguard(loader);
        } catch (Throwable error) { warn(error); }
    }

    private static void installKeyguard(ClassLoader loader) {
        final String binder = "com.android.systemui.statusbar.pipeline.battery.ui.binder."
                + "UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0";
        try {
            Class<?> callback = Class.forName(binder, false, loader);
            final Field classId = callback.getDeclaredField("$r8$classId");
            classId.setAccessible(true);
            Class<?> composer = Class.forName("androidx.compose.runtime.Composer", false, loader);
            final Method consume = method(composer, "consume",
                    Class.forName("androidx.compose.runtime.CompositionLocal", false, loader));
            Field local = Class.forName("androidx.compose.ui.platform.AndroidCompositionLocals_androidKt", false, loader)
                    .getDeclaredField("LocalView");
            local.setAccessible(true);
            final Object localView = local.get(null);
            XposedBridge.hookMethod(method(callback, "invoke", Object.class, Object.class), new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    p.setObjectExtra("classicBattery.keyguard", KEYGUARD_CALL.get());
                    KEYGUARD_CALL.remove();
                    try {
                        // ID 0 installs PlatformTheme; ID 1 is its battery content.
                        // The binder is shared, so also require the actual keyguard
                        // status bar ancestor, rather than a synthetic factory name.
                        if (classId.getInt(p.thisObject) != 1) return;
                        Object view = consume.invoke(p.args[0], localView);
                        for (View current = view instanceof View ? (View) view : null; current != null;) {
                            for (Class<?> type = current.getClass(); type != null; type = type.getSuperclass()) {
                                if (type.getName().equals("com.android.systemui.statusbar.phone.KeyguardStatusBarView")) {
                                    KEYGUARD_CALL.set(Boolean.TRUE);
                                    return;
                                }
                            }
                            ViewParent parent = current.getParent();
                            current = parent instanceof View ? (View) parent : null;
                        }
                    } catch (Throwable error) { warn(error); }
                }
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Boolean previous = (Boolean) p.getObjectExtra("classicBattery.keyguard");
                    if (previous == null) KEYGUARD_CALL.remove(); else KEYGUARD_CALL.set(previous);
                }
            });
            ClassicBattery.deoptimize(loader, binder, "invoke");
        } catch (Throwable error) { warn(error); }
    }

    private static void installHeader(ClassLoader loader) {
        // This callback belongs specifically to createBatteryComposeView in the
        // shade header. BatteryWithEstimate and UnifiedBattery are shared with
        // other surfaces, so neither method alone is a sufficient scope check.
        final String shade = "com.android.systemui.shade.ShadeHeaderController";
        final String estimate = "com.android.systemui.statusbar.pipeline.battery.ui.composable.BatteryWithEstimateKt";
        try {
            final Method toArgb = method(Class.forName("androidx.compose.ui.graphics.ColorKt", false, loader),
                    "toArgb-8_81llA", long.class);
            Method entry = null;
            for (Method candidate : Class.forName(estimate, false, loader).getDeclaredMethods()) {
                Class<?>[] args = candidate.getParameterTypes();
                if (candidate.getName().startsWith("BatteryWithEstimate-") && args.length == 8
                        && args[1].getName().equals("kotlin.jvm.functions.Function0")
                        && args[2] == long.class && args[3] == boolean.class
                        && args[4].getName().equals("androidx.compose.ui.Modifier")
                        && args[5] == boolean.class && args[6].getName().equals("androidx.compose.runtime.Composer")) {
                    entry = candidate; break;
                }
            }
            if (entry == null) throw new NoSuchMethodException("Shade BatteryWithEstimate ABI");
            XposedBridge.hookMethod(entry, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                    p.setObjectExtra("classicBattery.header", HEADER_COLOR.get());
                    HEADER_COLOR.remove();
                    if (p.args[1] != null && p.args[1].getClass().getName().equals(shade + "$$ExternalSyntheticLambda2"))
                        HEADER_COLOR.set((Integer) toArgb.invoke(null, p.args[2]));
                }
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Integer previous = (Integer) p.getObjectExtra("classicBattery.header");
                    if (previous == null) HEADER_COLOR.remove(); else HEADER_COLOR.set(previous);
                }
            });
            ClassicBattery.deoptimize(loader, shade + "$$ExternalSyntheticLambda0", "invoke");
            ClassicBattery.deoptimize(loader, estimate, entry.getName());
            ClassicBattery.deoptimize(loader, estimate + "$$ExternalSyntheticLambda1", "invoke");
        } catch (Throwable error) { warn(error); }
    }

    static void batteryChanged() {
        ArrayList<BatteryRow> rows = new ArrayList<>();
        synchronized (ROWS) {
            for (Iterator<WeakReference<BatteryRow>> it = ROWS.iterator(); it.hasNext();) {
                BatteryRow row = it.next().get();
                if (row == null) it.remove(); else rows.add(row);
            }
        }
        for (BatteryRow row : rows) if (row.isAttachedToWindow()) row.refresh();
    }

    private static void warn(Throwable error) {
        if (warned) return;
        warned = true;
        if (error instanceof InvocationTargetException && error.getCause() != null) error = error.getCause();
        Log.w("PixelClassicBattery", "Compose battery bridge unavailable; retaining native layout", error);
    }

    private static Method method(Class<?> type, String name, Class<?>... args) throws ReflectiveOperationException {
        Method method = type.getDeclaredMethod(name, args); method.setAccessible(true); return method;
    }

    private static final class Call {
        final Object model, dark;
        final Integer headerColor;
        Call(Object model, Object dark, Integer headerColor) {
            this.model = model; this.dark = dark; this.headerColor = headerColor;
        }
    }

    private static final class Api {
        final Class<?> function1;
        final Method root, unified, layout, androidView, start, end, remembered, remember, consume;
        final Method invoke0, darkTheme, stateFactory, getState, setState;
        final Object localContext, unit;
        final Handler main = new Handler(Looper.getMainLooper());

        Api(ClassLoader loader) throws ReflectiveOperationException {
            Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0", false, loader);
            function1 = Class.forName("kotlin.jvm.functions.Function1", false, loader);
            Class<?> composer = Class.forName("androidx.compose.runtime.Composer", false, loader);
            Class<?> modifier = Class.forName("androidx.compose.ui.Modifier", false, loader);
            Class<?> model = Class.forName("com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel", false, loader);
            Class<?> glyph = Class.forName("com.android.systemui.statusbar.pipeline.battery.shared.ui.BatteryGlyph", false, loader);
            root = method(Class.forName(ROOT + "$$ExternalSyntheticLambda6", false, loader), "invoke", Object.class, Object.class);
            Class<?> battery = Class.forName(BATTERY, false, loader);
            unified = method(battery, "UnifiedBattery", model, function0, modifier, composer, int.class);
            layout = method(battery, "BatteryLayout", glyph, function0, function0, function0, function0,
                    modifier, String.class, composer, int.class);
            androidView = method(Class.forName("androidx.compose.ui.viewinterop.AndroidView_androidKt", false, loader),
                    "AndroidView", function1, modifier, function1, composer, int.class, int.class);
            start = method(composer, "startReplaceGroup", int.class);
            end = method(composer, "endReplaceGroup");
            remembered = method(composer, "rememberedValue");
            remember = method(composer, "updateRememberedValue", Object.class);
            consume = method(composer, "consume", Class.forName("androidx.compose.runtime.CompositionLocal", false, loader));
            invoke0 = method(function0, "invoke");
            darkTheme = method(Class.forName("com.android.systemui.statusbar.phone.domain.interactor.IsAreaDark", false, loader),
                    "isDarkTheme", Rect.class);
            Class<?> state = Class.forName("androidx.compose.runtime.State", false, loader);
            getState = method(state, "getValue");
            setState = method(Class.forName("androidx.compose.runtime.MutableState", false, loader), "setValue", Object.class);
            stateFactory = method(Class.forName("androidx.compose.runtime.SnapshotStateKt", false, loader),
                    "mutableStateOf$default", Object.class);
            Field context = Class.forName("androidx.compose.ui.platform.AndroidCompositionLocals_androidKt", false, loader)
                    .getDeclaredField("LocalContext");
            context.setAccessible(true); localContext = context.get(null);
            unit = Class.forName("kotlin.Unit", false, loader).getField("INSTANCE").get(null);
        }

        Object function(Bridge bridge, boolean factory) {
            return Proxy.newProxyInstance(function1.getClassLoader(), new Class<?>[] { function1 }, (proxy, method, args) -> {
                if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                if (method.getName().equals("equals")) return proxy == args[0];
                if (method.getName().equals("toString")) return "ClassicBatteryCompose";
                try {
                    if (factory) return new BatteryRow((Context) args[0], bridge);
                    if (args[0] instanceof BatteryRow) ((BatteryRow) args[0]).bind(bridge);
                } catch (Throwable error) {
                    bridge.disable(error);
                    if (factory) return new View((Context) args[0]);
                }
                return unit;
            });
        }
    }

    private static final class Bridge {
        final Api api;
        final Object factory, failure;
        Call call;
        Object attribution, darkArea;
        Drawable prepared;
        int level;
        boolean percent, disabling;
        String description;

        Bridge(Api api, Call call) throws ReflectiveOperationException {
            this.api = api; this.call = call;
            failure = api.stateFactory.invoke(null, Boolean.FALSE);
            factory = api.function(this, true);
        }

        void prepare(Context context) throws ReflectiveOperationException {
            if (prepared == null) {
                prepared = StatusIconAssets.battery(context, 0xffffffff);
                if (prepared == null) throw new IllegalStateException("Original Q battery unavailable");
                StatusIconAssets.setBattery(prepared, level, false, false, 0xffffffff, 0x4dffffff);
            }
        }

        void disable(Throwable error) {
            if (disabling) return;
            disabling = true;
            warn(error);
            // A factory/update/attach failure must trigger native layout on the next
            // composition, rather than leaving an empty AndroidView permanently.
            api.main.post(() -> {
                try { api.setState.invoke(failure, Boolean.TRUE); }
                catch (Throwable failure) { warn(failure); }
            });
        }
    }

    private static final class BatteryRow extends LinearLayout {
        Bridge bridge;
        final ImageView image;
        final TextView percent;
        final Rect bounds = new Rect();
        final int[] position = new int[2];
        int lastLevel = -1, lastColor;
        boolean lastCharging, lastSaver;

        BatteryRow(Context context, Bridge bridge) throws ReflectiveOperationException {
            super(context);
            setOrientation(HORIZONTAL); setGravity(Gravity.CENTER_VERTICAL); setBaselineAligned(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            image = new ImageView(context); image.setScaleType(ImageView.ScaleType.FIT_XY);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            image.setImageDrawable(bridge.prepared);
            int iconSize=StatusIconSizing.pixels(this);
            addView(image, new LinearLayout.LayoutParams(Math.round(iconSize*0.6f), iconSize));
            percent = StatusPercentText.create(context); percent.setSingleLine(true); percent.setIncludeFontPadding(false);
            StatusPercentText.apply(percent);
            percent.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT); params.setMarginStart(dp(4));
            addView(percent, params);
            bind(bridge);
        }

        void bind(Bridge bridge) {
            this.bridge = bridge;
            refresh();
            if (!reported && !bridge.disabling) {
                reported = true;
                Log.i("PixelClassicBattery", "Original Q battery attached to home Compose layout");
            }
        }

        int dp(int value) { return Math.max(1, Math.round(value * getResources().getDisplayMetrics().density)); }

        void refresh() {
            if (bridge == null || bridge.disabling) return;
            try {
                // The Function0 supplied by StatusBarRoot yields IsAreaDark, not a
                // packed color. Evaluate it at real screen bounds on update and draw.
                bridge.darkArea = bridge.api.invoke0.invoke(bridge.call.dark);
                getLocationOnScreen(position);
                bounds.set(position[0], position[1], position[0] + getWidth(), position[1] + getHeight());
                boolean dark = (Boolean) bridge.api.darkTheme.invoke(bridge.darkArea, bounds);
                int color = bridge.call.headerColor != null ? bridge.call.headerColor
                        : dark ? 0xffffffff : 0xff000000;
                ClassicBattery.State state = ClassicBattery.batteryState();
                int level = state != null && state.received && !state.unknown ? state.level : bridge.level;
                level = Math.max(0, Math.min(100, level));
                String attribution = bridge.attribution == null ? "" : bridge.attribution.getClass().getSimpleName();
                boolean charging = state != null && state.received ? state.charging : attribution.equals("Bolt");
                boolean saver = state != null && state.received ? state.powerSave : attribution.equals("Plus");
                if (image.getDrawable() == null) image.setImageDrawable(bridge.prepared);
                if (lastLevel != level || lastColor != color || lastCharging != charging || lastSaver != saver) {
                    StatusIconAssets.setBattery(image.getDrawable(), level, charging, saver, color,
                            (color & 0x00ffffff) | 0x4d000000);
                    lastLevel = level; lastColor = color; lastCharging = charging; lastSaver = saver;
                }
                percent.setTextColor(color);
                String text = NumberFormat.getPercentInstance().format(level / 100.0);
                if (!text.contentEquals(percent.getText())) percent.setText(text);
                percent.setVisibility(bridge.percent ? View.VISIBLE : View.GONE);
                setContentDescription(bridge.description);
            } catch (Throwable error) { bridge.disable(error); setVisibility(View.INVISIBLE); }
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            StatusPercentText.apply(percent);
            int height = StatusIconSizing.pixels(this);
            if (View.MeasureSpec.getMode(heightSpec) != View.MeasureSpec.UNSPECIFIED)
                height = Math.min(height, View.MeasureSpec.getSize(heightSpec));
            ViewGroup.LayoutParams params = image.getLayoutParams();
            params.height = Math.max(1, height); params.width = Math.max(1, Math.round(height * 0.6f));
            super.onMeasure(widthSpec, heightSpec);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            synchronized (ROWS) {
                for (Iterator<WeakReference<BatteryRow>> it = ROWS.iterator(); it.hasNext();) {
                    BatteryRow row = it.next().get();
                    if (row == null || row == this) it.remove();
                }
                ROWS.add(new WeakReference<>(this));
            }
            refresh();
        }

        @Override protected void onDetachedFromWindow() {
            synchronized (ROWS) {
                for (Iterator<WeakReference<BatteryRow>> it = ROWS.iterator(); it.hasNext();) {
                    BatteryRow row = it.next().get(); if (row == null || row == this) it.remove();
                }
            }
            image.setImageDrawable(null);
            super.onDetachedFromWindow();
        }

        @Override protected void dispatchDraw(Canvas canvas) { refresh(); super.dispatchDraw(canvas); }
    }
}
