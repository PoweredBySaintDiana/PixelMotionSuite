package dev.pixelsuite.navigation;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Insets;
import android.view.WindowInsets;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Q handle dimensions using the existing launcher/SystemUI renderers and insets. */
public final class ClassicNavigation {
    private static final String LAUNCHER = "com.google.android.apps.nexuslauncher";
    private static final String SYSTEMUI = "com.android.systemui";
    private static final float WIDTH_DP = 72f, HEIGHT_DP = 2f, BOTTOM_DP = 6f, BAR_DP = 16f;
    private static final WeakHashMap<Resources,Ids> IDS = new WeakHashMap<>();
    private static boolean installed, warned;

    public static void install(ClassLoader loader, boolean launcher) {
        if (installed) return;
        installed = true;
        try { resources(launcher ? LAUNCHER : SYSTEMUI); } catch (Throwable error) { warn(error); }
        if (launcher) try { launcher(loader); } catch (Throwable error) { warn(error); }
    }

    private static void resources(String owner) throws ReflectiveOperationException {
        for (String name : new String[]{"getDimension", "getDimensionPixelSize", "getDimensionPixelOffset"}) {
            final boolean decimal = name.equals("getDimension");
            XposedBridge.hookMethod(Resources.class.getMethod(name, int.class), new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    int id = (Integer)p.args[0];
                    if ((id >>> 24) != 0x7f && (id >>> 24) != 1) return;
                    Resources r = (Resources)p.thisObject;
                    Ids ids = ids(r, owner);
                    float dp = ids.replacement(id);
                    if (dp < 0 || !gesturePhone(r, ids)) return;
                    float pixels = dp * r.getDisplayMetrics().density;
                    if (decimal) p.setResult(Float.valueOf(pixels));
                    else p.setResult(Integer.valueOf(name.equals("getDimensionPixelOffset")
                            ? (int)pixels : Math.round(pixels)));
                }
            });
        }
    }

    private static boolean gesturePhone(Resources r, Ids ids) {
        return r.getConfiguration().smallestScreenWidthDp < 600
                && ids.mode != 0 && r.getInteger(ids.mode) == 2;
    }

    private static synchronized Ids ids(Resources r, String owner) {
        Ids result = IDS.get(r);
        if (result == null) { result = new Ids(r, owner); IDS.put(r, result); }
        return result;
    }

    private static final class Ids {
        final int mode;
        final int[] resources;
        final float[] values;
        Ids(Resources r, String owner) {
            mode = r.getIdentifier("config_navBarInteractionMode", "integer", "android");
            String[] names = owner.equals(LAUNCHER) ? new String[]{
                "taskbar_stashed_small_screen", "taskbar_stashed_handle_height", "taskbar_stashed_size"
            } : new String[]{"navigation_home_handle_width", "navigation_handle_radius", "navigation_handle_bottom",
                "navigation_bar_height", "navigation_bar_frame_height", "navigation_bar_size"};
            values = owner.equals(LAUNCHER) ? new float[]{WIDTH_DP, HEIGHT_DP, BAR_DP}
                    : new float[]{WIDTH_DP, HEIGHT_DP / 2, BOTTOM_DP, BAR_DP, BAR_DP, BAR_DP};
            resources = new int[names.length];
            for (int i=0;i<names.length;i++) resources[i] = r.getIdentifier(names[i], "dimen", owner);
        }
        float replacement(int id) {
            for (int i=0;i<resources.length;i++) if (resources[i] != 0 && resources[i] == id) return values[i];
            return -1;
        }
    }

    private static void launcher(ClassLoader loader) throws ReflectiveOperationException {
        String controllerName = "com.android.launcher3.taskbar.StashedHandleViewController";
        Class<?> controller = Class.forName(controllerName, false, loader);
        Field activity = controller.getDeclaredField("mActivityRef"); activity.setAccessible(true);
        Class<?> context = Class.forName("com.android.launcher3.taskbar.TaskbarActivityContext", false, loader);
        Method phone = context.getDeclaredMethod("isPhoneGestureNavMode"); phone.setAccessible(true);
        Class<?> outline = Class.forName(controllerName + "$1", false, loader);
        Constructor<?> constructor = outline.getDeclaredConstructor(controller, int.class);
        XposedBridge.hookMethod(constructor, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                Object host = ((WeakReference<?>)activity.get(p.args[0])).get();
                if (!(host instanceof Context) || !Boolean.TRUE.equals(phone.invoke(host))) return;
                Resources r = ((Context)host).getResources();
                // Native outline center = view height - capturedHeight / 2.
                // Keep its renderer and sampling bounds; set center 7dp from
                // the bottom for a 2dp handle with a 6dp edge margin.
                p.args[1] = Math.round((2 * BOTTOM_DP + HEIGHT_DP) * r.getDisplayMetrics().density);
            }
        });
        Method deopt = XposedBridge.class.getMethod("deoptimizeMethod", Member.class);
        for (Constructor<?> method : context.getDeclaredConstructors()) deopt.invoke(null, method);
        for (Method method : context.getDeclaredMethods())
            if (method.getName().equals("init") || method.getName().equals("getDefaultTaskbarWindowSize"))
                deopt.invoke(null, method);
        floatingInsets(loader, phone, deopt);
    }

    private static void floatingInsets(ClassLoader loader, Method phone, Method deopt) throws ReflectiveOperationException {
        Class<?> controller = Class.forName("com.android.launcher3.taskbar.TaskbarInsetsController", false, loader);
        Class<?> provider = Class.forName("android.view.InsetsFrameProvider", false, loader);
        Field context = controller.getDeclaredField("context"); context.setAccessible(true);
        Method type = provider.getDeclaredMethod("getType"); type.setAccessible(true);
        Method size = provider.getDeclaredMethod("setInsetsSize", Insets.class); size.setAccessible(true);
        Method forGravity = controller.getDeclaredMethod("getInsetsForGravity", int.class, int.class);
        Method update = controller.getDeclaredMethod("setProviderInsets", provider, int.class, int.class);
        XposedBridge.hookMethod(update, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (p.hasThrowable()) return;
                try {
                    if ((Integer)type.invoke(p.args[0]) != WindowInsets.Type.navigationBars()) return;
                    if (!Boolean.TRUE.equals(phone.invoke(context.get(p.thisObject)))) return;
                    // One physical pixel is the smallest non-empty source. An
                    // empty frame loses its edge/animation direction in WM.
                    // Resolve its edge using the native gravity mapping for the
                    // current/alternate rotation before WM consumes the provider.
                    // The 16dp drawing window and touch/IME providers stay native.
                    size.invoke(p.args[0], forGravity.invoke(null, 1, (Integer)p.args[1]));
                } catch (ReflectiveOperationException | RuntimeException error) { warn(error); }
            }
        });
        // Both the current orientation and alternate rotation providers are
        // populated here before WindowManager receives the layout parameters.
        for (Method method : controller.getDeclaredMethods())
            if (method.getName().equals("onTaskbarOrBubblebarWindowHeightOrInsetsChanged"))
                deopt.invoke(null, method);
    }

    private static void warn(Throwable error) {
        if (warned) return;
        warned = true;
        android.util.Log.w("PixelClassicNavigation", "Navigation dimensions unavailable; retaining native values", error);
    }
}
