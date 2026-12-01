package dev.pixelsuite.splash;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.IntentFilter;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Method;

/** Reads NativeComplements' existing SystemUI snapshot; never creates another asset host. */
final class NativeIconBridge {
    private static final String ASSETS = "dev.local.sunwindowdemo.features.iconlayers.IconAssets";
    private static final String REFRESH = "dev.nativecomplements.module.ICON_LAYERS_REFRESH";
    private static volatile Source source;
    private static boolean installed;

    private static final class Source {
        final ClassLoader loader;
        final Method ready, cover, colored;
        Source(ClassLoader loader) throws ReflectiveOperationException {
            this.loader = loader;
            Class<?> assets = Class.forName(ASSETS, false, loader);
            ready = assets.getMethod("ready");
            cover = assets.getMethod("cover", Context.class, String.class, Drawable.class);
            colored = assets.getMethod("colored", Context.class, String.class);
        }
    }

    static synchronized void install() throws ReflectiveOperationException {
        if (installed) return;
        Method register = ContextWrapper.class.getDeclaredMethod("registerReceiver", BroadcastReceiver.class,
                IntentFilter.class, String.class, Handler.class, int.class);
        XposedBridge.hookMethod(register, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam call) {
                if (!call.hasThrowable()) capture(call.args[0], call.args[1]);
            }
        });
        installed = true;
    }

    static void capture(Object receiver, Object filter) {
        if (!(receiver instanceof BroadcastReceiver) || !(filter instanceof IntentFilter)
                || !receiver.getClass().getName().startsWith(ASSETS + "$")) return;
        if (!((IntentFilter) filter).hasAction(REFRESH)) return;
        ClassLoader loader = receiver.getClass().getClassLoader();
        Source previous = source;
        if (previous != null && previous.loader == loader) return;
        try {
            source = new Source(loader);
            Log.i("PixelSuiteSplash", "NativeComplements icon cache connected");
        } catch (ReflectiveOperationException | LinkageError failure) {
            Log.w("PixelSuiteSplash", "NativeComplements icon API unavailable", failure);
        }
    }

    static AdaptiveIconDrawable icon(Context context, String pkg) {
        Source current = source;
        if (current == null || context == null || pkg == null) return null;
        try {
            if (!Boolean.TRUE.equals(current.ready.invoke(null))) return null;
            // Follow NC's own splash policy, including its optional system themed colours.
            Object result = current.cover.invoke(null, context, pkg, null);
            if (result == null) result = current.colored.invoke(null, context, pkg);
            return result instanceof AdaptiveIconDrawable ? (AdaptiveIconDrawable) result : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return null;
        }
    }
}
