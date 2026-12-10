"""Exercise initial/navigation reload dimensions and the original outline constructor scope."""
from pathlib import Path
import argparse,subprocess,tempfile
parser=argparse.ArgumentParser();parser.add_argument('tools',type=Path);args=parser.parse_args()
tools=args.tools.resolve();repo=Path(__file__).resolve().parents[1];java=next((tools/'jre').rglob('java.exe'))
fixtures={
'android.graphics.Insets':'public class Insets {public static final Insets NONE=new Insets(0);public int left,top,right,bottom;public Insets(int b){bottom=b;}public static Insets of(int l,int t,int r,int b){Insets i=new Insets(b);i.left=l;i.top=t;i.right=r;return i;}}',
'android.view.WindowInsets':'public class WindowInsets {public static class Type {public static int navigationBars(){return 2;}public static int mandatorySystemGestures(){return 32;}}}',
'android.view.InsetsFrameProvider':'public class InsetsFrameProvider {public int type;public android.graphics.Insets size;public InsetsFrameProvider(int t){type=t;}public int getType(){return type;}public InsetsFrameProvider setInsetsSize(android.graphics.Insets s){size=s;return this;}}',
'com.android.launcher3.taskbar.TaskbarInsetsController':'''public class TaskbarInsetsController {public TaskbarActivityContext context;public TaskbarInsetsController(TaskbarActivityContext c){context=c;}
 public void setProviderInsets(android.view.InsetsFrameProvider p,int gravity,int rotation){p.setInsetsSize(new android.graphics.Insets(p.type==2?52:104));}
 public static android.graphics.Insets getInsetsForGravity(int pixels,int gravity){if((gravity&80)==80)return android.graphics.Insets.of(0,0,0,pixels);return (gravity&0x800003)==0x800003?android.graphics.Insets.of(pixels,0,0,0):android.graphics.Insets.of(0,0,pixels,0);}
 public void onTaskbarOrBubblebarWindowHeightOrInsetsChanged(){} }''',
'android.util.DisplayMetrics':'public class DisplayMetrics {public float density=3.25f;}',
'android.util.Log':'public class Log {public static int w(String a,String b,Throwable t){throw new AssertionError(b,t);}}',
'android.content.res.Configuration':'public class Configuration {public int smallestScreenWidthDp=369;}',
'android.content.Context':'public class Context {public android.content.res.Resources resources=new android.content.res.Resources();public android.content.res.Resources getResources(){return resources;}}',
'android.content.res.Resources':r'''public class Resources {
 public int mode=2;public String owner="com.google.android.apps.nexuslauncher";public android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();public Configuration config=new Configuration();
 public int getIdentifier(String n,String t,String p){
  if("android".equals(p)&&"config_navBarInteractionMode".equals(n))return 0x10e0001;
  if(!owner.equals(p))return 0;
  String[] names={"taskbar_stashed_small_screen","taskbar_stashed_handle_height","taskbar_stashed_size","navigation_home_handle_width","navigation_handle_radius","navigation_handle_bottom","navigation_bar_height","navigation_bar_frame_height","navigation_bar_size"};
  for(int i=0;i<names.length;i++)if(names[i].equals(n))return 0x7f070001+i;return 0;
 }
 public int getInteger(int id){return mode;}public Configuration getConfiguration(){return config;}public android.util.DisplayMetrics getDisplayMetrics(){return metrics;}
 public float getDimension(int id){Object v=de.robv.android.xposed.XposedBridge.read(this,"getDimension",id);return v==null?999:((Number)v).floatValue();}
 public int getDimensionPixelSize(int id){Object v=de.robv.android.xposed.XposedBridge.read(this,"getDimensionPixelSize",id);return v==null?999:((Number)v).intValue();}
 public int getDimensionPixelOffset(int id){Object v=de.robv.android.xposed.XposedBridge.read(this,"getDimensionPixelOffset",id);return v==null?999:((Number)v).intValue();}
}''',
'de.robv.android.xposed.XC_MethodHook':r'''public class XC_MethodHook {
 public static class MethodHookParam {public Object thisObject;public Object[] args;public Object result;public boolean error;public boolean hasThrowable(){return error;}public void setResult(Object v){result=v;}}
 protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
}''',
'de.robv.android.xposed.XposedBridge':r'''public class XposedBridge {
 public static java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
 public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}public static void deoptimizeMethod(java.lang.reflect.Member m){}
 public static void call(java.lang.reflect.Method m,Object owner,Object...args)throws Throwable {
  XC_MethodHook.MethodHookParam p=before(m,owner,args);try {m.invoke(owner,args);}catch(java.lang.reflect.InvocationTargetException e){p.error=true;}
  XC_MethodHook h=hooks.get(m);if(h!=null)h.afterHookedMethod(p);
 }
 public static Object read(Object r,String name,int id){try {return before(r.getClass().getMethod(name,int.class),r,id).result;}catch(Throwable e){throw new AssertionError(e);}}
 public static XC_MethodHook.MethodHookParam before(java.lang.reflect.Member m,Object o,Object...args)throws Throwable {
  XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=o;p.args=args;XC_MethodHook h=hooks.get(m);if(h!=null)h.beforeHookedMethod(p);return p;
 }
}''',
'com.android.launcher3.taskbar.TaskbarActivityContext':'public class TaskbarActivityContext extends android.content.Context {public boolean phone=true;public boolean isPhoneGestureNavMode(){return phone;}public void init(){}public int getDefaultTaskbarWindowSize(){return 0;}}',
'com.android.launcher3.taskbar.StashedHandleViewController':'public class StashedHandleViewController {public java.lang.ref.WeakReference<Object> mActivityRef;public StashedHandleViewController(Object a){mActivityRef=new java.lang.ref.WeakReference<>(a);}}',
'com.android.launcher3.taskbar.StashedHandleViewController$1':'public class StashedHandleViewController$1 {public StashedHandleViewController$1(StashedHandleViewController c,int h){}}',
}
harness=r'''package dev.pixelsuite.navigation;
import android.content.res.Resources;
import com.android.launcher3.taskbar.*;
import de.robv.android.xposed.XposedBridge;
public class ClassicNavigationTest {
 static int count;static void check(boolean v){if(!v)throw new AssertionError("case "+count);count++;}
 public static void main(String[] args)throws Throwable {
  boolean launcher=args[0].equals("launcher");ClassicNavigation.install(ClassicNavigationTest.class.getClassLoader(),launcher);
  Resources r=new Resources();if(!launcher)r.owner="com.android.systemui";
  String[] names=launcher?new String[]{"taskbar_stashed_small_screen","taskbar_stashed_handle_height","taskbar_stashed_size"}:new String[]{"navigation_home_handle_width","navigation_handle_radius","navigation_handle_bottom","navigation_bar_height","navigation_bar_frame_height","navigation_bar_size"};
  float[] values=launcher?new float[]{72,2,16}:new float[]{72,1,6,16,16,16};
  for(float density:new float[]{1,3.25f,4}) {
   r.metrics.density=density;
   for(int i=0;i<names.length;i++){
    int id=r.getIdentifier(names[i],"dimen",r.owner);
    check(Math.abs(r.getDimension(id)-values[i]*density)<.001f);
    check(r.getDimensionPixelSize(id)==Math.round(values[i]*density));
    check(r.getDimensionPixelOffset(id)==(int)(values[i]*density));
    r.mode=0;check(r.getDimensionPixelSize(id)==999);r.mode=2;
    r.config.smallestScreenWidthDp=600;check(r.getDimensionPixelSize(id)==999);r.config.smallestScreenWidthDp=369;
   }
  }
  check(r.getDimensionPixelSize(0x7f07ffff)==999);
  Resources unrelated=new Resources();unrelated.owner="other";check(unrelated.getDimensionPixelSize(0x7f070001)==999);
  if(launcher){
   TaskbarActivityContext a=new TaskbarActivityContext();StashedHandleViewController c=new StashedHandleViewController(a);
   java.lang.reflect.Constructor<?> ctor=StashedHandleViewController$1.class.getConstructor(StashedHandleViewController.class,int.class);
   check(((Integer)XposedBridge.before(ctor,null,c,78).args[1])==46);
   a.phone=false;check(((Integer)XposedBridge.before(ctor,null,c,78).args[1])==78);
   c.mActivityRef.clear();check(((Integer)XposedBridge.before(ctor,null,c,78).args[1])==78);
   TaskbarInsetsController insets=new TaskbarInsetsController(a);a.phone=true;
   java.lang.reflect.Method update=insets.getClass().getDeclaredMethod("setProviderInsets",android.view.InsetsFrameProvider.class,int.class,int.class);
   for(float density:new float[]{.75f,1,3.25f,4})for(int gravity:new int[]{80,0x800003,0x800005})for(int rotation=0;rotation<4;rotation++) {
    a.resources.metrics.density=density;
    android.view.InsetsFrameProvider nav=new android.view.InsetsFrameProvider(2);
    XposedBridge.call(update,insets,nav,gravity,rotation);
    check(nav.size.left+nav.size.top+nav.size.right+nav.size.bottom==1);
    check(gravity==80?nav.size.bottom==1:gravity==0x800003?nav.size.left==1:nav.size.right==1);
    android.view.InsetsFrameProvider touch=new android.view.InsetsFrameProvider(32);
    XposedBridge.call(update,insets,touch,gravity,rotation);check(touch.size.bottom==104);
   }
   a.phone=false;android.view.InsetsFrameProvider nativeBar=new android.view.InsetsFrameProvider(2);
   XposedBridge.call(update,insets,nativeBar,80,0);check(nativeBar.size.bottom==52);
   // The visible drawing window stays 16dp despite the 1px app reservation.
   r.metrics.density=3.25f;check(r.getDimensionPixelSize(r.getIdentifier("taskbar_stashed_size","dimen",r.owner))==52);
  }
  System.out.println("PASS "+count+" "+args[0]+" navigation dimensions, rotation reloads, gesture-only scope and outline margin checks");
 }
}'''
with tempfile.TemporaryDirectory(prefix='classic-navigation-') as temp:
 root=Path(temp);sources=[]
 for name,body in fixtures.items():
  p=root/(name.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');sources.append(p)
 p=root/'dev/pixelsuite/navigation/ClassicNavigationTest.java';p.parent.mkdir(parents=True,exist_ok=True);p.write_text(harness,encoding='utf-8')
 subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',root,*sources,repo/'pixel-suite/src/dev/pixelsuite/navigation/ClassicNavigation.java',p],check=True)
 for mode in ['launcher','systemui']:subprocess.run([java,'-cp',root,'dev.pixelsuite.navigation.ClassicNavigationTest',mode],check=True)
