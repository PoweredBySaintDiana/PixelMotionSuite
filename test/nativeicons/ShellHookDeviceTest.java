package dev.pixelsuite.splash;

import android.app.ActivityManager;
import android.content.*;
import android.content.pm.*;
import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import com.android.wm.shell.startingsurface.*;
import de.robv.android.xposed.*;
import dev.local.sunwindowdemo.features.iconlayers.IconAssets;
import java.lang.reflect.*;

/** Executes our real Shell callbacks around NC's temporary attribute replacement. */
public final class ShellHookDeviceTest {
    private static int checks;
    private static void check(boolean value,String name){checks++;if(!value)throw new AssertionError(name);}
    private static Intent reply;
    private static final Context context=new ContextWrapper(null){
        @Override public Resources getResources(){return Resources.getSystem();}
        @Override public void sendBroadcast(Intent intent,String permission,Bundle options){reply=intent;}
    };
    private static Field field(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    public static void main(String[] args){try{verify();}catch(Throwable failed){failed.printStackTrace();System.exit(1);}}

    private static void verify()throws Throwable{
        Looper.prepare();
        NativeIconBridge.capture(new IconAssets.Refresh(),new IntentFilter("dev.nativecomplements.module.ICON_LAYERS_REFRESH"));
        IconAssets.ready=true;
        Bitmap mark=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888);
        for(int y=8;y<24;y++)for(int x=12;x<20;x++)mark.setPixel(x,y,0xffffffff);
        IconAssets.colored=new AdaptiveIconDrawable(new ColorDrawable(0xff1263bf),new BitmapDrawable(context.getResources(),mark));
        ShellSplash.install(ShellHookDeviceTest.class.getClassLoader());
        SplashscreenContentDrawer drawer=new SplashscreenContentDrawer();drawer.mContext=context;drawer.mSplashscreenWorkerHandler=new Handler(Looper.myLooper());
        SplashscreenContentDrawer.SplashViewBuilder shell=new SplashscreenContentDrawer.SplashViewBuilder();shell.this$0=drawer;
        ActivityInfo info=new ActivityInfo();info.packageName="test.app";info.name="test.app.Main";info.applicationInfo=new ApplicationInfo();info.applicationInfo.uid=android.os.Process.myUid();shell.mActivityInfo=info;
        Method build=shell.getClass().getMethod("build");
        // NC's default-priority hook supplies an icon only for the duration of this builder.
        XposedBridge.hookMethod(build,new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p){p.setObjectExtra("old",drawer.mTmpAttrs.mSplashScreenIcon);drawer.mTmpAttrs.mSplashScreenIcon=IconAssets.colored;}
            @Override protected void afterHookedMethod(MethodHookParam p){drawer.mTmpAttrs.mSplashScreenIcon=(Drawable)p.getObjectExtra("old");}
        });
        Class<?> platform=Class.forName("android.window.SplashScreenView$Builder");
        Method finish=platform.getDeclaredMethod("build");
        Class<?> window=Class.forName("android.window.StartingWindowInfo");
        Method make=drawer.getClass().getMethod("makeSplashScreenContentView",Context.class,window,int.class,SplashscreenWindowCreator$$ExternalSyntheticLambda4.class);
        Field color=field(platform,"mBackgroundColor"),icon=field(platform,"mIconDrawable"),size=field(platform,"mIconSize");
        IBinder cookie=new Binder();
        Intent from=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(info.packageName,info.name))
                .putExtra(SplashPolicy.STAMP,SystemClock.uptimeMillis()).putExtra(SplashPolicy.INSET,-.18f);
        Object starting=window.getConstructor().newInstance();ActivityManager.RunningTaskInfo task=new ActivityManager.RunningTaskInfo();
        task.baseIntent=LaunchOrigin.windowIntent(new Intent(),from,SplashPolicy.LAUNCHER,cookie,0,SystemClock.uptimeMillis());window.getField("taskInfo").set(starting,task);
        for(int scenario=0;scenario<10;scenario++){
            reply=null;drawer.mTmpAttrs.mSplashScreenIcon=null;drawer.mTmpAttrs.mBrandingImage=null;shell.mOverlayDrawable=null;shell.mSuggestType=1;info.name="test.app.Main";info.applicationInfo.uid=android.os.Process.myUid();
            IconAssets.ready=true;window.getField("startingWindowTypeParameter").setInt(starting,0);
            task.baseIntent=LaunchOrigin.windowIntent(new Intent(),from,SplashPolicy.LAUNCHER,cookie,0,SystemClock.uptimeMillis());
            if(scenario==1)drawer.mTmpAttrs.mSplashScreenIcon=new ColorDrawable(-1);
            if(scenario==2)drawer.mTmpAttrs.mBrandingImage=new ColorDrawable(-1);
            if(scenario==3)shell.mOverlayDrawable=new ColorDrawable(-1);
            if(scenario==4)shell.mSuggestType=3;
            if(scenario==5)info.name="test.app.Other";
            if(scenario==6)IconAssets.ready=false;
            if(scenario==7)window.getField("startingWindowTypeParameter").setInt(starting,0x40);
            if(scenario==8)info.applicationInfo.uid+=100000;
            if(scenario==9)task.baseIntent.removeExtra(SplashPolicy.COOKIE);
            Object nativeBuilder=platform.getConstructor(Context.class).newInstance(context);
            color.setInt(nativeBuilder,0xffededed);icon.set(nativeBuilder,new ColorDrawable(-1));size.setInt(nativeBuilder,144);
            Drawable previous=drawer.mTmpAttrs.mSplashScreenIcon;
            XposedBridge.run(make,drawer,new Object[]{context,starting,1,null},()->XposedBridge.run(build,shell,new Object[0],()->{
                check(drawer.mTmpAttrs.mSplashScreenIcon==IconAssets.colored,"NC temporarily owns the shell attribute");
                return XposedBridge.run(finish,nativeBuilder,new Object[0],()->new Object());
            }));
            check(drawer.mTmpAttrs.mSplashScreenIcon==previous,"NC attribute restored");
            check(color.getInt(nativeBuilder)==(scenario==0?0xff1263bf:0xffededed),"only eligible ordinary launch recoloured, scenario="+scenario);
            check((reply!=null)==(scenario==0),"ack only after successful layered build, scenario="+scenario);
            if(scenario==0){
                check(reply.getExtras().getBinder("cookie")==cookie,"ack exact launch cookie");
                BitmapDrawable foreground=(BitmapDrawable)icon.get(nativeBuilder);
                check(foreground.getBitmap().getPixel(0,0)==0 && foreground.getBitmap().getPixel(72,72)==-1,"center contains foreground alone");
            }
        }
        System.out.println("PASS: "+checks+" real Shell callback ordering, layered takeover, custom/brand/snapshot/profile guards and acknowledgement checks");
    }
}
