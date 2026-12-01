package dev.pixelsuite.splash;

import android.content.*;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.*;
import android.os.*;
import dev.local.sunwindowdemo.features.iconlayers.IconAssets;
import java.lang.reflect.*;

public final class NativeIconDeviceTest {
    private static int checks;
    private static void check(boolean condition, String name) { checks++; if (!condition) throw new AssertionError(name); }
    private static final String REFRESH="dev.nativecomplements.module.ICON_LAYERS_REFRESH";

    public static void main(String[] args) {
        try { verify(args); } catch (Throwable failed) { failed.printStackTrace(); System.exit(1); }
    }

    private static void verify(String[] args) throws Exception {
        Looper.prepare(); Context context=new ContextWrapper(null) {
            @Override public Resources getResources() { return Resources.getSystem(); }
        };
        check(NativeIconBridge.icon(context,"app")==null,"dependency absent");
        IconAssets.Refresh receiver=new IconAssets.Refresh();
        NativeIconBridge.capture(receiver,new IntentFilter("wrong.action"));
        check(NativeIconBridge.icon(context,"app")==null,"unrelated receiver ignored");
        NativeIconBridge.capture(receiver,new IntentFilter(REFRESH));
        check(NativeIconBridge.icon(context,"app")==null && IconAssets.reads==0,"cold cache never queried before ready");
        IconAssets.ready=true;
        check(NativeIconBridge.icon(context,"app")==null,"disabled/unmatched icons retain native splash");
        Bitmap mark=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888);
        for(int y=8;y<24;y++)for(int x=12;x<20;x++)mark.setPixel(x,y,0xffffffff);
        AdaptiveIconDrawable first=new AdaptiveIconDrawable(new ColorDrawable(0xff1263bf),new BitmapDrawable(context.getResources(),mark));
        IconAssets.colored=first;
        check(NativeIconBridge.icon(context,"app")==first,"uses NC's current coloured pack layers");
        check(LayerImage.from(NativeIconBridge.icon(context,"app"),context.getResources(),-.1f).background==0xff1263bf,"pack background fills splash");
        IconAssets.cover=new AdaptiveIconDrawable(new ColorDrawable(0xffbbccee),new BitmapDrawable(context.getResources(),mark));
        check(NativeIconBridge.icon(context,"app")==IconAssets.cover,"NC themed-cover choice has native precedence");
        IconAssets.cover=null; IconAssets.colored=new AdaptiveIconDrawable(new ColorDrawable(0xffff9900),new BitmapDrawable(context.getResources(),mark));
        for(int n=0;n<20;n++)check(LayerImage.from(NativeIconBridge.icon(context,"app"),context.getResources(),-.1f).background==0xffff9900,"reload and repeated launch use new snapshot");
        IconAssets.colored=new ColorDrawable(-1);
        check(NativeIconBridge.icon(context,"app")==null,"flat artwork cannot masquerade as separate layers");
        IconAssets.colored=null;
        check(NativeIconBridge.icon(context,"app")==null,"removal does not retain stale per-app layers");
        verifyOrigin();
        // Inspect the real installed dependency's APK without connecting or duplicating its asset host.
        if(args.length==1) {
            ClassLoader loader=new dalvik.system.PathClassLoader(args[0],ClassLoader.getSystemClassLoader().getParent());
            Class<?> real=Class.forName("dev.local.sunwindowdemo.features.iconlayers.IconAssets",false,loader);
            check(real.getClassLoader()==loader,"installed dependency API inspected in isolation");
            check(real.getMethod("ready").getReturnType()==boolean.class,"installed ready API");
            check(Drawable.class.isAssignableFrom(real.getMethod("colored",Context.class,String.class).getReturnType()),"installed coloured API");
            check(Drawable.class.isAssignableFrom(real.getMethod("cover",Context.class,String.class,Drawable.class).getReturnType()),"installed cover API");
        }
        System.out.println("PASS: "+checks+" native icon bridge, reload, dependency fallback, origin and parcel checks");
    }

    private static void verifyOrigin() {
        IBinder cookie=new Binder(); long now=5000;
        Intent launch=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName("test.app","test.app.Main"))
                .putExtra(SplashPolicy.STAMP,now).putExtra(SplashPolicy.INSET,-.18f);
        Intent base=new Intent().setComponent(new ComponentName("test.app","test.app.Old"));
        Intent prepared=LaunchOrigin.windowIntent(base,launch,SplashPolicy.LAUNCHER,cookie,0,now);
        check(prepared!=base && !base.hasExtra(SplashPolicy.COOKIE),"stored task intent remains unmodified");
        check(prepared.getExtras().getBinder(SplashPolicy.COOKIE)==cookie,"exact cookie transmitted");
        check(launch.getComponent().flattenToString().equals(prepared.getStringExtra(SplashPolicy.TARGET)),"launch component overrides stale task activity");
        check(prepared.getFloatExtra(SplashPolicy.INSET,0)==-.18f,"native icon geometry survives metadata transfer");
        Parcel parcel=Parcel.obtain();
        try {
            prepared.writeToParcel(parcel,0); parcel.setDataPosition(0);
            Intent restored=Intent.CREATOR.createFromParcel(parcel);
            check(restored.getExtras().getBinder(SplashPolicy.COOKIE)==cookie,"cookie parcel identity");
            check(restored.getLongExtra(SplashPolicy.STAMP,0)==now && restored.getFloatExtra(SplashPolicy.INSET,0)==-.18f,"stamp and geometry parcel");
        }finally{parcel.recycle();}
        Intent[] invalid={new Intent(launch).putExtra(SplashPolicy.STAMP,now-1200),new Intent(launch).putExtra(SplashPolicy.INSET,Float.NaN),
                new Intent(launch).putExtra(SplashPolicy.INSET,Float.POSITIVE_INFINITY),new Intent(launch).setAction(Intent.ACTION_VIEW),
                new Intent(launch).setComponent(null)};
        for(Intent from:invalid)check(!LaunchOrigin.windowIntent(prepared,from,SplashPolicy.LAUNCHER,cookie,0,now).hasExtra(SplashPolicy.COOKIE),"invalid launch strips stale cookie");
        check(!LaunchOrigin.windowIntent(prepared,launch,"other.app",cookie,0,now).hasExtra(SplashPolicy.COOKIE),"non-launcher origin rejected");
        check(!LaunchOrigin.windowIntent(prepared,launch,SplashPolicy.LAUNCHER,cookie,0x40,now).hasExtra(SplashPolicy.COOKIE),"snapshot origin rejected");
        check(!LaunchOrigin.windowIntent(prepared,launch,SplashPolicy.LAUNCHER,null,0,now).hasExtra(SplashPolicy.COOKIE),"missing cookie rejected");
    }
}
