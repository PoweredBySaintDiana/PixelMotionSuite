"""Exercise real appearance hooks with native-like resource and theme transactions."""
from pathlib import Path
import argparse,subprocess,tempfile

parser=argparse.ArgumentParser();parser.add_argument('tools',type=Path);args=parser.parse_args()
repo=Path(__file__).resolve().parents[1];tools=args.tools.resolve();java=next((tools/'jre').rglob('java.exe'))
fixtures={
'android.util.Log':'public class Log {public static int w(String a,String b,Throwable e){throw new AssertionError(b,e);}}',
'android.util.DisplayMetrics':'public class DisplayMetrics {public float density=3.25f;}',
'android.util.TypedValue':'public class TypedValue {public static final int TYPE_DIMENSION=5,COMPLEX_UNIT_DIP=1,TYPE_INT_COLOR_ARGB8=28;}',
'android.content.res.Resources':r'''public class Resources {
 public android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();public boolean launcher;
 public java.util.Map<Integer,String> names=new java.util.HashMap<>();
 public int getIdentifier(String name,String type,String owner){
  if(!type.equals("dimen"))return 0;
  if(owner.equals("com.google.android.apps.nexuslauncher")&&!launcher)return 0;
  if(owner.equals("com.android.systemui")&&launcher)return 0;
  if(name.equals("config_bottomDialogCornerRadius"))return 0;
  int id=(owner.equals("android")?0x01000000:0x7f000000)|(name.hashCode()&0xffffff);names.put(id,name);return id;
 }
 public android.util.DisplayMetrics getDisplayMetrics(){return metrics;}
 public float getDimension(int id){return ((Number)de.robv.android.xposed.XposedBridge.value(this,"getDimension",id,134f)).floatValue();}
 public int getDimensionPixelSize(int id){return ((Number)de.robv.android.xposed.XposedBridge.value(this,"getDimensionPixelSize",id,134)).intValue();}
 public int getDimensionPixelOffset(int id){return ((Number)de.robv.android.xposed.XposedBridge.value(this,"getDimensionPixelOffset",id,134)).intValue();}
}''',
'de.robv.android.xposed.XC_MethodHook':r'''public class XC_MethodHook {
 public static class MethodHookParam {public Object thisObject;public Object[] args;public Object result;public boolean error;
  java.util.Map<String,Object> extra=new java.util.HashMap<>();public boolean hasThrowable(){return error;}public Object getResult(){return result;}
  public void setResult(Object v){result=v;}public void setObjectExtra(String k,Object v){extra.put(k,v);}public Object getObjectExtra(String k){return extra.get(k);}}
 protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
}''',
'de.robv.android.xposed.XposedBridge':r'''public class XposedBridge {
 public static java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
 public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}
 public static void deoptimizeMethod(java.lang.reflect.Member m){}
 public static XC_MethodHook.MethodHookParam before(Class<?> type,String name,Object owner,Class<?>[] types,Object...args) {
  try {java.lang.reflect.Method m=type.getDeclaredMethod(name,types);XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=owner;p.args=args;
   XC_MethodHook h=hooks.get(m);if(h!=null)h.beforeHookedMethod(p);return p;
  } catch(Throwable e){throw new AssertionError(e);}
 }
 public static void after(Class<?> type,String name,Class<?>[] types,XC_MethodHook.MethodHookParam p) {
  try{XC_MethodHook h=hooks.get(type.getDeclaredMethod(name,types));if(h!=null)h.afterHookedMethod(p);}catch(Throwable e){throw new AssertionError(e);}
 }
 public static Object value(Object owner,String name,int id,Object fallback){XC_MethodHook.MethodHookParam p=before(owner.getClass(),name,owner,new Class<?>[]{int.class},id);return p.result==null?fallback:p.result;}
}''',
'android.content.om.FabricatedOverlay':r'''public class FabricatedOverlay {
 public java.util.Map<String,int[]> entries=new java.util.HashMap<>();
 public void setResourceValue(String name,int type,int value,String config){
  if(type<16||type>31)throw new IllegalArgumentException("dataType");
  de.robv.android.xposed.XC_MethodHook.MethodHookParam p=de.robv.android.xposed.XposedBridge.before(getClass(),"setResourceValue",this,new Class<?>[]{String.class,int.class,int.class,String.class},name,type,value,config);
  entries.put((String)p.args[0],new int[]{(Integer)p.args[1],(Integer)p.args[2]});
 }
 public void setResourceValue(String name,float value,int unit,String config){entries.put(name,new int[]{5,(((int)value)<<8)|unit});}
}''',
'com.android.systemui.theme.ThemeOverlayController':r'''public class ThemeOverlayController {
 public android.content.res.Resources mResources=new android.content.res.Resources();public int seed;
 public android.content.om.FabricatedOverlay neutral,colors;
 public android.content.om.FabricatedOverlay newFabricatedOverlay(String name){
  de.robv.android.xposed.XC_MethodHook.MethodHookParam p=de.robv.android.xposed.XposedBridge.before(getClass(),"newFabricatedOverlay",this,new Class<?>[]{String.class},name);
  android.content.om.FabricatedOverlay overlay=new android.content.om.FabricatedOverlay();p.result=overlay;
  de.robv.android.xposed.XposedBridge.after(getClass(),"newFabricatedOverlay",new Class<?>[]{String.class},p);return (android.content.om.FabricatedOverlay)p.result;
 }
 public void createOverlays(int color){
  de.robv.android.xposed.XC_MethodHook.MethodHookParam p=de.robv.android.xposed.XposedBridge.before(getClass(),"createOverlays",this,new Class<?>[]{int.class},color);
  try {
   seed=(Integer)p.args[0];neutral=newFabricatedOverlay("neutral");colors=newFabricatedOverlay("dynamic");
   for(String name:new String[]{"system_primary_light","system_background_light","system_background_dark","system_on_surface_light","system_shade_active_light","system_error_light"})
    colors.setResourceValue("android:color/"+name,28,color,null);
   if(color==123)throw new IllegalStateException("native failure");
  } catch(RuntimeException error){p.error=true;throw error;}
  finally{de.robv.android.xposed.XposedBridge.after(getClass(),"createOverlays",new Class<?>[]{int.class},p);}
 }
}''',
'com.android.systemui.theme.ThemeOverlayController$$ExternalSyntheticLambda3':'public class ThemeOverlayController$$ExternalSyntheticLambda3 {public void accept(Object value){}}',
}
harness=r'''package dev.pixelsuite.appearance;
import android.content.res.Resources;
import android.content.om.FabricatedOverlay;
import com.android.systemui.theme.ThemeOverlayController;
public class ClassicAppearanceTest {
 static int count;static void check(boolean v){count++;if(!v)throw new AssertionError("case "+count);}
 static int color(String s){Integer c=ClassicPalette.color("android:color/system_"+s);check(c!=null);return c;}
 static double luminance(int c){double r=0;int[] channels={(c>>16)&255,(c>>8)&255,c&255};double[] w={.2126,.7152,.0722};for(int i=0;i<3;i++){double v=channels[i]/255.;r+=w[i]*(v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4));}return r;}
 static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 public static void main(String[] args)throws Exception {
  String mode=args[0];boolean launcher=mode.equals("launcher"),round=!mode.equals("blue")&&!mode.equals("none"),blue=mode.equals("both")||mode.equals("blue");int dp=Integer.parseInt(args[1]);
  ClassicAppearance.install(ClassicAppearanceTest.class.getClassLoader(),launcher,round,dp,blue);
  int hookCount=de.robv.android.xposed.XposedBridge.hooks.size();ClassicAppearance.install(ClassicAppearanceTest.class.getClassLoader(),launcher,round,dp,blue);check(hookCount==de.robv.android.xposed.XposedBridge.hooks.size());
  Resources res=new Resources();res.launcher=launcher;
  for(float density:new float[]{1,2.625f,3.25f,4}) {
   res.metrics.density=density;
   for(String name:new String[]{launcher?"task_corner_radius_override":"notification_corner_radius","config_dialogCornerRadius",launcher?"task_corner_radius_override":"qs_corner_radius"}) {
    int id=res.getIdentifier(name,"dimen",name.startsWith("config")?"android":launcher?"com.google.android.apps.nexuslauncher":"com.android.systemui");
    check(res.getDimension(id)==(round?dp*density:134f));check(res.getDimensionPixelSize(id)==(round?Math.round(dp*density):134));check(res.getDimensionPixelOffset(id)==(round?(int)(dp*density):134));
   }
   for(String name:new String[]{"rounded_corner_radius","rounded_corner_radius_top","rounded_corner_radius_bottom","notification_shadow_radius","navigation_bar_height","task_corner_radius_small","colorAccent"}) {
    int id=res.getIdentifier(name,"dimen",name.startsWith("rounded")?"android":launcher?"com.google.android.apps.nexuslauncher":"com.android.systemui");check(res.getDimension(id)==134f);
   }
   if(!launcher)check(res.getDimension(res.getIdentifier("notification_corner_radius_small","dimen","com.android.systemui"))==(round?Math.min(4,dp)*density:134f));
  }
  ThemeOverlayController host=new ThemeOverlayController();
  for(int seed:new int[]{0xff00ff00,0xffff00ff,0xffc0ffee}) {
   host.createOverlays(seed);
   check(host.seed==(blue?ClassicPalette.BLUE:seed));
   int[] radius=host.neutral.entries.get("android:dimen/config_dialogCornerRadius");
   check((radius!=null)==(!launcher&&round));
   if(radius!=null){check(radius[0]==5);check(radius[1]==((dp<<8)|1));check(!host.neutral.entries.containsKey("android:dimen/config_bottomDialogCornerRadius"));}
   check(host.colors.entries.get("android:color/system_primary_light")[1]==(blue?ClassicPalette.BLUE:seed));
   check(host.colors.entries.get("android:color/system_background_light")[1]==(blue?0xffffffff:seed));
   check(host.colors.entries.get("android:color/system_error_light")[1]==seed);
  }
  try {host.createOverlays(123);}catch(IllegalStateException expected){}
  FabricatedOverlay unrelated=new FabricatedOverlay();unrelated.setResourceValue("android:color/system_primary_light",28,0xff123456,null);
  check(unrelated.entries.get("android:color/system_primary_light")[1]==0xff123456);
  check(ClassicPalette.color("other:color/system_primary_light")==null);
  check(ClassicPalette.color("android:color/system_error_light")==null);
  check(ClassicPalette.color("android:color/system_accent1_unknown")==null);
  check(ClassicPalette.color("android:color/system_primary")==null);
  check(color("primary_light")==0xff1a73e8);check(color("background_light")==0xffffffff);check(color("background_dark")==0xff121212);
  for(String group:new String[]{"accent1","accent2","accent3","neutral1","neutral2"}) {
   double previous=2;
   for(int tone:new int[]{0,10,50,100,200,300,400,500,600,700,800,900,1000}) {
    int c=color(group+"_"+tone);check((c>>>24)==255);check(luminance(c)<=previous);previous=luminance(c);
    check(color(group+"_"+tone+"_light")==c);check(color(group+"_"+tone+"_dark")==c);
   }
  }
  for(String modeName:new String[]{"light","dark"}) {
   check(contrast(color("on_surface_"+modeName),color("background_"+modeName))>=4.5);
   check(contrast(color("on_primary_"+modeName),color("primary_"+modeName))>=4.5);
   check(contrast(color("on_shade_active_"+modeName),color("shade_active_"+modeName))>=4.5);
   check(contrast(color("on_shade_inactive_"+modeName),color("shade_inactive_"+modeName))>=4.5);
  }
  System.out.println("PASS appearance "+mode+" / "+dp+"dp: "+count+" checks of resource origin, scale, theme regeneration, palette contrast, cancellation, isolation");
 }
}'''
with tempfile.TemporaryDirectory() as tmp:
 out=Path(tmp);sources=[]
 for name,body in fixtures.items():
  p=out/(name.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');sources.append(p)
 test=out/'ClassicAppearanceTest.java';test.write_text(harness,encoding='utf-8')
 prod=[repo/'pixel-suite/src/dev/pixelsuite/appearance'/f'{name}.java' for name in ('ClassicAppearance','ClassicCorners','ClassicPalette')]
 subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',out,*sources,*prod,test],check=True)
 for mode in ['none','corners','blue','both','launcher']:
  for radius in ([0,2,4,6,8,12,20,32,100] if mode in ['both','launcher'] else [8]):
   subprocess.run([java,'-cp',out,'dev.pixelsuite.appearance.ClassicAppearanceTest',mode,str(radius)],check=True)
