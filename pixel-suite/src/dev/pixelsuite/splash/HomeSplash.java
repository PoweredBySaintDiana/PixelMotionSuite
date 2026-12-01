package dev.pixelsuite.splash;

import android.app.ActivityOptions;
import android.content.*;
import android.graphics.Rect;
import android.os.*;
import android.util.Log;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

public final class HomeSplash {
    private static final WeakHashMap<View,Ticket> launched = new WeakHashMap<>();
    private static final LaunchLayers<IBinder,Ticket> pending = new LaunchLayers<>();
    private static final ThreadLocal<Ticket> click = new ThreadLocal<>();
    private static final ThreadLocal<Object> nativeIcon = new ThreadLocal<>();
    private static boolean installed, registered;

    private static final class Ticket {
        final Object info;
        final ComponentName target;
        final long stamp = SystemClock.uptimeMillis();
        volatile boolean accepted;
        Ticket(Object info, ComponentName target) { this.info = info; this.target = target; }
    }

    public static boolean nativeFrame(Object icon) { return installed && nativeIcon.get() == icon; }

    private static void listen(Context context) throws Exception {
        if (registered) return;
        int shellUid = context.getPackageManager().getPackageUid(SplashPolicy.SHELL,0);
        context.registerReceiver(new BroadcastReceiver() {
            @Override public void onReceive(Context unused, Intent intent) {
                if (getSentFromUid()!=shellUid || !SplashPolicy.SHELL.equals(getSentFromPackage())
                        || !SplashPolicy.ACCEPTED.equals(intent.getAction())) return;
                Bundle data = intent.getExtras(); if (data==null) return;
                Ticket ticket = pending.take(data.getBinder("cookie"), data.getString("target"), SystemClock.uptimeMillis());
                if (ticket!=null) ticket.accepted=true;
            }
        },new IntentFilter(SplashPolicy.ACCEPTED),null,new Handler(Looper.getMainLooper()),Context.RECEIVER_EXPORTED);
        registered=true;
    }

    public static void install(ClassLoader loader) {
        try {
            String base = "com.android.launcher3.";
            Class<?> launcher = loader.loadClass(base+"uioverrides.QuickstepLauncher"), item = loader.loadClass(base+"model.data.ItemInfo");
            Class<?> bubble = loader.loadClass(base+"BubbleTextView"), runner = loader.loadClass(base+"QuickstepTransitionManager$7");
            Field container = item.getField("container"), type = item.getField("itemType"), user = item.getField("user");
            Field hasSplash = runner.getField("val$hasSplashScreen"), floatingView = runner.getField("val$floatingView"), original = runner.getField("val$v");
            Method target = item.getMethod("getTargetComponent"), bounds = bubble.getMethod("getIconBounds",Rect.class);
            Method scale = loader.loadClass(base+"Utilities").getMethod("scaleRectAboutCenter",Rect.class,float.class);
            float visible = loader.loadClass(base+"icons.IconNormalizer").getField("ICON_VISIBLE_AREA_FACTOR").getFloat(null);
            float extra = (Float)Class.forName("android.graphics.drawable.AdaptiveIconDrawable").getMethod("getExtraInsetFraction").invoke(null);
            Method cookie = ActivityOptions.class.getMethod("getLaunchCookie");
            Method options = launcher.getDeclaredMethod("getActivityLaunchOptions",View.class,item);
            Field wrapped = options.getReturnType().getField("options");
            Method launch = launcher.getDeclaredMethod("startActivitySafely",View.class,Intent.class,item);
            Method update = runner.getDeclaredMethod("onUpdate",float.class,boolean.class);
            XposedBridge.hookMethod(launch,new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam call) throws Exception {
                    call.setObjectExtra("previousClick",click.get()); click.remove();
                    View source = (View)call.args[0]; Object info = call.args[2]; Intent intent = (Intent)call.args[1];
                    launched.remove(source);
                    if (!installed || !bubble.isInstance(source) || info==null || source.getTag()!=info || intent==null || intent.getComponent()==null
                            || !intent.getComponent().equals(target.invoke(info)) || !Intent.ACTION_MAIN.equals(intent.getAction()) || !intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                            || !android.os.Process.myUserHandle().equals(user.get(info)) || !SplashPolicy.launcherApp(container.getInt(info),type.getInt(info))) return;
                    Context context = source.getContext().getApplicationContext(); Rect box = new Rect(); bounds.invoke(source,box);
                    int blurId = context.getResources().getIdentifier("blur_size_medium_outline","dimen",context.getPackageName());
                    int blur = blurId==0 ? 0 : context.getResources().getDimensionPixelSize(blurId);
                    int width = box.width()+blur; if (width<=0 || box.height()<=0) return;
                    Rect normalized = new Rect(0,0,width,box.height()+blur); normalized.inset(blur/2,blur/2);
                    scale.invoke(null,normalized,visible);
                    normalized.inset((int)(-normalized.width()*extra),(int)(-normalized.height()*extra));
                    float inset = (normalized.left-blur/2)/(float)width;
                    if (!SplashPolicy.validInset(inset)) return;
                    listen(context);
                    Ticket ticket = new Ticket(info,intent.getComponent()); click.set(ticket);
                    call.args[1]=new Intent(intent).putExtra(SplashPolicy.STAMP,ticket.stamp).putExtra(SplashPolicy.INSET,inset);
                }
                @Override protected void afterHookedMethod(MethodHookParam call) {
                    Ticket previous = (Ticket)call.getObjectExtra("previousClick");
                    if (previous==null) click.remove(); else click.set(previous);
                }
            });
            XposedBridge.hookMethod(options,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam call) throws Exception {
                    Ticket ticket = click.get(); View source = (View)call.args[0];
                    if (ticket==null || source==null || ticket.info!=source.getTag() || call.getResult()==null) return;
                    IBinder key = (IBinder)cookie.invoke(wrapped.get(call.getResult())); if (key==null) return;
                    launched.put(source,ticket);
                    pending.put(key,ticket.stamp,ticket.target.flattenToString(),ticket,SystemClock.uptimeMillis());
                    new Handler(Looper.getMainLooper()).postDelayed(()->{
                        if (launched.get(source)==ticket) launched.remove(source);
                        pending.discard(key,ticket.stamp);
                    },SplashPolicy.LIFETIME);
                }
            });
            XposedBridge.hookMethod(update,new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam call) throws Exception {
                    call.setObjectExtra("previousIcon",nativeIcon.get()); nativeIcon.remove();
                    if (!installed || !hasSplash.getBoolean(call.thisObject)) return;
                    Ticket ticket = launched.get(original.get(call.thisObject));
                    if (ticket!=null && ticket.accepted && SplashPolicy.fresh(ticket.stamp,SystemClock.uptimeMillis())) nativeIcon.set(floatingView.get(call.thisObject));
                }
                @Override protected void afterHookedMethod(MethodHookParam call) {
                    Object previous=call.getObjectExtra("previousIcon"); if (previous==null) nativeIcon.remove(); else nativeIcon.set(previous);
                }
            });
            installed=true;
        } catch (Exception failure) { Log.w("PixelSuiteSplash","Launcher animation not supported",failure); }
    }
}
