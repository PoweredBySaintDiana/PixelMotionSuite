"""Exercise launcher lifecycle/state callbacks and cleanup without a phone window."""
from pathlib import Path
import subprocess,sys,tempfile
repo=Path(__file__).resolve().parents[1];tools=Path(sys.argv[1]);java=next((tools/'jre').rglob('java.exe'))
fixtures={
'android.os.Bundle':'public class Bundle {}',
'android.os.Looper':'public class Looper {public static Looper getMainLooper(){return new Looper();}}',
'android.os.Handler':'public class Handler {public Handler(Looper l){}}',
'android.os.PowerManager':'public class PowerManager {public boolean awake=true;public boolean isInteractive(){return awake;}}',
'android.app.KeyguardManager':'public class KeyguardManager {public boolean locked;public boolean isKeyguardLocked(){return locked;}}',
'android.content.Intent':'public class Intent {public static final String ACTION_SCREEN_ON="on",ACTION_SCREEN_OFF="off",ACTION_USER_PRESENT="present";}',
'android.content.IntentFilter':'public class IntentFilter {public IntentFilter(String s){}public void addAction(String s){}}',
'android.content.BroadcastReceiver':'public abstract class BroadcastReceiver {public abstract void onReceive(Context c,Intent i);}',
'android.content.res.Configuration':'public class Configuration {}',
'android.content.res.Resources':'public class Resources {public int navigation=2;public int getIdentifier(String n,String t,String p){return n.equals("config_navBarInteractionMode")?1:0;}public int getInteger(int i){return navigation;}}',
'android.content.Context':'''public class Context {
 public static final int RECEIVER_NOT_EXPORTED=4;public int receivers;public android.content.res.Resources resources=new android.content.res.Resources();
 public android.os.PowerManager power=new android.os.PowerManager();public android.app.KeyguardManager keyguard=new android.app.KeyguardManager();
 public android.content.res.Resources getResources(){return resources;}
 public <T>T getSystemService(Class<T> type){return type.cast(type==android.os.PowerManager.class?power:keyguard);}
 public Intent registerReceiver(BroadcastReceiver r,IntentFilter f,String p,android.os.Handler h,int flags){receivers++;return null;}
 public void unregisterReceiver(BroadcastReceiver r){receivers--;}
}''',
'android.util.Log':'public class Log {public static int w(String t,String m,Throwable e){return 0;}}',
'android.view.Display':'public class Display {public static final int DEFAULT_DISPLAY=0,STATE_ON=2,STATE_OFF=1,STATE_DOZE=3;public int id,state=STATE_ON;public int getDisplayId(){return id;}public int getState(){return state;}}',
'android.view.WindowInsetsController':'public class WindowInsetsController {public static final int APPEARANCE_LIGHT_NAVIGATION_BARS=16;public int appearance;public int getSystemBarsAppearance(){return appearance;}}',
'android.view.Window':'''public class Window {public android.widget.FrameLayout root;public WindowInsetsController insets=new WindowInsetsController();public View getDecorView(){return root;}public WindowInsetsController getInsetsController(){return insets;}}''',
'android.view.View':'''public class View {
 public static final int VISIBLE=0,INVISIBLE=4,IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS=4,SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR=16;
 public ViewGroup parent;public ContextUnused unused;public android.content.Context context;public Display display=new Display();public boolean attached=true,clickable,focusable;public int visibility=VISIBLE,windowVisibility=VISIBLE,flags;public ViewGroup.LayoutParams params;
 public View(android.content.Context c){context=c;}public android.content.Context getContext(){return context;}public android.content.res.Resources getResources(){return context.getResources();}
 public Display getDisplay(){return parent==null?display:parent.getDisplay();}public boolean isAttachedToWindow(){return attached;}public int getWindowVisibility(){return parent==null?windowVisibility:parent.getWindowVisibility();}
 public View getRootView(){return parent==null?this:parent.getRootView();}public int getSystemUiVisibility(){return flags;}public void setVisibility(int v){visibility=v;}public int getVisibility(){return visibility;}
 public void setClickable(boolean c){clickable=c;}public void setFocusable(boolean f){focusable=f;}public void setImportantForAccessibility(int n){}public ViewGroup.LayoutParams getLayoutParams(){return params;}
 protected void onAttachedToWindow(){}protected void onDetachedFromWindow(){}protected void onWindowVisibilityChanged(int v){}protected void onConfigurationChanged(android.content.res.Configuration c){}
 public void attach(){attached=true;onAttachedToWindow();}public void detach(){attached=false;onDetachedFromWindow();}
 static class ContextUnused{}
}''',
'android.view.ViewGroup':'''public class ViewGroup extends View {
 public static class LayoutParams {public int width,height;public LayoutParams(int w,int h){width=w;height=h;}}
 public java.util.ArrayList<View> children=new java.util.ArrayList<>();public ViewGroup(android.content.Context c){super(c);}
 public void addView(View v,LayoutParams p){v.params=p;v.parent=this;children.add(v);v.attach();}
 public void removeView(View v){children.remove(v);v.detach();v.parent=null;}
 public void setClipChildren(boolean v){}public void setClipToPadding(boolean v){}
}''',
'android.widget.FrameLayout':'''public class FrameLayout extends android.view.ViewGroup {public FrameLayout(android.content.Context c){super(c);}public static class LayoutParams extends android.view.ViewGroup.LayoutParams {public LayoutParams(int w,int h){super(w,h);}}}''',
'android.app.Activity':'''public class Activity extends android.content.Context {public boolean focused=true;public android.view.Window window=new android.view.Window();public Activity(){window.root=new android.widget.FrameLayout(this);}public android.view.Window getWindow(){return window;}public boolean hasWindowFocus(){return focused;}}''',
'com.android.launcher3.statemanager.BaseState':'public class BaseState {}',
'com.android.launcher3.LauncherState':'public class LauncherState extends com.android.launcher3.statemanager.BaseState {public static final LauncherState NORMAL=new LauncherState(),ALL_APPS=new LauncherState(),OVERVIEW=new LauncherState(),BACKGROUND_APP=new LauncherState();}',
'com.android.launcher3.statemanager.StateManager':'''public class StateManager {
 public interface StateListener {void onStateTransitionStart(Object state);void onStateTransitionComplete(Object state);}
 public BaseState mState=com.android.launcher3.LauncherState.NORMAL;public boolean changing;public java.util.List<StateListener> listeners=new java.util.ArrayList<>();
 public void addStateListener(StateListener listener){listeners.add(listener);}public void removeStateListener(StateListener listener){listeners.remove(listener);}public boolean isInTransition(){return changing;}
 public void start(BaseState state){changing=true;mState=state;for(StateListener l:listeners)l.onStateTransitionStart(state);}
 public void finish(BaseState state){changing=false;mState=state;for(StateListener l:listeners)l.onStateTransitionComplete(state);}
}''',
'com.android.launcher3.Launcher':'''public class Launcher extends android.app.Activity {
 public com.android.launcher3.statemanager.StateManager mStateManager=new com.android.launcher3.statemanager.StateManager();
 public void onCreate(android.os.Bundle b){}public void onResume(){}public void onPause(){}public void onDestroy(){}public void onWindowFocusChanged(boolean focused){this.focused=focused;}
}''',
'com.android.launcher3.util.SystemUiController':'public class SystemUiController {public android.view.View mView;public SystemUiController(android.view.View v){mView=v;}public void updateUiState(int n,int v){}}',
'dev.pixelsuite.assist.CornerOverlay':'''final class CornerOverlay extends android.widget.FrameLayout {
 boolean shown;int starts,stops;float tint;
 CornerOverlay(android.content.Context c,android.view.View v)throws ReflectiveOperationException{super(c);}
 void visible(boolean v)throws ReflectiveOperationException{if(shown==v)return;shown=v;if(v)starts++;else stops++;}
 void darkness(float v)throws ReflectiveOperationException{tint=v;}void stop(){stops++;}
}''',
'dev.pixelsuite.assist.HomeAssistTest':'''public class HomeAssistTest {
 static int checks;static void check(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
 static void call(com.android.launcher3.Launcher owner,String name,Class<?>[] types,Object...args)throws Throwable {
  java.lang.reflect.Method m=com.android.launcher3.Launcher.class.getDeclaredMethod(name,types);de.robv.android.xposed.XposedBridge.Param p=de.robv.android.xposed.XposedBridge.before(m,owner,args);m.invoke(owner,args);de.robv.android.xposed.XposedBridge.after(m,p);
 }
 static void event(com.android.launcher3.Launcher owner,String name)throws Throwable{call(owner,name,new Class<?>[0]);}
 static void focus(com.android.launcher3.Launcher owner,boolean f)throws Throwable{call(owner,"onWindowFocusChanged",new Class<?>[]{boolean.class},f);}
 public static void main(String[] args)throws Throwable {
  ClassLoader loader=HomeAssistTest.class.getClassLoader();de.robv.android.xposed.XposedBridge.deoptFailures=1;HomeAssistCorners.install(loader);
  check(de.robv.android.xposed.XposedBridge.hooks.isEmpty(),"compatibility failure rolls back all partial hooks");HomeAssistCorners.install(loader);
  check(de.robv.android.xposed.XposedBridge.hooks.size()==6,"only launcher lifecycle/focus and native color events are hooked");
  for(java.lang.reflect.Member m:de.robv.android.xposed.XposedBridge.hooks.keySet())check(!m.getName().contains("Layout")&&!m.getName().contains("Draw")&&!m.getName().contains("Touch"),"no late layout or gesture hooks");
  for(int bits=0;bits<256;bits++){boolean g=(bits&1)!=0,a=(bits&2)!=0,r=(bits&4)!=0,f=(bits&8)!=0,n=(bits&16)!=0,t=(bits&32)!=0,k=(bits&64)!=0,w=(bits&128)!=0;
   check(HomeAssistCorners.eligible(g,a,2,r,f,n,t,k,w)==(g&&a&&r&&f&&n&&!t&&!k&&w),"complete visibility gate matrix");
   check(!HomeAssistCorners.eligible(g,a,1,r,f,n,t,k,w)&&!HomeAssistCorners.eligible(g,a,3,r,f,n,t,k,w),"offscreen/doze always hidden");
  }
  com.android.launcher3.Launcher owner=new com.android.launcher3.Launcher();call(owner,"onCreate",new Class<?>[]{android.os.Bundle.class},new android.os.Bundle());
  HomeAssistCorners.Session session=HomeAssistCorners.session(owner);check(session!=null,"session attaches at activity construction");
  HomeAssistCorners.HomeLayer layer=session.layer;check(layer.getLayoutParams().width==-1&&layer.getLayoutParams().height==-1,"root gets final MATCH_PARENT bounds before first measurement");
  check(layer.corners.getLayoutParams().width==-1&&layer.corners.getLayoutParams().height==-1,"original corners consume the same first-layout bounds");check(!layer.clickable&&!layer.focusable,"decoration does not intercept home gestures");
  check(!layer.corners.shown,"not drawn before launcher resumes");event(owner,"onResume");check(layer.corners.shown,"ordinary foreground desktop shows original corners");
  int starts=layer.corners.starts;for(int i=0;i<20;i++)session.update();check(layer.corners.starts==starts,"repeated state events never restart appear animation");
  for(com.android.launcher3.LauncherState state:new com.android.launcher3.LauncherState[]{com.android.launcher3.LauncherState.ALL_APPS,com.android.launcher3.LauncherState.OVERVIEW,com.android.launcher3.LauncherState.BACKGROUND_APP}){
   owner.mStateManager.start(state);check(!layer.corners.shown,"transition out of desktop hides synchronously");owner.mStateManager.finish(state);check(!layer.corners.shown,"drawer/recents/app states stay hidden");
   owner.mStateManager.start(com.android.launcher3.LauncherState.NORMAL);check(!layer.corners.shown,"return gesture does not draw before desktop settles");owner.mStateManager.finish(com.android.launcher3.LauncherState.NORMAL);check(layer.corners.shown,"return to desktop restores hints");
  }
  event(owner,"onPause");check(!layer.corners.shown,"app opening hides on pause before another window draws");event(owner,"onResume");check(layer.corners.shown,"resume restores home");
  focus(owner,false);check(!layer.corners.shown,"shade/assistant/covering window hides on focus loss");focus(owner,true);check(layer.corners.shown,"closing shade restores hints");
  owner.keyguard.locked=true;session.receiver.onReceive(owner,new android.content.Intent());check(!layer.corners.shown,"locked phone cannot duplicate SystemUI lockscreen hints");owner.keyguard.locked=false;
  owner.power.awake=false;session.receiver.onReceive(owner,new android.content.Intent());check(!layer.corners.shown,"screen-off cancels home appearance");owner.power.awake=true;session.update();check(layer.corners.shown,"wake and unlocked home visible");
  owner.resources.navigation=0;session.update();check(!layer.corners.shown,"button navigation hides gesture hints");owner.resources.navigation=2;
  session.root.display.state=3;session.update();check(!layer.corners.shown,"doze hides hints");session.root.display.state=2;
  session.root.windowVisibility=4;session.update();check(!layer.corners.shown,"invisible launcher window stays hidden");session.root.windowVisibility=0;
  session.root.display.id=1;session.update();check(!layer.corners.shown,"external display suppressed");session.root.display.id=0;
  owner.window.insets.appearance=16;session.update();check(layer.corners.shown&&layer.corners.tint==1,"light navigation background produces black home corners");
  owner.window.insets.appearance=0;com.android.launcher3.util.SystemUiController ui=new com.android.launcher3.util.SystemUiController(session.root);
  java.lang.reflect.Method color=ui.getClass().getDeclaredMethod("updateUiState",int.class,int.class);de.robv.android.xposed.XposedBridge.Param p=de.robv.android.xposed.XposedBridge.before(color,ui,0,0);de.robv.android.xposed.XposedBridge.after(color,p);check(layer.corners.tint==0,"native bar-color callback updates without polling");
  CornerOverlay previous=layer.corners;layer.onConfigurationChanged(new android.content.res.Configuration());check(layer.corners!=previous&&previous.stops>0,"rotation cancels old animation before rebuilding");check(layer.children.size()==1&&layer.corners.getLayoutParams().width==-1,"rotation leaves one child with final first-measure bounds");
  event(owner,"onResume");check(owner.window.root.children.size()==1&&owner.receivers==1&&owner.mStateManager.listeners.size()==1,"repeat resume does not duplicate views or listeners");
  event(owner,"onDestroy");check(HomeAssistCorners.session(owner)==null&&owner.receivers==0&&owner.mStateManager.listeners.isEmpty()&&owner.window.root.children.isEmpty(),"destroy removes view, state subscription and broadcast receiver");
  com.android.launcher3.Launcher external=new com.android.launcher3.Launcher();external.window.root.display.id=1;call(external,"onCreate",new Class<?>[]{android.os.Bundle.class},new android.os.Bundle());check(HomeAssistCorners.session(external)==null&&external.window.root.children.isEmpty(),"external activity never attaches hints");
  System.out.println("PASS home assistant corners: "+checks+" lifecycle, state, first-layout inputs, appearance, cleanup and failure checks (fixtures; live rendering separate)");
 }
}'''
}
with tempfile.TemporaryDirectory() as temp:
 root=Path(temp);paths=[]
 for name,body in fixtures.items():
  path=root/(name.replace('.','/')+'.java');path.parent.mkdir(parents=True,exist_ok=True);path.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');paths.append(path)
 paths += [repo/'pixel-suite/src/dev/pixelsuite/assist/HomeAssistCorners.java',repo/'pixel-suite/compile-only/de/robv/android/xposed/XC_MethodHook.java',repo/'test/recording/de/robv/android/xposed/XposedBridge.java']
 subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',root,*paths],check=True)
 subprocess.run([java,'-cp',root,'dev.pixelsuite.assist.HomeAssistTest'],check=True)
