package dev.pixelsuite.back;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Point;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.Display;
import android.view.VelocityTracker;
import android.view.View;
import android.view.WindowManager;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.WeakHashMap;

/** Hosts the actual Q panel in Android 17's existing non-touchable back-indicator window. */
public final class ClassicBack {
    private static boolean installed;
    private static final WeakHashMap<Object, Session> SESSIONS = new WeakHashMap<>();
    private static final String PANEL = "dev.pixelsuite.back.ported.NavigationBarEdgePanel";
    private static boolean warned;

    public static void install(ClassLoader loader) {
        if (installed) return;
        try {
            Class<?> controller = Class.forName("com.android.systemui.navigationbar.gestural.BackPanelController", false, loader);
            Class<?> hostPanel = Class.forName("com.android.systemui.navigationbar.gestural.BackPanel", false, loader);
            Class<?> callback = Class.forName("com.android.systemui.plugins.NavigationEdgeBackPlugin$BackCallback", false, loader);
            Field view = field(controller.getSuperclass(), "mView");
            Field window = field(controller, "windowManager");
            Field params = field(controller, "layoutParams");
            Field back = field(controller, "backCallback");
            Field side = field(hostPanel, "isLeftPanel");
            Field display = field(controller, "displaySize");
            Method trigger = callback.getMethod("triggerBack");
            Method cancel = callback.getMethod("cancelBack");
            Method setTrigger = callback.getMethod("setTriggerBack", boolean.class);
            Method layout = controller.getDeclaredMethod("setLayoutParams", WindowManager.LayoutParams.class);
            Method events = controller.getDeclaredMethod("onMotionEvent", MotionEvent.class);
            Method destroy = controller.getDeclaredMethod("onDestroy");
            Method left = controller.getDeclaredMethod("setIsLeftPanel", boolean.class);
            // Resolve the complete imported panel before taking over any host method.
            Class<?> legacy = Class.forName(PANEL, true, ClassicBack.class.getClassLoader());
            Constructor<?> constructor = legacy.getConstructor(Context.class);
            Method handle = legacy.getMethod("handleTouch", MotionEvent.class);
            Method shouldTrigger = legacy.getMethod("shouldTriggerBack");
            Method setLeft = legacy.getMethod("setIsLeftPanel", boolean.class);
            Method dark = legacy.getMethod("setIsDark", boolean.class, boolean.class);
            Method setState = method(legacy, "setTriggerBack", boolean.class, boolean.class);
            Method reset = method(legacy, "resetOnDown");
            Field tracker = field(legacy, "mVelocityTracker");
            Field colorAnimator = field(legacy, "mArrowColorAnimator");
            Field protection = field(legacy, "mShowProtection");
            Method configuration = legacy.getDeclaredMethod("onConfigurationChanged", Configuration.class);
            // Resolve the optimized callers before registering replacements.
            deoptimize(loader, "com.android.systemui.dagger.DaggerReferenceGlobalRootComponent$ReferenceSysUIComponentImpl$SwitchingProvider$170", "create");
            deoptimize(loader, "com.android.systemui.navigationbar.gestural.DisplayBackGestureHandlerImpl", "dispose");
            deoptimize(loader, "com.android.systemui.navigationbar.gestural.EdgeBackGestureHandler$$ExternalSyntheticLambda20", "invoke");

            XposedBridge.hookMethod(layout, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                    if (!main() || SESSIONS.containsKey(p.thisObject)) return;
                    View original = (View)view.get(p.thisObject);
                    if (!hostPanel.isInstance(original)) return;
                    WindowManager manager = (WindowManager)window.get(p.thisObject);
                    WindowManager.LayoutParams lp = (WindowManager.LayoutParams)p.args[0];
                    View imported = null;
                    int previousWidth = lp.width, previousHeight = lp.height;
                    try {
                        Context context = LegacySupport.context(original.getContext());
                        LegacySupport.begin(context);
                        try { imported = (View)constructor.newInstance(context); }
                        finally { LegacySupport.end(); }
                        float density = context.getResources().getDisplayMetrics().density;
                        lp.width = Math.round(70f * density);
                        lp.height = Math.round(96f * density);
                        imported.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        // Keep Q's bare stroke. Its optional wider protection leaks into the
                        // visible edge while the resting arrow itself is clipped off-screen.
                        protection.setBoolean(imported, false);
                        dark.invoke(imported, !night(context), false);
                        setLeft.invoke(imported, side.getBoolean(original));
                        params.set(p.thisObject, lp);
                        manager.addView(imported, lp);
                        Session session = new Session(p.thisObject, imported, manager, lp, back, display,
                                handle, shouldTrigger, setState, reset, tracker, colorAnimator, trigger, cancel, setTrigger);
                        session.contrast = BackContrast.create(loader, imported);
                        SESSIONS.put(p.thisObject, session);
                        android.util.Log.i("PixelClassicBack", "Original Q window attached");
                        p.setResult(null);
                    } catch (Throwable error) {
                        if (imported != null && imported.isAttachedToWindow()) manager.removeViewImmediate(imported);
                        lp.width = previousWidth; lp.height = previousHeight;
                        warn(error);
                        // Original controller can still attach its own panel.
                    }
                }
            });
            XposedBridge.hookMethod(left, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                    Session session = SESSIONS.get(p.thisObject);
                    if (session != null) setLeft.invoke(session.panel, p.args[0]);
                }
            });
            XposedBridge.hookMethod(events, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                    Session session = SESSIONS.get(p.thisObject);
                    if (session == null || !main()) return;
                    try { session.event((MotionEvent)p.args[0]); }
                    catch (Throwable error) {
                        session.abort();
                        warn(error);
                    }
                    p.setResult(null);
                }
            });
            XposedBridge.hookMethod(destroy, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    Session session = SESSIONS.remove(p.thisObject);
                    if (session == null) return;
                    session.close();
                    p.setResult(null);
                }
            });
            XposedBridge.hookMethod(configuration, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                    View imported = (View)p.thisObject;
                    dark.invoke(imported, !night(imported.getContext()), true);
                }
            });
            installed = true;
            android.util.Log.i("PixelClassicBack", "Original Android 10 APK panel ready; native back callbacks retained");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) { warn(error); }
    }

    private static boolean main() { return Looper.myLooper() == Looper.getMainLooper(); }
    private static void deoptimize(ClassLoader loader, String name, String methodName) throws ReflectiveOperationException {
        Method deopt = XposedBridge.class.getMethod("deoptimizeMethod", Member.class);
        boolean found = false;
        for (Method caller : Class.forName(name, false, loader).getDeclaredMethods()) {
            if (caller.getName().equals(methodName)) {
                found = true;
                Object result = deopt.invoke(null, caller);
                if (Boolean.FALSE.equals(result)) throw new IllegalStateException("Cannot deoptimize " + name);
            }
        }
        if (!found) throw new NoSuchMethodException(name + "." + methodName);
    }
    private static boolean night(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }
    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name); field.setAccessible(true); return field;
    }
    private static Method method(Class<?> type, String name, Class<?>... args) throws NoSuchMethodException {
        Method method = type.getDeclaredMethod(name, args); method.setAccessible(true); return method;
    }
    private static void warn(Throwable error) {
        if (warned) return;
        warned = true;
        android.util.Log.w("PixelClassicBack", "Legacy back adapter unavailable", error);
    }

    private static final class Session {
        final WeakReference<Object> controller;
        final View panel;
        final WindowManager window;
        final WindowManager.LayoutParams params;
        final Field callback, display, tracker, colorAnimator;
        final Method handle, shouldTrigger, setState, reset, trigger, cancel, setTrigger;
        boolean active;
        BackContrast contrast;

        Session(Object controller, View panel, WindowManager window, WindowManager.LayoutParams params,
                Field callback, Field display, Method handle, Method shouldTrigger, Method setState,
                Method reset, Field tracker, Field colorAnimator, Method trigger, Method cancel, Method setTrigger) {
            this.controller = new WeakReference<>(controller); this.panel = panel; this.window = window;
            this.params = params; this.callback = callback; this.display = display; this.handle = handle;
            this.shouldTrigger = shouldTrigger; this.setState = setState; this.reset = reset; this.tracker = tracker;
            this.colorAnimator = colorAnimator;
            this.trigger = trigger; this.cancel = cancel; this.setTrigger = setTrigger;
        }

        void event(MotionEvent event) throws ReflectiveOperationException {
            Object owner = controller.get();
            if (owner == null) { close(); return; }
            Object back = callback.get(owner);
            if (back == null) return;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                active = true;
                float density = panel.getResources().getDisplayMetrics().density;
                Point size = displaySize(owner);
                int height = size == null || size.y <= 0 ? panel.getResources().getDisplayMetrics().heightPixels : size.y;
                params.y = Math.max(0, Math.min(height - params.height, (int)(Math.max(event.getY() - 48f*density, 64f*density) - params.height/2f)));
                window.updateViewLayout(panel, params);
            } else if (!active) return;
            if (action == MotionEvent.ACTION_POINTER_DOWN) {
                // End the whole gesture, including Q's tracker and springs; ignore the later UP.
                MotionEvent cancellation = MotionEvent.obtain(event);
                cancellation.setAction(MotionEvent.ACTION_CANCEL);
                try { event(cancellation); } finally { cancellation.recycle(); }
                return;
            }
            // Q shared UP/CANCEL handling; Android 17 cancellation must never invoke BACK.
            if (action == MotionEvent.ACTION_CANCEL)
                setState.invoke(panel, false, false);
            handle.invoke(panel, event);
            if (action == MotionEvent.ACTION_DOWN && contrast != null) {
                Point size = displaySize(owner);
                contrast.start(panel, params, size == null ? panel.getResources().getDisplayMetrics().widthPixels : size.x);
            } else if (action == MotionEvent.ACTION_MOVE && contrast != null) {
                Point size = displaySize(owner);
                contrast.update(panel, params, size == null ? panel.getResources().getDisplayMetrics().widthPixels : size.x);
            }
            boolean commit = (Boolean)shouldTrigger.invoke(panel);
            setTrigger.invoke(back, commit && action != MotionEvent.ACTION_CANCEL);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                active = false;
                if (contrast != null) contrast.stop();
                if (action == MotionEvent.ACTION_UP && commit) trigger.invoke(back);
                else cancel.invoke(back);
            }
        }

        Point displaySize(Object owner) throws IllegalAccessException {
            Display current = panel.getDisplay();
            if (current != null) {
                Point size = new Point();
                current.getRealSize(size);
                return size;
            }
            return (Point)display.get(owner);
        }

        void abort() {
            try {
                Object owner = controller.get();
                Object back = owner == null ? null : callback.get(owner);
                if (active && back != null) { setTrigger.invoke(back, false); cancel.invoke(back); }
            } catch (ReflectiveOperationException ignored) { }
            active = false;
            stop();
        }
        void stop() {
            if (contrast != null) contrast.stop();
            try {
                reset.invoke(panel);
                ((ValueAnimator)colorAnimator.get(panel)).cancel();
                VelocityTracker velocity = (VelocityTracker)tracker.get(panel);
                if (velocity != null) { velocity.recycle(); tracker.set(panel, null); }
            } catch (ReflectiveOperationException ignored) { }
            panel.setVisibility(View.GONE);
        }
        void close() {
            abort();
            if (panel.isAttachedToWindow()) window.removeViewImmediate(panel);
        }
    }
}
