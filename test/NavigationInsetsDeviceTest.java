package dev.pixelsuite.navigation;

import android.content.Context;
import android.graphics.Insets;
import android.graphics.Rect;
import android.os.*;
import android.view.*;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.*;

/** Actual native providers and source calculations; no windows or service instances. */
public final class NavigationInsetsDeviceTest {
    static int checks;
    static void check(boolean v,String reason){checks++;if(!v)throw new AssertionError(reason);}
    static Field field(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    static Object allocate(Class<?> type)throws Exception{Class<?> u=Class.forName("sun.misc.Unsafe");Object instance=field(u,"theUnsafe").get(null);return u.getMethod("allocateInstance",Class.class).invoke(instance,type);}
    public static void main(String[] args)throws Throwable {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace(System.out);System.exit(1);});
        Looper.prepareMainLooper();Class<?> at=Class.forName("android.app.ActivityThread");Object main=at.getMethod("systemMain").invoke(null);
        Context system=(Context)at.getMethod("getSystemContext").invoke(main),host=system.createPackageContext("com.google.android.apps.nexuslauncher",3);ClassLoader loader=host.getClassLoader();
        ClassicNavigation.install(loader,true);
        Class<?> controller=loader.loadClass("com.android.launcher3.taskbar.TaskbarInsetsController"),contextType=loader.loadClass("com.android.launcher3.taskbar.TaskbarActivityContext");Object owner=allocate(contextType),adapter=allocate(controller);
        Field profileField=field(contextType,"mDeviceProfile");Object profile=allocate(profileField.getType());profileField.set(owner,profile);
        Field propertiesField=field(profile.getClass(),"mDeviceProperties");Object properties=allocate(propertiesField.getType());propertiesField.set(profile,properties);
        Field phone=field(properties.getClass(),"isPhone");phone.setBoolean(properties,true);
        Field taskbar=field(properties.getClass(),"taskbarConfiguration");Object config=allocate(taskbar.getType());taskbar.set(properties,config);field(config.getClass(),"isTaskbarPresent").setBoolean(config,false);
        Field navMode=field(contextType,"mNavMode");navMode.set(owner,field(navMode.getType(),"NO_BUTTON").get(null));
        check((Boolean)contextType.getDeclaredMethod("isPhoneGestureNavMode").invoke(owner),"native phone-gesture predicate accepts isolated data model");field(controller,"context").set(adapter,owner);
        Class<?> provider=Class.forName("android.view.InsetsFrameProvider");Constructor<?> ctor=provider.getConstructor(Object.class,int.class,int.class);
        Method set=provider.getDeclaredMethod("setInsetsSize",Insets.class),get=provider.getDeclaredMethod("getInsetsSize"),update=controller.getDeclaredMethod("setProviderInsets",provider,int.class,int.class);
        check(XposedBridge.hooks.containsKey(update),"production provider hook registered against real current launcher");
        Class<?> source=Class.forName("android.view.InsetsSource");Constructor<?> sourceCtor=source.getConstructor(int.class,int.class);Method frame=source.getMethod("setFrame",int.class,int.class,int.class,int.class),visible=source.getMethod("setVisible",boolean.class),calculate=source.getMethod("calculateInsets",Rect.class,Rect.class,boolean.class);
        Rect window=new Rect(0,0,1200,2670);
        for(int rotation=0;rotation<4;rotation++)for(int gravity:new int[]{Gravity.BOTTOM,Gravity.START,Gravity.END}){
            Object p=ctor.newInstance(new Binder(),0,WindowInsets.Type.navigationBars());set.invoke(p,Insets.of(0,0,0,52));XposedBridge.Param call=XposedBridge.before(update,adapter,p,gravity,rotation);XposedBridge.after(update,call);
            Insets actual=(Insets)get.invoke(p),expected=gravity==Gravity.BOTTOM?Insets.of(0,0,0,1):gravity==Gravity.START?Insets.of(1,0,0,0):Insets.of(0,0,1,0);
            check(actual.equals(expected),"real provider reports exactly one physical pixel at its own edge");
            Object s=sourceCtor.newInstance(7,WindowInsets.Type.navigationBars());Rect bounds=gravity==Gravity.BOTTOM?new Rect(0,2669,1200,2670):gravity==Gravity.START?new Rect(0,0,1,2670):new Rect(1199,0,1200,2670);
            frame.invoke(s,bounds.left,bounds.top,bounds.right,bounds.bottom);visible.invoke(s,true);source.getMethod("updateSideHint",Rect.class).invoke(s,window);
            check(calculate.invoke(s,window,window,false).equals(expected),"native visible source has a nonzero directional inset");
            visible.invoke(s,false);check(calculate.invoke(s,window,window,false).equals(Insets.NONE),"native hidden source reports zero app reservation");
            check(calculate.invoke(s,window,window,true).equals(expected),"ignore-visibility calculation retains edge after hiding");
            Object other=ctor.newInstance(new Binder(),1,WindowInsets.Type.mandatorySystemGestures());Insets touch=Insets.of(0,0,0,104);set.invoke(other,touch);call=XposedBridge.before(update,adapter,other,gravity,rotation);XposedBridge.after(update,call);check(get.invoke(other).equals(touch),"native gesture provider remains intact");
        }
        phone.setBoolean(properties,false);Object p=ctor.newInstance(new Binder(),0,WindowInsets.Type.navigationBars());Insets original=Insets.of(0,0,0,52);set.invoke(p,original);XposedBridge.Param call=XposedBridge.before(update,adapter,p,Gravity.BOTTOM,0);XposedBridge.after(update,call);check(get.invoke(p).equals(original),"tablet or taskbar layout retains native reservation");
        System.out.println("PASS navigation inset device probe: "+checks+" actual launcher/provider/source checks; 1px edge, visible/hidden, all rotations and protected gesture/tablet providers. No window, install or restart.");System.exit(0);
    }
}
