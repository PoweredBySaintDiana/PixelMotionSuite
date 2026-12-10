package dev.pixelsuite.status;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import dev.pixelsuite.FeatureConfig;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/** Loads the bundled originals with the host display configuration. No persistent cache or polling. */
public final class StatusIconAssets {
    private static Context module;
    private static final Map<String,Integer> IDS=new HashMap<>();
    private static Constructor<?> battery,signal;
    private static Method level,charging,power,colors;

    static synchronized Resources resources(Context host) {
        if(module==null) {
            try { module=host.createPackageContext(FeatureConfig.PACKAGE,Context.CONTEXT_IGNORE_SECURITY); }
            catch(android.content.pm.PackageManager.NameNotFoundException e){throw new IllegalStateException(e);}
        }
        return module.getResources();
    }
    private static synchronized int id(Context host,String type,String name) {
        String key=type+'/'+name;
        Integer result=IDS.get(key);
        if(result==null){result=resources(host).getIdentifier(name,type,FeatureConfig.PACKAGE);IDS.put(key,result);}
        if(result==0)throw new Resources.NotFoundException(key);
        return result;
    }
    static Drawable drawable(Context host,String name) {
        if("qstatus_stat_sys_cast".equals(name)) {
            try {
                Drawable original=(Drawable)Class.forName("dev.pixelsuite.status.ported.CastDrawable",true,
                        StatusIconAssets.class.getClassLoader()).getConstructor().newInstance();
                android.content.res.XmlResourceParser parser=resources(host).getXml(id(host,"drawable",name));
                try {
                    while(parser.next()!=org.xmlpull.v1.XmlPullParser.START_TAG) { }
                    original.inflate(LegacyGraphics.context(host).getResources(),parser,android.util.Xml.asAttributeSet(parser),host.getTheme());
                }finally{parser.close();}
                return original;
            }catch(ReflectiveOperationException|java.io.IOException|org.xmlpull.v1.XmlPullParserException e){throw new IllegalStateException(e);}
        }
        return resources(host).getDrawable(id(host,"drawable",name),host.getTheme()).mutate();
    }
    static int legacyId(Context host,int original) {
        String type,name;
        switch(original) {
            case 0x7efc0001:type="color";name="qstatus_batterymeter_plus_color";break;
            case 0x7efc0002:type="color";name="qstatus_dark_mode_icon_color_single_tone";break;
            case 0x7efc0003:type="color";name="qstatus_light_mode_icon_color_single_tone";break;
            case 0x7efc0004:type="array";name="qstatus_batterymeter_color_levels";break;
            case 0x7efc0005:type="array";name="qstatus_batterymeter_color_values";break;
            case 0x7efc0006:type="dimen";name="qstatus_signal_icon_size";break;
            case 0x7efc0007:type="drawable";name="qstatus_ic_cast";break;
            case 0x7efc0008:type="drawable";name="qstatus_ic_cast_connected_fill";break;
            case 0x7efc0009:type="dimen";name="qstatus_status_bar_horizontal_padding";break;
            case 0x1080511:type="drawable";name="qframework_ic_signal_cellular";break;
            case 0x1040199:type="string";name="qframework_config_signalXPath";break;
            case 0x10500b4:type="dimen";name="qframework_config_signalCutoutHeightFraction";break;
            case 0x10500b5:type="dimen";name="qframework_config_signalCutoutWidthFraction";break;
            case 0x104013e:type="string";name="qframework_config_batterymeterPerimeterPath";break;
            case 0x104013c:type="string";name="qframework_config_batterymeterErrorPerimeterPath";break;
            case 0x104013d:type="string";name="qframework_config_batterymeterFillMask";break;
            case 0x104013b:type="string";name="qframework_config_batterymeterBoltPath";break;
            case 0x104013f:type="string";name="qframework_config_batterymeterPowersavePath";break;
            case 0x111002e:type="bool";name="qframework_config_batterymeterDualTone";break;
            case 0x10e002b:type="integer";name="qframework_config_criticalBatteryWarningLevel";break;
            default:return original;
        }
        return id(host,type,name);
    }
    public static synchronized Drawable battery(Context host,int color) throws ReflectiveOperationException {
        if(battery==null) {
            Class<?> type=Class.forName("dev.pixelsuite.status.ported.ThemedBatteryDrawable",true,StatusIconAssets.class.getClassLoader());
            battery=type.getConstructor(Context.class,int.class);
            level=type.getMethod("setBatteryLevel",int.class);charging=type.getMethod("setCharging",boolean.class);
            power=type.getMethod("setPowerSaveEnabled",boolean.class);colors=type.getMethod("setColors",int.class,int.class,int.class);
        }
        return (Drawable)battery.newInstance(LegacyGraphics.context(host),color);
    }
    public static void setBattery(Drawable icon,int percent,boolean isCharging,boolean powerSave,int foreground,int background) throws ReflectiveOperationException {
        charging.invoke(icon,isCharging);power.invoke(icon,powerSave);
        colors.invoke(icon,foreground,background,foreground);level.invoke(icon,Math.max(0,Math.min(100,percent)));
    }
    public static synchronized Drawable signal(Context host) throws ReflectiveOperationException {
        if(signal==null)signal=Class.forName("dev.pixelsuite.status.ported.SignalDrawable",true,StatusIconAssets.class.getClassLoader()).getConstructor(Context.class);
        return (Drawable)signal.newInstance(LegacyGraphics.context(host));
    }
}
