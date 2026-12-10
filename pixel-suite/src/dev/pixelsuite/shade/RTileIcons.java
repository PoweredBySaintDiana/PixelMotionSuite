package dev.pixelsuite.shade;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.*;
import java.util.*;

/** Original R artwork at the native A17 tile icon boundary; no tile state mutation. */
public final class RTileIcons {
    private static final ThreadLocal<Frame> CURRENT=new ThreadLocal<>();
    private static boolean installed,warned;
    private static Context assets;
    private static Configuration configuration;
    private static final Map<String,Integer> IDS=new HashMap<>();
    static final class Frame {final Context context;Object source;Frame(Context context){this.context=context;}}
    public static synchronized void install(ClassLoader loader){
        if(installed)return;
        try {
            String root="com.android.systemui.";
            Class<?> provider=Class.forName(root+"qs.panels.ui.viewmodel.IconProvider",false,loader);
            Class<?> renderer=Class.forName(root+"qs.panels.ui.compose.infinitegrid.TileKt",false,loader);
            Method render=renderer.getDeclaredMethod("getTileIcon",Context.class,provider);
            Class<?> model=Class.forName(root+"common.shared.model.Icon",false,loader),desc=Class.forName(root+"common.shared.model.ContentDescription",false,loader);
            Method description=model.getDeclaredMethod("getContentDescription");
            Constructor<?> loaded=Class.forName(model.getName()+"$Loaded",false,loader).getConstructor(Drawable.class,desc,Integer.class,String.class);
            Class<?> resource=Class.forName(root+"qs.tileimpl.QSTileImpl$ResourceIcon",false,loader),withId=Class.forName(root+"qs.tileimpl.QSTileImpl$DrawableIconWithRes",false,loader);
            Field resourceId=field(resource,"mResId"),drawableId=field(withId,"mId");
            ArrayList<Method> readers=new ArrayList<>();
            for(String suffix:new String[]{"$ConstantIcon","$IconSupplier"})readers.add(Class.forName(provider.getName()+suffix,false,loader).getDeclaredMethod("getIcon"));
            Method deopt=XposedBridge.class.getMethod("deoptimizeMethod",Member.class);
            for(Method reader:readers){
                XposedBridge.hookMethod(reader,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){Frame frame=CURRENT.get();if(frame!=null&&!p.hasThrowable())frame.source=p.getResult();}});
                deopt.invoke(null,reader);
            }
            XposedBridge.hookMethod(render,new XC_MethodHook(){
                @Override protected void beforeHookedMethod(MethodHookParam p){p.setObjectExtra("rtile.previous",CURRENT.get());CURRENT.set(new Frame((Context)p.args[0]));}
                @Override protected void afterHookedMethod(MethodHookParam p){
                    Frame frame=CURRENT.get();Frame previous=(Frame)p.getObjectExtra("rtile.previous");
                    try {
                        if(p.hasThrowable()||p.getResult()==null||frame==null||frame.source==null)return;
                        int id=resource.isInstance(frame.source)?resourceId.getInt(frame.source):withId.isInstance(frame.source)?drawableId.getInt(frame.source):0;
                        if(id==0||!"com.android.systemui".equals(frame.context.getResources().getResourcePackageName(id)))return;
                        String name=name(frame.context.getResources().getResourceEntryName(id));if(name==null)return;
                        Drawable drawable=load(frame.context,name);if(drawable!=null)p.setResult(loaded.newInstance(drawable,description.invoke(p.getResult()),null,null));
                    }catch(ReflectiveOperationException|RuntimeException error){warn(error);}
                    finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
                }
            });
            deopt.invoke(null,render);
            for(String suffix:new String[]{"$$ExternalSyntheticLambda8","$$ExternalSyntheticLambda17"})
                for(Method caller:Class.forName(renderer.getName()+suffix,false,loader).getDeclaredMethods())if(caller.getName().equals("invoke"))deopt.invoke(null,caller);
            installed=true;
        }catch(ReflectiveOperationException error){warn(error);}
    }
    private static Field field(Class<?> owner,String name)throws NoSuchFieldException {Field field=owner.getDeclaredField(name);field.setAccessible(true);return field;}
    static String name(String nativeName){
        if(nativeName==null)return null;
        switch(nativeName){
            case "qs_airplane_icon_off":case "qs_airplane_icon_on":return "ic_qs_airplane";
            case "qs_auto_rotate_icon_off":case "qs_auto_rotate_icon_on":return "ic_qs_auto_rotate";
            case "qs_battery_saver_icon_off":case "qs_battery_saver_icon_on":return "ic_qs_battery_saver";
            case "qs_bluetooth_icon_off":case "qs_bluetooth_icon_disconnected":return "ic_qs_bluetooth";
            case "qs_bluetooth_icon_on":return "ic_bluetooth_connected";
            case "qs_bluetooth_icon_search":return "ic_qs_bluetooth_connecting";
            case "qs_dnd_icon_off":case "qs_dnd_icon_on":case "ic_qs_dnd_on":return "ic_qs_dnd_on";
            case "qs_flashlight_icon_off":case "qs_flashlight_icon_on":return "ic_qs_flashlight";
            case "qs_hotspot_icon_off":case "qs_hotspot_icon_on":case "qs_hotspot_icon_search":case "ic_hotspot":return "ic_hotspot";
            case "qs_location_icon_off":case "qs_location_icon_on":case "ic_location":return "ic_location";
            case "qs_invert_colors_icon_off":case "qs_invert_colors_icon_on":return "ic_invert_colors";
            case "qs_light_dark_theme_icon_off":case "qs_light_dark_theme_icon_on":return "ic_qs_ui_mode_night";
            case "qs_nightlight_icon_off":case "qs_nightlight_icon_on":return "ic_qs_night_display_on";
            case "qs_data_saver_icon_off":return "ic_data_saver_off";
            case "qs_data_saver_icon_on":case "ic_data_saver":return "ic_data_saver";
            case "qs_screen_record_icon_off":case "qs_screen_record_icon_on":return "ic_screenrecord";
            case "ic_cast":case "ic_cast_connected":case "ic_swap_vert":return nativeName;
            case "ic_qs_nfc":return "ic_qs_nfc_enabled";
            case "ic_wifi_0":return "ic_wifi_signal_1";
            case "ic_wifi_1":return "ic_wifi_signal_2";
            case "ic_wifi_2":return "ic_wifi_signal_3";
            case "ic_wifi_3":return "ic_wifi_signal_4";
            case "ic_wifi_0_error":return "ic_qs_wifi_1";
            case "ic_wifi_1_error":return "ic_qs_wifi_2";
            case "ic_wifi_2_error":return "ic_qs_wifi_3";
            case "ic_wifi_3_error":return "ic_qs_wifi_4";
            case "ic_wifi_off":case "ic_signal_wifi_off":case "ic_qs_wifi_disconnected":return "ic_qs_wifi_disconnected";
            default:return null;
        }
    }
    static synchronized Drawable load(Context host,String name){
        try{
            Configuration now=host.getResources().getConfiguration();
            if(assets==null||!now.equals(configuration)){assets=host.createPackageContext("dev.pixelmotion.a10.recents",Context.CONTEXT_IGNORE_SECURITY).createConfigurationContext(now);configuration=new Configuration(now);}
            Integer id=IDS.get(name);if(id==null){id=assets.getResources().getIdentifier("rtile_"+name,"drawable","dev.pixelmotion.a10.recents");IDS.put(name,id);}
            if(id==0)return null;Drawable drawable=assets.getDrawable(id).mutate();drawable.setTintList(null);return drawable;
        }catch(android.content.pm.PackageManager.NameNotFoundException|android.content.res.Resources.NotFoundException error){warn(error);return null;}
    }
    static void warn(Throwable error){if(!warned){warned=true;Log.w("PixelSuite","R tile icon adapter unavailable; using native artwork",error);}}
    private RTileIcons(){}
}
