package dev.pixelsuite.status;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.widget.ImageView;
import android.view.View;
import android.view.ViewParent;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.*;
import java.util.WeakHashMap;

/** Replaces status artwork only; the host still owns state, accessibility, tint and layout. */
public final class ClassicStatusIcons {
    private static boolean installed,warned;
    // Android 17 SignalDrawable compares instances by content. WeakHashMap would
    // merge equal home/shade/keyguard icons and let their different tints collide.
    private static final WeakIdentityRegistry<Drawable,Drawable> SIGNALS=new WeakIdentityRegistry<>();
    private static Class<?> mobileSignal;
    private static final WeakHashMap<ImageView,Boolean> NETWORK_IMAGES=new WeakHashMap<>();

    public static void install(ClassLoader loader) {
        if(installed)return;
        installed=true;
        try { StatusIconSizing.install(loader); } catch(Throwable error){warn(error);}
        try { traditional(loader); } catch(Throwable error){warn(error);}
        try { networks(loader); } catch(Throwable error){warn(error);}
        ClassicBattery.install(loader);
    }
    private static void traditional(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> type=Class.forName("com.android.systemui.statusbar.StatusBarIconView",false,loader);
        Class<?> icon=Class.forName("com.android.internal.statusbar.StatusBarIcon",false,loader);
        Field notification=field(type,"mNotification"), resource=field(icon,"icon");
        XposedBridge.hookMethod(type.getDeclaredMethod("getIcon",icon),new XC_MethodHook(){
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if(p.hasThrowable() || !(p.getResult() instanceof Drawable))return;
                try {
                    if(notification.get(p.thisObject)!=null)return;
                    Icon source=(Icon)resource.get(p.args[0]);
                    if(source==null || source.getType()!=Icon.TYPE_RESOURCE)return;
                    String owner=source.getResPackage();
                    if(!"com.android.systemui".equals(owner)&&!"android".equals(owner))return;
                    ImageView view=(ImageView)p.thisObject;
                    String name=view.getResources().getResourceEntryName(source.getResId());
                    String replacement=StatusIconMapping.traditional(name);
                    if(replacement!=null)p.setResult(StatusIconAssets.drawable(view.getContext(),replacement));
                }catch(ReflectiveOperationException|RuntimeException|LinkageError error){warn(error);}
            }
        });
    }
    private static void networks(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> model=Class.forName("com.android.systemui.common.shared.model.Icon",false,loader);
        Class<?> resource=Class.forName(model.getName()+"$Resource",false,loader);
        Field resourceId=field(resource,"resId");
        Class<?> binder=Class.forName("com.android.systemui.common.ui.binder.IconViewBinder",false,loader);
        XposedBridge.hookMethod(binder.getDeclaredMethod("bind",model,ImageView.class),new XC_MethodHook(){
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if(p.hasThrowable()||!resource.isInstance(p.args[0]))return;
                ImageView image=(ImageView)p.args[1];
                if(!networkView(image))return;
                try {
                    String name=image.getResources().getResourceEntryName(resourceId.getInt(p.args[0]));
                    String replacement=StatusIconMapping.network(name);
                    if(replacement!=null) {
                        Drawable previous=image.getDrawable();
                        Drawable imported=StatusIconAssets.drawable(image.getContext(),replacement);
                        // QS headers may tint the drawable directly rather than ImageView.
                        ColorFilter filter=previous==null?null:previous.getColorFilter();
                        if(filter!=null)imported.setColorFilter(filter);
                        ColorStateList tint=image.getImageTintList();
                        if(tint!=null)imported.setTintList(tint);
                        image.setImageDrawable(imported);
                        NETWORK_IMAGES.put(image,Boolean.TRUE);
                    }
                }catch(ReflectiveOperationException|RuntimeException|LinkageError error){warn(error);}
            }
        });
        // The pipeline can apply its tint after IconViewBinder returns. Keep the
        // extracted drawable synchronized with that final ImageView tint too.
        XposedBridge.hookMethod(ImageView.class.getMethod("setImageTintList", ColorStateList.class), new XC_MethodHook(){
            @Override protected void afterHookedMethod(MethodHookParam p) {
                try {
                    ImageView image=(ImageView)p.thisObject;
                    if(NETWORK_IMAGES.containsKey(image) && image.getDrawable()!=null)
                        applyTint(image.getDrawable(),(ColorStateList)p.args[0]);
                } catch (RuntimeException error) { warn(error); }
            }
        });
        String wifi="com.android.systemui.statusbar.pipeline.wifi.ui.binder.WifiViewBinder$bind$1$1$1$1";
        String mobile="com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconBinder$bind$1$2$1$2$2";
        deoptimize(loader,wifi,"emit");
        deoptimize(loader,mobile,"emit");
        tintCollector(loader,"com.android.systemui.statusbar.pipeline.wifi.ui.binder.WifiViewBinder$bind$1$1$3$1",false);
        tintCollector(loader,"com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconBinder$bind$1$2$1$10$1",true);
        mobileSignal=Class.forName("com.android.settingslib.graph.SignalDrawable",false,loader);
        Class<?> collector=Class.forName(mobile,false,loader);
        Field imageField=field(collector,"$iconView"), sourceField=field(collector,"$mobileDrawable");
        Field classId=field(collector,"$r8$classId");
        for(Method method:collector.getDeclaredMethods())if(method.getName().equals("emit")) {
            XposedBridge.hookMethod(method,new XC_MethodHook(){
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if(p.hasThrowable())return;
                    try {
                        Object source=sourceField.get(p.thisObject);
                        Object view=imageField.get(p.thisObject);
                        if(mobileSignal.isInstance(source)&&view instanceof ImageView&&networkView((ImageView)view))
                            bindSignal((ImageView)view,(Drawable)source);
                        else if(classId.getInt(p.thisObject)==1 && source instanceof View
                                && view instanceof ImageView && networkView((ImageView)view)) {
                            // This shared collector's ID 1 binds 5G/LTE/etc. Collapse
                            // the whole container on every emission, including null,
                            // so native connectivity updates cannot reveal it again.
                            ((View)source).setVisibility(View.GONE);
                            ((View)view).setVisibility(View.GONE);
                        }
                    }catch(ReflectiveOperationException|RuntimeException|LinkageError error){warn(error);}
                }
            });
        }
        XposedBridge.hookMethod(mobileSignal.getDeclaredMethod("onLevelChange",int.class),new XC_MethodHook(){
            @Override protected void afterHookedMethod(MethodHookParam p) {
                Drawable old=signal((Drawable)p.thisObject);
                if(!p.hasThrowable()&&old!=null)old.setLevel((Integer)p.args[0]);
            }
        });
        // The detached native source keeps its constructor's white paint. Its
        // onLevelChange re-emits that stale tint; only forward signal levels.
        // Visible color belongs to the target ImageView and its tint collector.
        XposedBridge.hookMethod(mobileSignal.getDeclaredMethod("updateAnimation"),new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                // Q's visible drawable owns the carrier-change dots; don't animate an
                // unused copy retained by the Android 17 state binding.
                if(signal((Drawable)p.thisObject)!=null)p.setResult(null);
            }
        });
    }
    private static void bindSignal(ImageView image,Drawable source) throws ReflectiveOperationException {
        Drawable original=signal(source);
        if(original==null) {
            original=StatusIconAssets.signal(image.getContext());
            source.setVisible(false,false);
            SIGNALS.put(source,original);
        }
        original.setLevel(source.getLevel());
        original.setLayoutDirection(image.getLayoutDirection());
        ColorStateList tint=image.getImageTintList();
        if(tint==null) {
            Paint paint=(Paint)field(source.getClass(),"mForegroundPaint").get(source);
            tint=ColorStateList.valueOf(paint.getColor());
        }
        applyTint(original,tint);
        if(image.getDrawable()!=original)image.setImageDrawable(original);
        NETWORK_IMAGES.put(image,Boolean.TRUE);
    }
    private static Drawable signal(Drawable source) {
        return SIGNALS.get(source);
    }
    private static boolean networkView(View image) {
        for(ViewParent parent=image.getParent();parent instanceof View;parent=parent.getParent()) {
            String name=parent.getClass().getName();
            if(name.equals("com.android.systemui.statusbar.pipeline.wifi.ui.view.ModernStatusBarWifiView")
                    ||name.equals("com.android.systemui.statusbar.pipeline.mobile.ui.view.ModernStatusBarMobileView"))return true;
            if(name.startsWith("com.android.systemui.qs.tileimpl."))return false;
        }
        return false;
    }
    private static void applyTint(Drawable drawable,ColorStateList tint) {
        StatusIconTint.apply(drawable,tint);
    }
    private static void tintCollector(ClassLoader loader,String name,boolean mobile)throws ReflectiveOperationException {
        Class<?> type=Class.forName(name,false,loader);
        Field view=field(type,"$iconView");
        Field tint=mobile?field(Class.forName("com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconColors",false,loader),"tint"):null;
        for(Method method:type.getDeclaredMethods())if(method.getName().equals("emit")) {
            XposedBridge.hookMethod(method,new XC_MethodHook(){
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if(p.hasThrowable())return;
                    try {
                        ImageView image=(ImageView)view.get(p.thisObject);
                        if(image==null||!NETWORK_IMAGES.containsKey(image)||image.getDrawable()==null)return;
                        int color=mobile?tint.getInt(p.args[0]):((Number)p.args[0]).intValue();
                        applyTint(image.getDrawable(),ColorStateList.valueOf(color));
                    }catch(ReflectiveOperationException|RuntimeException error){warn(error);}
                }
            });
        }
    }
    private static Field field(Class<?> type,String name)throws NoSuchFieldException {
        Field f=type.getDeclaredField(name);f.setAccessible(true);return f;
    }
    private static void deoptimize(ClassLoader loader,String name,String target)throws ReflectiveOperationException {
        Method deopt=XposedBridge.class.getMethod("deoptimizeMethod",Member.class);
        for(Method method:Class.forName(name,false,loader).getDeclaredMethods())if(method.getName().equals(target))deopt.invoke(null,method);
    }
    private static void warn(Throwable error) {
        if(warned)return;warned=true;
        android.util.Log.w("PixelClassicStatus","Status icon adapter unavailable; keeping native artwork",error);
    }
}
