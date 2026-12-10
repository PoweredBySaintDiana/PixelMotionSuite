"""Exercise production signal binding and stale native tint emissions."""
from pathlib import Path
import argparse, subprocess, tempfile

parser=argparse.ArgumentParser(); parser.add_argument('tools',type=Path); args=parser.parse_args()
tools=args.tools.resolve(); repo=Path(__file__).resolve().parents[1]; java=next((tools/'jre').rglob('java.exe'))
fixtures={
 'android.content.Context':'public class Context {}',
 'android.content.res.Resources':'public class Resources {public String getResourceEntryName(int id){return "unknown";}}',
 'android.content.res.ColorStateList':'public class ColorStateList {public int color;public static ColorStateList valueOf(int c){ColorStateList s=new ColorStateList();s.color=c;return s;}}',
 'android.graphics.ColorFilter':'public class ColorFilter {}',
 'android.graphics.Paint':'public class Paint {public int getColor(){return -1;}}',
 'android.graphics.drawable.Drawable':'''public class Drawable {public int level,color;public boolean visible=true;
  public int getLevel(){return level;}public boolean setLevel(int l){level=l;return true;}public void setLayoutDirection(int l){}
  public void setTintList(android.content.res.ColorStateList t){color=t==null?0:t.color;}public void setColorFilter(android.graphics.ColorFilter f){}
  public android.graphics.ColorFilter getColorFilter(){return null;}public void invalidateSelf(){}public void setVisible(boolean a,boolean b){visible=a;}}''',
 'android.graphics.drawable.Icon':'public class Icon {public static final int TYPE_RESOURCE=2;public int getType(){return 2;}public String getResPackage(){return "com.android.systemui";}public int getResId(){return 1;}}',
 'android.view.ViewParent':'public interface ViewParent {ViewParent getParent();}',
 'android.view.View':'''public class View implements ViewParent {public static final int GONE=8,VISIBLE=0;public int visibility;public void setVisibility(int v){visibility=v;}public ViewParent parent;public ViewParent getParent(){return parent;}
  public android.content.Context getContext(){return new android.content.Context();}public android.content.res.Resources getResources(){return new android.content.res.Resources();}
  public int getLayoutDirection(){return 0;}}''',
 'android.view.ViewGroup':'public class ViewGroup extends View {}',
 'android.widget.ImageView':'''public class ImageView extends android.view.View {public android.graphics.drawable.Drawable drawable;public android.content.res.ColorStateList tint;
  public void setImageDrawable(android.graphics.drawable.Drawable d){drawable=d;}public android.graphics.drawable.Drawable getDrawable(){return drawable;}
  public void setImageTintList(android.content.res.ColorStateList t){tint=t;}public android.content.res.ColorStateList getImageTintList(){return tint;}}''',
 'android.util.Log':'public class Log {public static int w(String a,String b,Throwable c){throw new AssertionError(b,c);}}',
 'de.robv.android.xposed.XC_MethodHook':'''public class XC_MethodHook {public static class MethodHookParam {
  public Object thisObject;public Object[] args;public Object result;public boolean early;public boolean hasThrowable(){return false;}
  public Object getResult(){return result;}public void setResult(Object v){result=v;early=true;}}
  protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}protected void afterHookedMethod(MethodHookParam p)throws Throwable{}}''',
 'de.robv.android.xposed.XposedBridge':'''public class XposedBridge {
  public static java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
  public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}public static void deoptimizeMethod(java.lang.reflect.Member m){}
  public static Object call(java.lang.reflect.Method m,Object owner,Object...args)throws Throwable {
   XC_MethodHook h=hooks.get(m);XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=owner;p.args=args;
   if(h!=null)h.beforeHookedMethod(p);if(!p.early)p.result=m.invoke(owner,args);if(h!=null)h.afterHookedMethod(p);return p.result;}
 }''',
 'com.android.internal.statusbar.StatusBarIcon':'public class StatusBarIcon {public android.graphics.drawable.Icon icon;}',
 'com.android.systemui.statusbar.StatusBarIconView':'''public class StatusBarIconView extends android.widget.ImageView {public Object mNotification;
  public android.graphics.drawable.Drawable getIcon(com.android.internal.statusbar.StatusBarIcon i){return new android.graphics.drawable.Drawable();}}''',
 'com.android.systemui.common.shared.model.Icon':'public class Icon {public static class Resource extends Icon {public int resId;}}',
 'com.android.systemui.common.ui.binder.IconViewBinder':'''public class IconViewBinder {public static void bind(com.android.systemui.common.shared.model.Icon i,android.widget.ImageView v){}}''',
 'com.android.systemui.statusbar.pipeline.mobile.ui.view.ModernStatusBarMobileView':'public class ModernStatusBarMobileView extends android.view.ViewGroup {}',
 'com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconColors':'public class MobileIconColors {public int tint;public MobileIconColors(int c){tint=c;}}',
 'com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconBinder$bind$1$2$1$2$2':'''public class MobileIconBinder$bind$1$2$1$2$2 {
  public android.widget.ImageView $iconView;public Object $mobileDrawable;public int $r8$classId;
  public void emit(Object o){if($r8$classId==1)((android.view.View)$mobileDrawable).setVisibility(o==null?8:0);}}''',
 'com.android.systemui.statusbar.pipeline.mobile.ui.binder.MobileIconBinder$bind$1$2$1$10$1':'''public class MobileIconBinder$bind$1$2$1$10$1 {
  public android.widget.ImageView $iconView;public void emit(Object o){$iconView.setImageTintList(android.content.res.ColorStateList.valueOf(((MobileIconColors)o).tint));}}''',
 'com.android.systemui.statusbar.pipeline.wifi.ui.binder.WifiViewBinder$bind$1$1$1$1':'public class WifiViewBinder$bind$1$1$1$1 {public void emit(Object o){}}',
 'com.android.systemui.statusbar.pipeline.wifi.ui.binder.WifiViewBinder$bind$1$1$3$1':'public class WifiViewBinder$bind$1$1$3$1 {public android.widget.ImageView $iconView;public void emit(Object o){}}',
 'com.android.settingslib.graph.SignalDrawable':'''public class SignalDrawable extends android.graphics.drawable.Drawable {
  public android.graphics.Paint mForegroundPaint=new android.graphics.Paint();
  public boolean onLevelChange(int l)throws Throwable {level=l;de.robv.android.xposed.XposedBridge.call(getClass().getDeclaredMethod("setTintList",android.content.res.ColorStateList.class),this,android.content.res.ColorStateList.valueOf(-1));return true;}
  public void setTintList(android.content.res.ColorStateList t){super.setTintList(t);}public void updateAnimation(){}
  @Override public boolean equals(Object other){return other instanceof SignalDrawable&&((SignalDrawable)other).level==level;}
  @Override public int hashCode(){return level;}
 }''',
 'dev.pixelsuite.status.ClassicBattery':'public class ClassicBattery {public static void install(ClassLoader l){}}',
 'dev.pixelsuite.status.StatusIconSizing':'class StatusIconSizing {static void install(ClassLoader l){}}',
 'dev.pixelsuite.status.StatusIconAssets':'''class StatusIconAssets {
  static android.graphics.drawable.Drawable signal(android.content.Context c){return new android.graphics.drawable.Drawable();}
  static android.graphics.drawable.Drawable drawable(android.content.Context c,String n){return new android.graphics.drawable.Drawable();}}'''
}
harness='''package dev.pixelsuite.status;
import android.widget.ImageView;
import android.graphics.drawable.Drawable;
import android.content.res.ColorStateList;
import com.android.settingslib.graph.SignalDrawable;
import com.android.systemui.statusbar.pipeline.mobile.ui.view.ModernStatusBarMobileView;
import com.android.systemui.statusbar.pipeline.mobile.ui.binder.*;
import de.robv.android.xposed.XposedBridge;
public class ClassicStatusTest {
 static int count;static void check(boolean ok){if(!ok)throw new AssertionError("case "+count);count++;}
 static Drawable bind(ImageView image,SignalDrawable source)throws Throwable {
  MobileIconBinder$bind$1$2$1$2$2 b=new MobileIconBinder$bind$1$2$1$2$2();b.$iconView=image;b.$mobileDrawable=source;
  XposedBridge.call(b.getClass().getDeclaredMethod("emit",Object.class),b,new Object());return image.getDrawable();
 }
 public static void main(String[] a)throws Throwable {
  ClassicStatusIcons.install(ClassicStatusTest.class.getClassLoader());
  ImageView shade=new ImageView(),lock=new ImageView();shade.parent=new ModernStatusBarMobileView();lock.parent=new ModernStatusBarMobileView();
  shade.tint=ColorStateList.valueOf(0xff000000);lock.tint=ColorStateList.valueOf(-1);
  SignalDrawable s=new SignalDrawable(),l=new SignalDrawable();s.level=4;l.level=4;
  Drawable black=bind(shade,s),white=bind(lock,l);
  check(black!=white);check(black.color==0xff000000);check(white.color==-1);
  for(int level:new int[]{3,1,4,2}) {
   // The detached source re-emits its stale white constructor paint on each
   // signal-level change. It must not recolor the independently tinted target.
   XposedBridge.call(s.getClass().getDeclaredMethod("onLevelChange",int.class),s,level);
   check(black.level==level);check(black.color==0xff000000);check(white.color==-1);
  }
  MobileIconBinder$bind$1$2$1$10$1 t=new MobileIconBinder$bind$1$2$1$10$1();t.$iconView=shade;
  XposedBridge.call(t.getClass().getDeclaredMethod("emit",Object.class),t,new MobileIconColors(-1));
  check(black.color==-1);
  XposedBridge.call(t.getClass().getDeclaredMethod("emit",Object.class),t,new MobileIconColors(0xff000000));
  check(black.color==0xff000000);check(white.color==-1);
  check(bind(shade,s)==black);check(black.color==0xff000000);
  MobileIconBinder$bind$1$2$1$2$2 type=new MobileIconBinder$bind$1$2$1$2$2();
  type.$r8$classId=1;type.$iconView=new ImageView();type.$iconView.parent=shade.parent;
  android.view.ViewGroup container=new android.view.ViewGroup();type.$mobileDrawable=container;
  for(Object model:new Object[]{new Object(),null,new Object()}) {
   XposedBridge.call(type.getClass().getDeclaredMethod("emit",Object.class),type,model);
   check(container.visibility==8);check(type.$iconView.visibility==8);
  }
  type.$iconView=new ImageView();type.$mobileDrawable=new android.view.ViewGroup();
  XposedBridge.call(type.getClass().getDeclaredMethod("emit",Object.class),type,new Object());
  check(((android.view.View)type.$mobileDrawable).visibility==0);
  System.out.println("PASS "+count+" production signal binding, equal source, level-change tint and collector checks");
 }
}'''
with tempfile.TemporaryDirectory(prefix='classic-status-') as temp:
 root=Path(temp); sources=[]
 for name,body in fixtures.items():
  path=root/(name.replace('.','/')+'.java');path.parent.mkdir(parents=True,exist_ok=True)
  path.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');sources.append(path)
 probe=root/'dev/pixelsuite/status/ClassicStatusTest.java';probe.write_text(harness,encoding='utf-8')
 production=repo/'pixel-suite/src/dev/pixelsuite/status'
 subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',root,*sources,
                 production/'ClassicStatusIcons.java',production/'StatusIconTint.java',production/'StatusIconMapping.java',production/'WeakIdentityRegistry.java',probe],check=True)
 subprocess.run([java,'-cp',root,'dev.pixelsuite.status.ClassicStatusTest'],check=True)
