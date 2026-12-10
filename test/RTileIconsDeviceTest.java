package dev.pixelsuite.shade;

import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Supplier;
import de.robv.android.xposed.XposedBridge;

/** Original vectors through the real native TileKt/ResourceIcon/Loaded contracts. */
final class RTileIconsDeviceTest {
    static int calls;
    static void check(boolean value,String why){TilePanelDeviceTest.check(value,why);}
    static Field field(Class<?> type,String name)throws Exception{return TilePanelDeviceTest.field(type,name);}
    static Object allocate(Class<?> type)throws Exception{return TilePanelDeviceTest.allocate(type);}
    static void run(Context nativeHost,Context module,String folder)throws Throwable {
        ClassLoader loader=nativeHost.getClassLoader();Map<Member,List<de.robv.android.xposed.XC_MethodHook>> prior=new LinkedHashMap<>(XposedBridge.hooks);XposedBridge.hooks.clear();
        RTileIcons.install(loader);check(XposedBridge.hooks.size()==6,"icons-only feature installs tile, editor and internet icon hooks");
        for(Member m:XposedBridge.hooks.keySet())check(m.getDeclaringClass().getName().contains("IconProvider$")||m.getName().equals("getTileIcon")
                || m.getName().equals("getWifiDrawable") || m.getName().equals("getSignalStrengthDrawableWithLevel")
                || m.getDeclaringClass().getName().contains("EditTileKt"),"icons-only scope never registers a layout, state, backdrop or notification hook");
        Context host=new ContextWrapper(nativeHost){@Override public Context createPackageContext(String name,int flags)throws android.content.pm.PackageManager.NameNotFoundException{return name.equals("dev.pixelmotion.a10.recents")?module:super.createPackageContext(name,flags);}};
        Class<?> editModel = loader.loadClass("com.android.systemui.qs.panels.ui.viewmodel.EditTileViewModel");
        Class<?> editBinder = loader.loadClass("com.android.systemui.qs.panels.ui.compose.infinitegrid.EditTileKt$$ExternalSyntheticLambda43");
        Class<?> resourceModel = loader.loadClass("com.android.systemui.common.shared.model.Icon$Resource");
        Class<?> description = loader.loadClass("com.android.systemui.common.shared.model.ContentDescription");
        int editId = host.getResources().getIdentifier("ic_wifi_3", "drawable", "com.android.systemui");
        Object editIcon = resourceModel.getConstructor(int.class, description).newInstance(editId, null);
        Object model = allocate(editModel);
        field(editModel, "icon").set(model, editIcon);
        Object binder = editBinder.getConstructor(int.class).newInstance(0);
        field(editBinder, "f$0").set(binder, model);
        Method edit = editBinder.getDeclaredMethod("invoke", Object.class);
        XposedBridge.Param editArgs = XposedBridge.before(edit, binder, host);
        editArgs.setResult(edit.invoke(binder, host));
        XposedBridge.after(edit, editArgs);
        check(editArgs.getResult().getClass().getName().endsWith("$Loaded"), "editor renders Android 11 artwork");
        check(field(editModel, "icon").get(model) == editIcon, "editor keeps its original tile model");
        Class<?> details = loader.loadClass("com.android.systemui.qs.tiles.dialog.InternetDetailsContentController");
        Class<?> wifi = loader.loadClass("com.android.wifitrackerlib.WifiEntry");
        Object controller = allocate(details);
        field(details, "mContext").set(controller, host);
        Object wifiEntry = allocate(loader.loadClass("com.android.wifitrackerlib.StandardWifiEntry"));
        field(wifi, "mWifiInfoLevel").setInt(wifiEntry, 4);
        Method wifiIcon = details.getDeclaredMethod("getWifiDrawable", wifi);
        XposedBridge.Param popup = XposedBridge.before(wifiIcon, controller, wifiEntry);
        popup.setResult(new ColorDrawable(Color.RED));
        XposedBridge.after(wifiIcon, popup);
        check(popup.getResult() instanceof VectorDrawable, "Wi-Fi popup uses the legacy signal artwork");
        Class<?> provider=loader.loadClass("com.android.systemui.qs.panels.ui.viewmodel.IconProvider"),constant=loader.loadClass(provider.getName()+"$ConstantIcon"),supplier=loader.loadClass(provider.getName()+"$IconSupplier");
        Method render=loader.loadClass("com.android.systemui.qs.panels.ui.compose.infinitegrid.TileKt").getDeclaredMethod("getTileIcon",Context.class,provider);
        Class<?> resource=loader.loadClass("com.android.systemui.qs.tileimpl.QSTileImpl$ResourceIcon"),withId=loader.loadClass("com.android.systemui.qs.tileimpl.QSTileImpl$DrawableIconWithRes"),drawableType=loader.loadClass("com.android.systemui.qs.tileimpl.QSTileImpl$DrawableIcon");
        String[] names={"qs_airplane_icon_on","qs_airplane_icon_off","qs_bluetooth_icon_on","qs_bluetooth_icon_off","qs_bluetooth_icon_search","qs_flashlight_icon_on","qs_auto_rotate_icon_on","qs_battery_saver_icon_off","qs_hotspot_icon_on","qs_location_icon_off","qs_light_dark_theme_icon_on","qs_nightlight_icon_off","qs_dnd_icon_on","qs_data_saver_icon_off","qs_screen_record_icon_on","ic_wifi_0","ic_wifi_1","ic_wifi_2","ic_wifi_3","ic_wifi_0_error","ic_wifi_3_error","ic_wifi_off","ic_cast","ic_cast_connected","qs_camera_access_icon_on"};
        for(boolean supplied:new boolean[]{false,true})for(boolean loadedId:new boolean[]{false,true})for(String name:names){
            int id=host.getResources().getIdentifier(name,"drawable","com.android.systemui");check(id!=0,"real A17 resource resolves: "+name);
            Object source=loadedId?withId.getConstructor(int.class,Drawable.class).newInstance(id,new ColorDrawable(0xff123456)):resource.getMethod("get",int.class).invoke(null,id);
            Object reader=allocate(supplied?supplier:constant);if(supplied)field(supplier,"supplier").set(reader,(Supplier<Object>)()->{calls++;return source;});else field(constant,"icon").set(reader,source);
            int old=calls;Object output=render(render,provider,reader,host);String asset=RTileIcons.name(name);
            check(calls-old==(supplied?1:0),"native supplier is evaluated exactly once");
            if(asset!=null){check(output.getClass().getName().endsWith("$Loaded"),"known native tile returns original R vector: "+name+" pkg="+host.getResources().getResourcePackageName(id)+" native="+host.getResources().getResourceEntryName(id)+" load="+RTileIcons.load(host,asset)+" type="+output.getClass().getName());Drawable d=(Drawable)output.getClass().getField("drawable").get(output);check(d instanceof android.graphics.drawable.VectorDrawable,"replacement is an original vector");check(output.getClass().getField("resId").get(output)==null,"native resource ID cannot reload the old graphic");}
            else check(output.getClass().getName().endsWith(loadedId?"$Loaded":"$Resource"),"unmapped native tile retains original presentation");
            check((loadedId?field(withId,"mId"):field(resource,"mResId")).getInt(source)==id,"source icon is never mutated");
            check(current()==null,"drawing scope is cleared after icon binding");
        }
        Object custom=allocate(constant);Drawable customArt=new ColorDrawable(0xff123456);field(constant,"icon").set(custom,drawableType.getConstructor(Drawable.class).newInstance(customArt));Object result=render(render,provider,custom,host);check(result.getClass().getField("drawable").get(result)==customArt,"third-party drawable and network text icon survive by identity");
        int own=module.getResources().getIdentifier("rtile_ic_qs_airplane","drawable","dev.pixelmotion.a10.recents");Object foreign=allocate(constant);field(constant,"icon").set(foreign,resource.getMethod("get",int.class).invoke(null,own));Context moduleContext=new ContextWrapper(module){@Override public Context createPackageContext(String name,int flags){return module;}};result=render(render,provider,foreign,moduleContext);check(result.getClass().getName().endsWith("$Resource"),"same-number foreign resource is ignored");
        vectorSheet(host,folder);
        XposedBridge.hooks.clear();XposedBridge.hooks.putAll(prior);
    }
    static Object current()throws Exception{Field f=field(RTileIcons.class,"CURRENT");return ((ThreadLocal<?>)f.get(null)).get();}
    static Object render(Method method,Class<?> provider,Object reader,Context host)throws Throwable {
        Method get=reader.getClass().getDeclaredMethod("getIcon");
        // Dispatch real provider calls through the recorder, exactly as an
        // installed hook would do. The native TileKt bytecode is unmodified.
        Object proxy=Proxy.newProxyInstance(provider.getClassLoader(),new Class<?>[]{provider},(p,m,args)->{
            if(m.getName().equals("getIcon")){XposedBridge.Param call=XposedBridge.before(get,reader);call.setResult(get.invoke(reader));XposedBridge.after(get,call);return call.getResult();}
            return m.invoke(reader,args);
        });
        XposedBridge.Param outer=XposedBridge.before(method,null,host,proxy);Object nativeResult=method.invoke(null,outer.args);outer.setResult(nativeResult);XposedBridge.after(method,outer);return outer.getResult();
    }
    static void vectorSheet(Context host,String folder)throws Exception {
        String[] names={"ic_qs_airplane","ic_qs_auto_rotate","ic_qs_battery_saver","ic_qs_bluetooth","ic_bluetooth_connected","ic_qs_bluetooth_connecting","ic_qs_flashlight","ic_qs_night_display_on","ic_qs_ui_mode_night","ic_qs_dnd_on","ic_hotspot","ic_location","ic_invert_colors","ic_cast","ic_cast_connected","ic_data_saver","ic_data_saver_off","ic_qs_nfc_enabled","ic_qs_nfc_disabled","ic_qs_no_sim","ic_swap_vert","ic_screenrecord","ic_wifi_signal_0","ic_wifi_signal_1","ic_wifi_signal_2","ic_wifi_signal_3","ic_wifi_signal_4","ic_qs_wifi_disconnected","ic_qs_wifi_0","ic_qs_wifi_1","ic_qs_wifi_2","ic_qs_wifi_3","ic_qs_wifi_4","ic_qs_bluetooth_on","ic_qs_dnd"};
        Bitmap sheet=Bitmap.createBitmap(7*120,5*144,Bitmap.Config.ARGB_8888);sheet.eraseColor(0xff202124);Canvas canvas=new Canvas(sheet);Paint label=new Paint(3);label.setColor(Color.WHITE);label.setTextSize(9);
        for(int i=0;i<names.length;i++){
            Drawable d=RTileIcons.load(host,names[i]);check(d!=null,"all original R vectors load: "+names[i]);Drawable second=RTileIcons.load(host,names[i]);check(d!=second,"tile instances have independent tint and bounds");
            int x=(i%7)*120,y=i/7*144;d.setBounds(x+24,y+8,x+96,y+80);d.setTint(Color.WHITE);d.draw(canvas);canvas.drawText(names[i].replace("ic_qs_","").replace("ic_",""),x+2,y+98,label);
            Bitmap icon=Bitmap.createBitmap(48,48,Bitmap.Config.ARGB_8888);
            for(int tint:new int[]{Color.BLACK,Color.WHITE,0xff1a73e8,0xff808080}){
                icon.eraseColor(Color.TRANSPARENT);second.setBounds(0,0,48,48);second.setTint(tint);second.draw(new Canvas(icon));
                int count=0;String mismatch=null;
                for(int row=0;row<48;row++)for(int col=0;col<48;col++){
                    int pixel=icon.getPixel(col,row),alpha=Color.alpha(pixel);
                    if(alpha>24){
                        count++;
                        // Canvas stores premultiplied channels. Reading a translucent
                        // antialiased edge back introduces up to 255/alpha rounding.
                        int tolerance=Math.max(2,(255+alpha-1)/alpha);
                        if(Math.abs(Color.red(pixel)-Color.red(tint))>tolerance||Math.abs(Color.green(pixel)-Color.green(tint))>tolerance||Math.abs(Color.blue(pixel)-Color.blue(tint))>tolerance)
                            mismatch=Integer.toHexString(pixel)+" at "+col+","+row;
                    }
                }
                check(count>0&&mismatch==null,"original vector draws with native tint: "+names[i]+" tint="+Integer.toHexString(tint)+" mismatch="+mismatch);
            }
            icon.recycle();
        }
        try(java.io.FileOutputStream stream=new java.io.FileOutputStream(folder+"/rtile-icons.png")){sheet.compress(Bitmap.CompressFormat.PNG,100,stream);}sheet.recycle();
    }
}
