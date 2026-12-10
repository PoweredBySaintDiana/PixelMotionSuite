package dev.pixelsuite.appearance;

import android.content.res.Resources;
import android.util.Log;
import android.util.TypedValue;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Member;

/** Reuse SystemUI's normal theme overlay transaction, including update and restore. */
public final class ClassicAppearance {
    private static final ThreadLocal<Boolean> CREATING=new ThreadLocal<>();
    private static boolean installed,warned;

    public static synchronized void install(ClassLoader loader,boolean launcher,boolean corners,int dp,boolean blue) {
        if(installed)return;
        if(corners)try { ClassicCorners.install(launcher,dp); }
        catch(Throwable error){warn(error);}
        if(!launcher && (corners || blue))try { theme(loader,corners,dp,blue); }
        catch(Throwable error){warn(error);}
        installed=true;
    }

    private static void theme(ClassLoader loader,boolean corners,int dp,boolean blue) throws ReflectiveOperationException {
        Class<?> controller=Class.forName("com.android.systemui.theme.ThemeOverlayController",false,loader);
        Class<?> fabricated=Class.forName("android.content.om.FabricatedOverlay",false,loader);
        Method create=controller.getDeclaredMethod("createOverlays",int.class);
        Method make=controller.getDeclaredMethod("newFabricatedOverlay",String.class);
        Method set=fabricated.getDeclaredMethod("setResourceValue",String.class,int.class,int.class,String.class);
        Method dimension=fabricated.getDeclaredMethod("setResourceValue",String.class,float.class,int.class,String.class);
        Field resources=controller.getDeclaredField("mResources");resources.setAccessible(true);
        if(blue)XposedBridge.hookMethod(set,new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                if(!Boolean.TRUE.equals(CREATING.get()) || (Integer)p.args[1]!=TypedValue.TYPE_INT_COLOR_ARGB8)return;
                Integer fixed=ClassicPalette.color((String)p.args[0]);
                if(fixed!=null)p.args[2]=fixed;
            }
        });
        if(corners)XposedBridge.hookMethod(make,new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if(p.hasThrowable() || p.getResult()==null || !"neutral".equals(p.args[0]))return;
                try { framework(p.getResult(),(Resources)resources.get(p.thisObject),dimension,dp); }
                catch(Throwable error){warn(error);}
            }
        });
        XposedBridge.hookMethod(create,new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                p.setObjectExtra("pixelsuite.appearance.previous",CREATING.get());
                CREATING.set(Boolean.TRUE);
                if(blue)p.args[0]=ClassicPalette.BLUE;
            }
            @Override protected void afterHookedMethod(MethodHookParam p) {
                Object previous=p.getObjectExtra("pixelsuite.appearance.previous");
                if(previous==null)CREATING.remove();else CREATING.set((Boolean)previous);
            }
        });
        // Existing dex profiles can inline the small resource setter and overlay
        // factory. Deopt their known native callers once during module loading.
        try {
            Method deopt=XposedBridge.class.getMethod("deoptimizeMethod",Member.class);
            deopt.invoke(null,create);
            if(blue)for(Method method:Class.forName(
                    "com.android.systemui.theme.ThemeOverlayController$$ExternalSyntheticLambda3",false,loader).getDeclaredMethods())
                if(method.getName().equals("accept"))deopt.invoke(null,method);
        } catch(ReflectiveOperationException unavailable){warn(unavailable);}
    }

    static void framework(Object overlay,Resources resources,Method set,int dp) throws ReflectiveOperationException {
        // Native theme overlays target android. They are rebuilt in one native
        // transaction on restart, theme/user changes and wallpaper changes.
        // No new permanent overlay, secure setting or root service is created.
        for(String name:ClassicCorners.FRAMEWORK)if(resources.getIdentifier(name,"dimen","android")!=0)
            set.invoke(overlay,"android:dimen/"+name,(float)dp,TypedValue.COMPLEX_UNIT_DIP,null);
    }
    private static void warn(Throwable error) {
        if(!warned){warned=true;Log.w("PixelSuite","Classic appearance adapter unavailable",error);}
    }
    private ClassicAppearance() { }
}
