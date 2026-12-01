package dev.pixelsuite.splash;

import android.app.ActivityManager;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;

public final class LaunchOrigin {
    /** Only the transient StartingWindowInfo is changed; never mutate the task's stored intent. */
    static Intent windowIntent(Intent base, Intent from, String caller, IBinder cookie, int flags, long now) {
        if (base==null) return null;
        boolean valid = SplashPolicy.LAUNCHER.equals(caller) && cookie!=null && SplashPolicy.freshWindow(1,flags)
                && from!=null && from.getComponent()!=null && Intent.ACTION_MAIN.equals(from.getAction()) && from.hasCategory(Intent.CATEGORY_LAUNCHER)
                && SplashPolicy.fresh(from.getLongExtra(SplashPolicy.STAMP,0L),now) && SplashPolicy.validInset(from.getFloatExtra(SplashPolicy.INSET,Float.NaN));
        if (!valid && !base.hasExtra(SplashPolicy.COOKIE) && !base.hasExtra(SplashPolicy.STAMP) && !base.hasExtra(SplashPolicy.INSET) && !base.hasExtra(SplashPolicy.TARGET)) return base;
        Intent copy=new Intent(base); copy.removeExtra(SplashPolicy.COOKIE); copy.removeExtra(SplashPolicy.STAMP); copy.removeExtra(SplashPolicy.INSET); copy.removeExtra(SplashPolicy.TARGET);
        if (valid) {
            Bundle extra=new Bundle(); extra.putBinder(SplashPolicy.COOKIE,cookie);
            extra.putLong(SplashPolicy.STAMP,from.getLongExtra(SplashPolicy.STAMP,0L)); extra.putFloat(SplashPolicy.INSET,from.getFloatExtra(SplashPolicy.INSET,Float.NaN));
            extra.putString(SplashPolicy.TARGET,from.getComponent().flattenToString());
            copy.putExtras(extra);
        }
        return copy;
    }

    public static void install(ClassLoader loader) {
        try {
            Class<?> task=loader.loadClass("com.android.server.wm.Task"), record=loader.loadClass("com.android.server.wm.ActivityRecord"), window=loader.loadClass("android.window.StartingWindowInfo");
            Field caller=record.getField("launchedFromPackage"), intent=record.getField("intent"), cookie=record.getField("mLaunchCookie");
            Field flags=window.getField("startingWindowTypeParameter"), info=window.getField("taskInfo");
            XposedBridge.hookMethod(task.getDeclaredMethod("getStartingWindowInfo",record),new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam call) throws Exception {
                    Object result=call.getResult(), activity=call.args[0]; if (result==null || activity==null) return;
                    ActivityManager.RunningTaskInfo running=(ActivityManager.RunningTaskInfo)info.get(result);
                    if (running==null || running.baseIntent==null) return;
                    running.baseIntent=windowIntent(running.baseIntent,(Intent)intent.get(activity),(String)caller.get(activity),
                            (IBinder)cookie.get(activity),flags.getInt(result),SystemClock.uptimeMillis());
                }
            });
        } catch (Exception failure) { Log.w("PixelSuiteSplash","Window origin unavailable",failure); }
    }
}
