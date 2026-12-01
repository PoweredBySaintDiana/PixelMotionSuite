package dev.pixelsuite.splash;

import android.app.ActivityManager;
import android.app.BroadcastOptions;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.os.*;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;

public final class ShellSplash {
    private static final ThreadLocal<Window> current=new ThreadLocal<>();

    private static final class Window {
        final Object drawer;
        final IBinder cookie;
        final long stamp;
        final float inset;
        final String target;
        LayerImage image;
        int size;
        Window(Object drawer, IBinder cookie, long stamp, float inset, String target) {
            this.drawer=drawer; this.cookie=cookie; this.stamp=stamp; this.inset=inset; this.target=target;
        }
    }

    private static void accepted(Context context, Window window) {
        try {
            Intent reply=new Intent(SplashPolicy.ACCEPTED).setPackage(SplashPolicy.LAUNCHER)
                    .addFlags(Intent.FLAG_RECEIVER_REGISTERED_ONLY|Intent.FLAG_RECEIVER_FOREGROUND);
            Bundle data=new Bundle(); data.putBinder("cookie",window.cookie); data.putString("target",window.target); reply.putExtras(data);
            BroadcastOptions identity=BroadcastOptions.makeBasic(); identity.setShareIdentityEnabled(true);
            context.sendBroadcast(reply,null,identity.toBundle());
        } catch (RuntimeException failure) { Log.d("PixelSuiteSplash","No launch acknowledgement",failure); }
    }

    private static Field privateField(Class<?> type,String name) throws Exception {
        Field result=type.getDeclaredField(name); result.setAccessible(true); return result;
    }

    public static void install(ClassLoader loader) {
        try {
            NativeIconBridge.install();
            Class<?> drawer=loader.loadClass("com.android.wm.shell.startingsurface.SplashscreenContentDrawer"), builder=loader.loadClass(drawer.getName()+"$SplashViewBuilder");
            Class<?> platform=loader.loadClass("android.window.SplashScreenView$Builder"), window=loader.loadClass("android.window.StartingWindowInfo");
            Class<?> callback=loader.loadClass("com.android.wm.shell.startingsurface.SplashscreenWindowCreator$$ExternalSyntheticLambda4");
            Field task=window.getField("taskInfo"), flags=window.getField("startingWindowTypeParameter"), context=drawer.getField("mContext"), work=drawer.getField("mSplashscreenWorkerHandler");
            Field parent=builder.getField("this$0"), type=builder.getField("mSuggestType"), attrs=drawer.getField("mTmpAttrs"), overlay=builder.getField("mOverlayDrawable");
            Field custom=attrs.getType().getField("mSplashScreenIcon"), brand=attrs.getType().getField("mBrandingImage"), activity=builder.getField("mActivityInfo"), size=drawer.getField("mIconSize");
            Field center=privateField(platform,"mIconDrawable"), back=privateField(platform,"mIconBackground"), color=privateField(platform,"mBackgroundColor"), iconSize=privateField(platform,"mIconSize");
            XposedBridge.hookMethod(platform.getDeclaredMethod("build"),new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam call) throws Exception {
                    Window frame=current.get();
                    if (frame==null || frame.image==null || frame.size<=0 || center.get(call.thisObject)==null || iconSize.getInt(call.thisObject)<=0) return;
                    LayerImage layers=frame.image; frame.image=null;
                    Bitmap image=Bitmap.createBitmap(layers.foreground,SplashPolicy.SIZE,SplashPolicy.SIZE,Bitmap.Config.ARGB_8888);
                    Context shell=(Context)context.get(frame.drawer); image.setDensity(shell.getResources().getDisplayMetrics().densityDpi);
                    BitmapDrawable foreground=new BitmapDrawable(shell.getResources(),image); foreground.setFilterBitmap(true);
                    color.setInt(call.thisObject,layers.background); back.set(call.thisObject,null); center.set(call.thisObject,foreground); iconSize.setInt(call.thisObject,frame.size);
                    call.setObjectExtra("accepted",frame);
                }
                @Override protected void afterHookedMethod(MethodHookParam call) throws Exception {
                    Window frame=(Window)call.getObjectExtra("accepted");
                    if (frame!=null && !call.hasThrowable() && call.getResult()!=null) accepted((Context)context.get(frame.drawer),frame);
                }
            });
            // Inspect the app's original attributes before NC temporarily supplies its own splash icon.
            XposedBridge.hookMethod(builder.getDeclaredMethod("build"),new XC_MethodHook(10000) {
                @Override protected void beforeHookedMethod(MethodHookParam call) throws Exception {
                    Window frame=current.get(); if (frame==null || frame.drawer!=parent.get(call.thisObject)) return;
                    frame.image=null;
                    Object attributes=attrs.get(frame.drawer); ActivityInfo info=(ActivityInfo)activity.get(call.thisObject);
                    if (type.getInt(call.thisObject)!=1 || overlay.get(call.thisObject)!=null || custom.get(attributes)!=null || brand.get(attributes)!=null
                            || info==null || info.applicationInfo==null || !android.os.Process.myUserHandle().equals(UserHandle.getUserHandleForUid(info.applicationInfo.uid))
                            || !frame.target.equals(new ComponentName(info.packageName,info.name).flattenToString())
                            || !SplashPolicy.fresh(frame.stamp,SystemClock.uptimeMillis())) return;
                    Context shell=(Context)context.get(frame.drawer);
                    AdaptiveIconDrawable icon=NativeIconBridge.icon(shell,info.packageName); if (icon==null) return;
                    frame.image=LayerImage.from(icon,shell.getResources(),frame.inset); frame.size=size.getInt(frame.drawer);
                }
                @Override protected void afterHookedMethod(MethodHookParam call) { Window frame=current.get(); if (frame!=null) frame.image=null; }
            });
            XposedBridge.hookMethod(drawer.getDeclaredMethod("makeSplashScreenContentView",Context.class,window,int.class,callback),new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam call) throws Exception {
                    call.setObjectExtra("previousWindow",current.get()); current.remove();
                    if (!SplashPolicy.freshWindow((Integer)call.args[2],flags.getInt(call.args[1])) || Looper.myLooper()==Looper.getMainLooper()
                            || ((Handler)work.get(call.thisObject)).getLooper()!=Looper.myLooper()) return;
                    ActivityManager.RunningTaskInfo info=(ActivityManager.RunningTaskInfo)task.get(call.args[1]);
                    if (info==null || info.baseIntent==null || info.baseIntent.getExtras()==null) return;
                    Bundle data=info.baseIntent.getExtras(); IBinder key=data.getBinder(SplashPolicy.COOKIE);
                    long stamp=data.getLong(SplashPolicy.STAMP); float inset=data.getFloat(SplashPolicy.INSET,Float.NaN); String target=data.getString(SplashPolicy.TARGET);
                    if (key!=null && target!=null && SplashPolicy.fresh(stamp,SystemClock.uptimeMillis()) && SplashPolicy.validInset(inset))
                        current.set(new Window(call.thisObject,key,stamp,inset,target));
                }
                @Override protected void afterHookedMethod(MethodHookParam call) {
                    Window previous=(Window)call.getObjectExtra("previousWindow"); if (previous==null) current.remove(); else current.set(previous);
                }
            });
        } catch (Exception failure) { Log.w("PixelSuiteSplash","System splash layout unavailable",failure); }
    }
}
