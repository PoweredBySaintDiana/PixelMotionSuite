package dev.pixelsuite.location;

import java.lang.reflect.*;
import java.util.List;

/** Structurally verified network-result ABI for the explicitly supported GMS builds. */
final class GmsBinding {
    final Constructor<?> aggregate,emptyWifi;
    final Field position,status,reportTime,wantsModels,latitude,longitude,accuracy;
    final Field wifiKind,wifiScan,wifiDetails,cellRadio,radioMcc,radioTime;
    final Object ok,noLocation;
    GmsBinding(Class<?> target)throws ReflectiveOperationException {
        Class<?> result=target.getDeclaredField("c").getType(),wifi=target.getDeclaredField("a").getType();
        Class<?> cell=target.getDeclaredField("b").getType(),point=result.getDeclaredField("d").getType();
        Class<?> states=result.getDeclaredField("e").getType(),scan=wifi.getDeclaredField("b").getType();
        Class<?> radio=cell.getDeclaredField("b").getType();
        aggregate=target.getDeclaredConstructor(result,wifi,cell);
        if(target.getDeclaredFields().length!=3||wifi.getSuperclass()!=result||cell.getSuperclass()!=result)
            throw new NoSuchFieldException("Unexpected aggregate ABI");
        field(target,"a",wifi);field(target,"b",cell);field(target,"c",result);
        position=field(result,"d",point);status=field(result,"e",states);
        reportTime=field(result,"f",long.class);wantsModels=field(result,"g",boolean.class);
        latitude=field(point,"a",int.class);longitude=field(point,"b",int.class);accuracy=field(point,"c",int.class);
        wifiKind=field(wifi,"a",int.class);wifiScan=field(wifi,"b",scan);wifiDetails=field(wifi,"c",List.class);
        cellRadio=field(cell,"b",radio);radioMcc=field(radio,"d",int.class);radioTime=field(radio,"f",long.class);
        ok=states.getField("a").get(null);noLocation=states.getField("b").get(null);
        if(!"OK".equals(((Enum<?>)ok).name())||!"NO_LOCATION".equals(((Enum<?>)noLocation).name()))
            throw new NoSuchFieldException("Unexpected status enum");
        emptyWifi=wifi.getDeclaredConstructor(int.class,point,states,long.class,scan,boolean.class,List.class);
        aggregate.setAccessible(true);emptyWifi.setAccessible(true);
        Object sample=aggregate.newInstance(null,null,null);
        if(!sample.toString().startsWith("NetworkLocation [bestResult="))throw new NoSuchFieldException("Unexpected result identity");
    }
    static Field field(Class<?> owner,String name,Class<?> type)throws ReflectiveOperationException {
        Field field=owner.getDeclaredField(name);
        if(field.getType()!=type)throw new NoSuchFieldException(owner.getName()+"."+name);
        field.setAccessible(true);return field;
    }
    GuardPolicy.Point point(Object result,long now)throws IllegalAccessException {
        if(result==null||status.get(result)!=ok)return null;
        Object value=position.get(result);if(value==null)return null;
        return new GuardPolicy.Point(latitude.getInt(value)/1e7,longitude.getInt(value)/1e7,
            accuracy.getInt(value)/1000.0,now-reportTime.getLong(result));
    }
    int mcc(Object cell,long now)throws IllegalAccessException {
        if(cell==null)return 0;Object radio=cellRadio.get(cell);if(radio==null)return 0;
        long age=now-radioTime.getLong(radio);return age>=0&&age<=120000?radioMcc.getInt(radio):0;
    }
    Object withoutPosition(Object wifi)throws ReflectiveOperationException {
        return emptyWifi.newInstance(wifiKind.getInt(wifi),null,noLocation,reportTime.getLong(wifi),
            wifiScan.get(wifi),wantsModels.getBoolean(wifi),java.util.Collections.emptyList());
    }
}
