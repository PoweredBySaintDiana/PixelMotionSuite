package dev.pixelsuite.status;

import android.content.res.Resources;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** One source for initial inflation, configuration reloads and imported Compose rows. */
final class StatusIconSizing {
    private static final float GLYPH_VIEWPORT_SCALE = 1f;
    private static final String[] SIGNAL_DIMENS = {
        "status_bar_mobile_signal_size", "status_bar_mobile_signal_size_updated",
        "status_bar_wifi_signal_size", "status_bar_wifi_signal_height_updated"
    };
    private static final WeakHashMap<Resources,Ids> SOURCES = new WeakHashMap<>();
    private static boolean installed;

    static synchronized void install(ClassLoader loader) throws ReflectiveOperationException {
        if (installed) return;
        installed = true;
        // Only these status-bar dimensions are redirected. Tile artwork, margins,
        // container heights and notification resources retain their own values.
        for (String name : new String[] { "getDimension", "getDimensionPixelSize", "getDimensionPixelOffset" }) {
            final boolean floating = name.equals("getDimension");
            XposedBridge.hookMethod(Resources.class.getMethod(name, int.class), new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    Resources resources = (Resources)p.thisObject;
                    int id = (Integer)p.args[0];
                    // Fast rejection before looking up the Resources-specific IDs.
                    int packageId = id >>> 24;
                    if (packageId != 0x7f && packageId != 1) return;
                    Ids ids = ids(resources);
                    if (!ids.replaces(id)) return;
                    // Q vectors include transparent padding. A modest allowance
                    // aligns their visible silhouettes with notification icons.
                    float size = pixels(resources) * GLYPH_VIEWPORT_SCALE;
                    if (floating) p.setResult(Float.valueOf(size));
                    else p.setResult(Integer.valueOf(Math.round(size)));
                }
            });
        }
        // The supplied APK inlines these resource reads in its configuration paths.
        // Deoptimize only those dimension-loading callers, never framework resources.
        deoptimize(loader, "com.android.systemui.statusbar.StatusBarIconView", "reloadDimens$3");
        deoptimize(loader, "com.android.systemui.statusbar.pipeline.mobile.ui.view.ModernStatusBarMobileView",
                "configureLayoutForNewStatusBarIcons");
        deoptimize(loader, "com.android.systemui.statusbar.pipeline.mobile.ui.view.ModernStatusBarMobileView",
                "onConfigurationChanged");
        deoptimize(loader, "com.android.systemui.statusbar.pipeline.wifi.ui.view.ModernStatusBarWifiView", "updateDimensions");
        deoptimize(loader, "com.android.systemui.statusbar.pipeline.wifi.ui.view.ModernStatusBarWifiView", "onConfigurationChanged");
    }

    static int pixels(View view) {
        return pixels(view.getResources());
    }

    private static int pixels(Resources resources) {
        int id = ids(resources).notification;
        return id == 0 ? Math.round(15 * resources.getDisplayMetrics().density) : resources.getDimensionPixelSize(id);
    }

    private static synchronized Ids ids(Resources resources) {
        Ids result = SOURCES.get(resources);
        if (result == null) { result = new Ids(resources); SOURCES.put(resources, result); }
        return result;
    }

    private static final class Ids {
        final int notification, system;
        final int[] signals = new int[SIGNAL_DIMENS.length];
        Ids(Resources r) {
            notification = r.getIdentifier("status_bar_icon_drawing_size", "dimen", "com.android.systemui");
            // Module assets and unrelated package Resources must not share 0x7f IDs.
            system = notification == 0 ? 0 : r.getIdentifier("status_bar_system_icon_size", "dimen", "android");
            if (notification != 0) for (int i=0;i<signals.length;i++)
                signals[i] = r.getIdentifier(SIGNAL_DIMENS[i], "dimen", "com.android.systemui");
        }
        boolean replaces(int id) {
            if (id == 0 || id == notification) return false;
            if (id == system) return true;
            for (int candidate : signals) if (id == candidate) return true;
            return false;
        }
    }

    private static void deoptimize(ClassLoader loader, String type, String method) throws ReflectiveOperationException {
        Method deopt = XposedBridge.class.getMethod("deoptimizeMethod", java.lang.reflect.Member.class);
        for (Method candidate : Class.forName(type, false, loader).getDeclaredMethods())
            if (candidate.getName().equals(method)) deopt.invoke(null, candidate);
    }
}
