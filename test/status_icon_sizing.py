"""Exercise the actual dimension hooks with initial/reloaded resources and package isolation."""
from pathlib import Path
import argparse, subprocess, tempfile
parser=argparse.ArgumentParser();parser.add_argument('tools',type=Path);args=parser.parse_args()
tools=args.tools.resolve();repo=Path(__file__).resolve().parents[1];java=next((tools/'jre').rglob('java.exe'))
fixtures={
'android.util.DisplayMetrics': 'public class DisplayMetrics { public float density=3.25f; }',
'android.view.View': 'public class View { public android.content.res.Resources getResources(){return null;} }',
'android.content.res.Resources': r'''public class Resources {
 public boolean sysui=true;public int notification=49;public float density=3.25f;
 public int getIdentifier(String n,String t,String p){
  if("android".equals(p)&&"status_bar_system_icon_size".equals(n))return 0x105036f;
  if(!sysui||!"com.android.systemui".equals(p))return 0;
  if("status_bar_icon_drawing_size".equals(n))return 0x7f070be1;
  String[] names={"status_bar_mobile_signal_size","status_bar_mobile_signal_size_updated","status_bar_wifi_signal_size","status_bar_wifi_signal_height_updated"};
  for(int i=0;i<names.length;i++)if(names[i].equals(n))return 0x7f070c10+i;return 0;
 }
 public android.util.DisplayMetrics getDisplayMetrics(){android.util.DisplayMetrics m=new android.util.DisplayMetrics();m.density=density;return m;}
 public int getDimensionPixelSize(int id){Object v=de.robv.android.xposed.XposedBridge.before(this,"getDimensionPixelSize",id);return v==null?nativeSize(id):((Number)v).intValue();}
 public int getDimensionPixelOffset(int id){Object v=de.robv.android.xposed.XposedBridge.before(this,"getDimensionPixelOffset",id);return v==null?nativeSize(id):((Number)v).intValue();}
 public float getDimension(int id){Object v=de.robv.android.xposed.XposedBridge.before(this,"getDimension",id);return v==null?nativeSize(id):((Number)v).floatValue();}
 int nativeSize(int id){return id==0x7f070be1?notification:39;}
}''',
'de.robv.android.xposed.XC_MethodHook': r'''public class XC_MethodHook {
 public static class MethodHookParam {public Object thisObject;public Object[] args;public Object result; public void setResult(Object v){result=v;}}
 protected void beforeHookedMethod(MethodHookParam p){}
}''',
'de.robv.android.xposed.XposedBridge': r'''public class XposedBridge {
 public static java.util.Map<String,XC_MethodHook> hooks=new java.util.HashMap<>();
 public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m.getName(),h);}
 public static void deoptimizeMethod(java.lang.reflect.Member m){}
 public static Object before(Object owner,String name,int id){XC_MethodHook h=hooks.get(name);if(h==null)return null;XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=owner;p.args=new Object[]{id};h.beforeHookedMethod(p);return p.result;}
}''',
'com.android.systemui.statusbar.StatusBarIconView': 'public class StatusBarIconView {public void reloadDimens$3(){}}',
'com.android.systemui.statusbar.pipeline.mobile.ui.view.ModernStatusBarMobileView':'public class ModernStatusBarMobileView {public void configureLayoutForNewStatusBarIcons(){}public void onConfigurationChanged(){}}',
'com.android.systemui.statusbar.pipeline.wifi.ui.view.ModernStatusBarWifiView':'public class ModernStatusBarWifiView {public void updateDimensions(){}public void onConfigurationChanged(){}}',
}
harness=r'''package dev.pixelsuite.status;
import android.content.res.Resources;
public class StatusIconSizingTest {
 static int count;static void check(boolean ok){if(!ok)throw new AssertionError("case "+count);count++;}
 public static void main(String[] args)throws Exception {
  StatusIconSizing.install(StatusIconSizingTest.class.getClassLoader());
  check(de.robv.android.xposed.XposedBridge.hooks.size()==3);
  Resources r=new Resources();
  for(int size:new int[]{49,49,60,49}){
   r.notification=size;
   // A configuration reload resets native dimensions to 39; no signal/tint
   // callback is emitted. Every first read must still use the common source.
   for(int id:new int[]{0x7f070c10,0x7f070c11,0x7f070c12,0x7f070c13,0x105036f}){
    check(r.getDimensionPixelSize(id)==Math.round(size*1f));
    check(r.getDimensionPixelOffset(id)==Math.round(size*1f));
    check(Math.abs(r.getDimension(id)-size*1f)<0.001f);
   }
   check(r.getDimensionPixelSize(0x7f070be1)==size);
   check(r.getDimensionPixelSize(0x7f070fff)==39);
   check(r.getDimensionPixelSize(0x1080001)==39);
  }
  Resources module=new Resources();module.sysui=false;
  check(module.getDimensionPixelSize(0x7f070c10)==39);
  check(module.getDimension(0x105036f)==39);
  Resources recreated=new Resources();recreated.notification=54;
  check(recreated.getDimensionPixelSize(0x7f070c11)==54);
  check(r.getDimensionPixelSize(0x7f070c11)==49);
  System.out.println("PASS "+count+" initial/configuration/wallpaper dimension reads, notification source and package isolation checks");
 }
}'''
with tempfile.TemporaryDirectory(prefix='status-icon-sizing-') as temp:
 root=Path(temp);sources=[]
 for name,body in fixtures.items():
  path=root/(name.replace('.','/')+'.java');path.parent.mkdir(parents=True,exist_ok=True)
  path.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');sources.append(path)
 probe=root/'dev/pixelsuite/status/StatusIconSizingTest.java';probe.parent.mkdir(parents=True,exist_ok=True);probe.write_text(harness,encoding='utf-8')
 subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',root,*sources,repo/'pixel-suite/src/dev/pixelsuite/status/StatusIconSizing.java',probe],check=True)
 subprocess.run([java,'-cp',root,'dev.pixelsuite.status.StatusIconSizingTest'],check=True)
