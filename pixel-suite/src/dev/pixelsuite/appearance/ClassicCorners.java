package dev.pixelsuite.appearance;

import android.content.res.Resources;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Software surface radii only. Physical screen geometry and icon masks stay native. */
final class ClassicCorners {
    static final String[] FRAMEWORK={"config_dialogCornerRadius","config_bottomDialogCornerRadius",
            "dialog_corner_radius","chooser_corner_radius"};
    private static final String[] SYSTEMUI={"notification_corner_radius","notification_scrim_corner_radius",
            "qs_corner_radius","control_corner_radius","control_popup_corner_radius",
            "settingslib_dialogCornerRadius","media_output_dialog_corner_radius","biometric_dialog_corner_size",
            "pip_corner_radius","m3_alert_dialog_corner_size","sud_glif_alert_dialog_corner_radius",
            "sud_glif_device_default_dialog_corner_radius"};
    private static final WeakHashMap<Resources,Map<Integer,Integer>> IDS=new WeakHashMap<>();
    private static boolean installed;

    static synchronized void install(boolean launcher,int dp) throws ReflectiveOperationException {
        if(installed)return;
        for(String method:new String[]{"getDimension","getDimensionPixelSize","getDimensionPixelOffset"}) {
            XposedBridge.hookMethod(Resources.class.getMethod(method,int.class),new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    int id=(Integer)p.args[0];
                    if((id>>>24)!=0x7f && (id>>>24)!=1)return;
                    Resources resources=(Resources)p.thisObject;
                    Integer value=ids(resources,launcher,dp).get(id);
                    if(value==null)return;
                    float pixels=value*resources.getDisplayMetrics().density;
                    if(method.equals("getDimension"))p.setResult(Float.valueOf(pixels));
                    else p.setResult(Integer.valueOf(method.equals("getDimensionPixelOffset")?(int)pixels:Math.round(pixels)));
                }
            });
        }
        installed=true;
    }

    private static synchronized Map<Integer,Integer> ids(Resources resources,boolean launcher,int dp) {
        Map<Integer,Integer> ids=IDS.get(resources);
        if(ids!=null)return ids;
        ids=new HashMap<>();
        for(String name:FRAMEWORK)add(ids,resources,"android",name,dp);
        if(launcher)add(ids,resources,"com.google.android.apps.nexuslauncher","task_corner_radius_override",dp);
        else {
            for(String name:SYSTEMUI)add(ids,resources,"com.android.systemui",name,dp);
            add(ids,resources,"com.android.systemui","notification_corner_radius_small",Math.min(4,dp));
            add(ids,resources,"com.android.systemui","control_popup_item_corner_radius",Math.min(4,dp));
        }
        IDS.put(resources,ids);return ids;
    }
    private static void add(Map<Integer,Integer> ids,Resources r,String owner,String name,int dp) {
        int id=r.getIdentifier(name,"dimen",owner);if(id!=0)ids.put(id,dp);
    }
    private ClassicCorners() { }
}
