package dev.pixelsuite.appearance;

import android.content.Context;
import android.content.res.Resources;
import android.util.TypedValue;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/** Probe native theme objects without registering overlays or changing the phone theme. */
public final class AppearanceAssetsDeviceTest {
    private static int checks;
    private static void check(boolean value){checks++;if(!value)throw new AssertionError("case "+checks);}
    private static Field field(Class<?> type,String name) throws Exception {
        Field f=type.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Object allocate(Class<?> type) throws Exception {
        Class<?> unsafe=Class.forName("sun.misc.Unsafe");Object u=field(unsafe,"theUnsafe").get(null);
        return unsafe.getMethod("allocateInstance",Class.class).invoke(u,type);
    }
    public static void main(String[] args) throws Exception {
        android.os.Looper.prepareMainLooper();
        Class<?> thread=Class.forName("android.app.ActivityThread");Object main=thread.getMethod("systemMain").invoke(null);
        Context system=(Context)thread.getMethod("getSystemContext").invoke(main);
        Class<?> memory=Class.forName("com.android.internal.os.ApplicationSharedMemory");
        memory.getMethod("setInstance",memory).invoke(null,memory.getMethod("create").invoke(null));
        Context host=system.createPackageContext("com.android.systemui",Context.CONTEXT_IGNORE_SECURITY|Context.CONTEXT_INCLUDE_CODE);
        try {run(host);NotificationCornersDeviceTest.run(host);SurfaceCornersDeviceTest.run(host);}
        catch(Throwable error){error.printStackTrace();System.exit(1);}
        System.exit(0);
    }
    private static void run(Context host) throws Exception {
        ClassLoader loader=host.getClassLoader();Resources r=host.getResources();
        Class<?> type=Class.forName("com.android.systemui.theme.ThemeOverlayController",false,loader);
        Object controller=allocate(type);
        field(type,"mResources").set(controller,r);field(type,"mThemeStyle").setInt(controller,1);
        field(type,"mContrast").setDouble(controller,0);
        Method create=type.getDeclaredMethod("createOverlays",int.class);create.setAccessible(true);
        Class<?> fabricated=Class.forName("android.content.om.FabricatedOverlay");
        Method set=fabricated.getDeclaredMethod("setResourceValue",String.class,int.class,int.class,String.class);
        Method dimension=fabricated.getDeclaredMethod("setResourceValue",String.class,float.class,int.class,String.class);
        type.getDeclaredMethod("newFabricatedOverlay",String.class);
        Class<?> launcher=host.createPackageContext("com.google.android.apps.nexuslauncher",Context.CONTEXT_IGNORE_SECURITY|Context.CONTEXT_INCLUDE_CODE).getClassLoader()
                .loadClass("com.android.quickstep.util.TaskCornerRadius");
        check(launcher.getDeclaredMethod("get",Context.class).getReturnType()==float.class);
        int[] tones={0xff1a73e8,0xffff0000,0xff00ff00};
        for(int seed:tones) {
            create.invoke(controller,seed);
            Object neutral=field(type,"mNeutralOverlay").get(controller);
            ClassicAppearance.framework(neutral,r,dimension,8);
            Object internal=field(fabricated,"mOverlay").get(neutral);
            List<?> entries=(List<?>)field(internal.getClass(),"entries").get(internal);
            int dims=0;
            for(Object entry:entries) {
                Class<?> e=entry.getClass();String name=(String)field(e,"resourceName").get(entry);
                if(!name.startsWith("android:dimen/"))continue;
                dims++;check(field(e,"dataType").getInt(entry)==TypedValue.TYPE_DIMENSION);
                int value=field(e,"data").getInt(entry);
                check(Math.abs(TypedValue.complexToDimension(value,r.getDisplayMetrics())-8*r.getDisplayMetrics().density)<.01f);
                check(!name.contains("rounded_corner") && !name.contains("shadow"));
            }
            check(dims==4);
            int modified=0;boolean primary=false,background=false,active=false;
            Object dynamic=field(type,"mDynamicOverlay").get(controller);
            internal=field(fabricated,"mOverlay").get(dynamic);
            entries=(List<?>)field(internal.getClass(),"entries").get(internal);
            // Snapshot: FabricatedOverlay appends entries when setResourceValue is called.
            Object[] originals=entries.toArray();
            for(Object entry:originals) {
                Class<?> e=entry.getClass();String name=(String)field(e,"resourceName").get(entry);
                Integer color=ClassicPalette.color(name);if(color==null)continue;
                set.invoke(dynamic,name,TypedValue.TYPE_INT_COLOR_ARGB8,color,null);modified++;
                if(name.equals("android:color/system_primary_light")){check(color==ClassicPalette.BLUE);primary=true;}
                if(name.equals("android:color/system_background_light")){check(color==0xffffffff);background=true;}
                if(name.equals("android:color/system_shade_active_light")){check(color==ClassicPalette.BLUE);active=true;}
            }
            check(modified>40 && primary && background && active);
        }
        int radius=r.getIdentifier("rounded_corner_radius","dimen","android");
        check(radius!=0 && r.getDimension(radius)>0);
        System.out.println("PASS Android 17 appearance ABI, native theme generation for three wallpaper seeds, 8dp overlay encoding and Google blue/light/dark roles: "+checks+" checks; live overlays untouched");
    }
}
