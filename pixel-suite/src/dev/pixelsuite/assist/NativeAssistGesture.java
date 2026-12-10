package dev.pixelsuite.assist;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;

/** Restore the native assistant gesture default only for NavBarHelper's settings read. */
final class NativeAssistGesture {
    private static boolean installed,warned;
    static synchronized void install(ClassLoader loader) {
        if(installed)return;
        try {
            Class<?> helper=Class.forName("com.android.systemui.navigationbar.NavBarHelper",false,loader);
            Field context=helper.getDeclaredField("mContext");context.setAccessible(true);
            // Fail closed on an incompatible host. The helper retains its component,
            // navigation mode, user and Settings.Secure checks and notifies Quickstep.
            helper.getDeclaredMethod("updateAssistantAvailability");
            helper.getDeclaredField("mAssistantTouchGestureEnabled");
            helper.getDeclaredField("mAssistantAvailable");
            XposedBridge.hookAllConstructors(helper,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if(p.hasThrowable())return;
                    try {
                        Context original=(Context)context.get(p.thisObject);
                        context.set(p.thisObject,context(original));
                        // Its normal registration callback computes availability after
                        // Dagger has finished construction. Do not invoke lazy DI here.
                    } catch(Throwable error){warn(error);}
                }
            });
            installed=true;
        } catch(Throwable error){warn(error);}
    }

    static Context context(Context host) {
        if(host instanceof GestureContext)return host;
        Resources original=host.getResources();
        int defaultId=original.getIdentifier("config_assistTouchGestureEnabledDefault","bool","android");
        if(defaultId==0)throw new IllegalStateException("Native assistant gesture default not found");
        Resources adapted=new Resources(original.getAssets(),original.getDisplayMetrics(),original.getConfiguration()) {
            @Override public boolean getBoolean(int id) {
                // This is only the absent-setting fallback. An explicit system
                // preference (0 or 1) still wins in the unchanged native method.
                return id==defaultId || original.getBoolean(id);
            }
            @Override public Configuration getConfiguration(){return original.getConfiguration();}
            @Override public DisplayMetrics getDisplayMetrics(){return original.getDisplayMetrics();}
        };
        return new GestureContext(host,adapted);
    }

    private static final class GestureContext extends ContextWrapper {
        final Resources resources;
        GestureContext(Context host,Resources resources){super(host);this.resources=resources;}
        @Override public Resources getResources(){return resources;}
    }
    private static void warn(Throwable error) {
        if(!warned){warned=true;Log.w("PixelSuite","Native assistant gesture default unavailable",error);}
    }
    private NativeAssistGesture() { }
}
