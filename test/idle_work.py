"""Exercise real visibility/deferral code and the Dock's actual polling methods."""
from pathlib import Path
import subprocess
import sys
import tempfile

here = Path(__file__).resolve().parent
tools = Path(sys.argv[1]).resolve()
java = next((tools / 'jre').rglob('java.exe'))
source = here.parent / 'pixel-suite/src/dev/pixelmotion/a10/recents'
fixtures = {
    'android.content.Intent': '''public class Intent {
        public static final String ACTION_SCREEN_ON="on",ACTION_SCREEN_OFF="off",ACTION_USER_PRESENT="unlock";
    }''',
    'android.content.IntentFilter': 'public class IntentFilter {public IntentFilter(String name){}public void addAction(String name){}}',
    'android.content.BroadcastReceiver': 'public abstract class BroadcastReceiver {public abstract void onReceive(Context c,Intent i);}',
    'android.content.Context': '''public class Context {
        public android.os.PowerManager power=new android.os.PowerManager();
        public java.util.Set<BroadcastReceiver> receivers=new java.util.HashSet<>();
        public Context getApplicationContext(){return this;}
        public <T>T getSystemService(Class<T> type){return type.cast(power);}
        public Intent registerReceiver(BroadcastReceiver r,IntentFilter f){if(!receivers.add(r))throw new AssertionError("duplicate receiver");return null;}
        public void unregisterReceiver(BroadcastReceiver r){if(!receivers.remove(r))throw new AssertionError("missing receiver");}
        public void screen(boolean on){power.interactive=on;for(BroadcastReceiver r:new java.util.ArrayList<>(receivers))r.onReceive(this,new Intent());}
    }''',
    'android.os.PowerManager': 'public class PowerManager {public boolean interactive=true;public boolean isInteractive(){return interactive;}}',
    'android.os.Looper': 'public class Looper {static final Looper MAIN=new Looper();public static Looper getMainLooper(){return MAIN;}public static Looper myLooper(){return MAIN;}}',
    'android.os.Handler': '''public class Handler {
        public static long now;
        static final java.util.Map<Runnable,Long> queue=new java.util.LinkedHashMap<>();
        public Handler(Looper l){}public boolean post(Runnable r){return postDelayed(r,0);}
        public boolean postDelayed(Runnable r,long ms){queue.put(r,now+ms);return true;}
        public void removeCallbacks(Runnable r){queue.remove(r);}
        public static int size(){return queue.size();}
        public static void advance(long ms){now+=ms;flush();}
        public static void flush(){int limit=100;for(;;){Runnable next=null;for(java.util.Map.Entry<Runnable,Long> e:queue.entrySet())if(e.getValue()<=now){next=e.getKey();break;}if(next==null)return;if(--limit==0)throw new AssertionError("handler loop");queue.remove(next);next.run();}}
    }''',
    'android.view.View': '''public class View {
        public static final int VISIBLE=0,INVISIBLE=4,GONE=8;
        public View parent;public boolean attached=true;public int visibility=VISIBLE,windowVisibility=VISIBLE;public float alpha=1f;
        public android.content.Context context;public ViewTreeObserver tree=new ViewTreeObserver();
        final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
        public Object getWindowToken(){return attached?this:null;}
        public boolean isShown(){return visibility==VISIBLE&&(parent==null||parent.isShown());}
        public int getWindowVisibility(){return windowVisibility;}public float getAlpha(){return alpha;}
        public android.content.Context getContext(){return context;}public ViewTreeObserver getViewTreeObserver(){return tree;}
        public boolean post(Runnable r){return handler.post(r);}public boolean postDelayed(Runnable r,long ms){return handler.postDelayed(r,ms);}
        public void removeCallbacks(Runnable r){handler.removeCallbacks(r);}
    }''',
    'android.view.ViewTreeObserver': '''public class ViewTreeObserver {
        public interface OnWindowVisibilityChangeListener {void onWindowVisibilityChanged(int value);}
        public java.util.Set<OnWindowVisibilityChangeListener> listeners=new java.util.HashSet<>();
        public boolean alive=true;public boolean isAlive(){return alive;}
        public void addOnWindowVisibilityChangeListener(OnWindowVisibilityChangeListener l){listeners.add(l);}
        public void removeOnWindowVisibilityChangeListener(OnWindowVisibilityChangeListener l){listeners.remove(l);}
        public void changed(){for(OnWindowVisibilityChangeListener l:new java.util.ArrayList<>(listeners))l.onWindowVisibilityChanged(0);}
    }''',
    'android.view.Choreographer': '''public class Choreographer {
        public interface FrameCallback {void doFrame(long time);}
        static final Choreographer INSTANCE=new Choreographer();
        public static java.util.List<FrameCallback> frames=new java.util.ArrayList<>();
        public static Choreographer getInstance(){return INSTANCE;}
        public void postFrameCallback(FrameCallback c){frames.add(c);}
        public static void frame(){java.util.List<FrameCallback> pending=new java.util.ArrayList<>(frames);frames.clear();for(FrameCallback c:pending)c.doFrame(0);android.os.Handler.flush();}
    }''',
    'android.animation.Animator': '''public class Animator {
        public java.util.List<AnimatorListenerAdapter> listeners=new java.util.ArrayList<>();
        public void addListener(AnimatorListenerAdapter l){listeners.add(l);}
        public void end(){for(AnimatorListenerAdapter l:listeners)l.onAnimationEnd(this);}
        public void cancel(){for(AnimatorListenerAdapter l:listeners)l.onAnimationCancel(this);}
    }''',
    'android.animation.AnimatorListenerAdapter': 'public class AnimatorListenerAdapter {public void onAnimationCancel(Animator a){}public void onAnimationEnd(Animator a){}}',
    'android.util.Log': 'public class Log {public static int i(String tag,String text){return 0;}}',
    'de.robv.android.xposed.XC_MethodHook': '''public class XC_MethodHook {
        public static class MethodHookParam {public Object thisObject;public Object[] args;public boolean done;public void setResult(Object o){done=true;}}
        protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
    }''',
    'de.robv.android.xposed.XposedBridge': '''public class XposedBridge {
        static final java.util.Map<java.lang.reflect.Method,XC_MethodHook> hooks=new java.util.HashMap<>();
        public static void hookMethod(java.lang.reflect.Method m,XC_MethodHook h){hooks.put(m,h);}
        public static void fire(Object o,String name,Class<?>[] types,Object... args)throws Throwable {
            java.lang.reflect.Method m=o.getClass().getMethod(name,types);XC_MethodHook h=hooks.get(m);
            XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=o;p.args=args;
            if(h!=null)h.beforeHookedMethod(p);if(!p.done)m.invoke(o,args);if(h!=null)h.afterHookedMethod(p);
        }
    }''',
    'com.android.launcher3.statemanager.BaseState': 'public class BaseState {}',
    'com.android.launcher3.statemanager.StateManager': '''public class StateManager {
        public boolean transitioning;public boolean isInTransition(){return transitioning;}
        public void onStateTransitionEnd(BaseState state){transitioning=false;}
    }''',
    'com.android.quickstep.views.RecentsView': '''public class RecentsView {
        public boolean gesture;public boolean isGestureActive(){return gesture;}public void onGestureAnimationEnd(){gesture=false;}
    }''',
    'com.android.launcher3.taskbar.PerDisplayTaskbarResource': '''public class PerDisplayTaskbarResource {
        public boolean isExternalDisplay,isDestroyed;public Object taskbar=new Object();
    }''',
    'com.android.launcher3.taskbar.TaskbarManagerImpl': '''public class TaskbarManagerImpl {
        public PerDisplayTaskbarResource mPrimaryResource=new PerDisplayTaskbarResource();public int rebuilt;
        public void recreateTaskbarForDisplay(PerDisplayTaskbarResource r,int mode,String caller){rebuilt++;}
    }''',
    'dev.pixelmotion.a10.recents.OverviewDock': '''class OverviewDock {
        static Launcher current=new Launcher();static Object launcher(){return current;}
        public static class Launcher extends android.content.Context {
            public com.android.launcher3.statemanager.StateManager manager=new com.android.launcher3.statemanager.StateManager();
            public com.android.quickstep.views.RecentsView overview=new com.android.quickstep.views.RecentsView();
            public android.view.View layer=new android.view.View();
            public Launcher(){layer.context=this;}
            public Object getStateManager(){return manager;}public Object getOverviewPanel(){return overview;}
            public android.view.View getDragLayer(){return layer;}
        }
    }''',
    'dev.pixelmotion.a10.recents.RecentsMotion': 'class RecentsMotion {static final boolean TRACE=false;static void log(String text){throw new AssertionError(text);}}',
    'dev.pixelmotion.a10.recents.DockSuggestions': '''class DockSuggestions {
        interface SnapshotCallback {void onSnapshot(java.util.List<Object> items);}
        static int requests;static SnapshotCallback pending;
        static void requestSelectedSnapshot(android.content.Context c,Object owner,int slots,SnapshotCallback callback){requests++;pending=callback;}
        static void deliver(){SnapshotCallback callback=pending;pending=null;callback.onSnapshot(java.util.Arrays.asList(new Object()));}
    }''',
}

# Compile the production maintenance block unchanged inside a small View host.
# The full application build separately checks its real Panel integration.
panel = (source / 'RecentsDockHost.java').read_text(encoding='utf8')
block = panel[panel.index('        boolean canPollSelection()'):panel.index('        View newIcon(')]
finish_start = panel.index('        void iconEntranceFinished()')
finish_end = panel.index('\n        }', finish_start) + len('\n        }')
block += panel[finish_start:finish_end]
fixtures['dev.pixelmotion.a10.recents.PollHost'] = '''import java.util.List;class PollHost extends android.view.View {
    static class Entrance {boolean running;void reset(){running=false;}boolean active(){return running;}}final Entrance iconEntrance=new Entrance();
    boolean disposed,settled,routedTouch,pendingRefresh,selectionPollScheduled,selectionPolled,busy,returningHome,taskLaunchAnimating;
    VisibleWork selectionVisibility;Object container=new Object();int binds,refreshes;
    static class Metrics {int slots=4;}Metrics metrics=new Metrics();
    final Runnable suggestionsChanged=()->{refreshes++;pendingRefresh=false;};
    PollHost(android.content.Context c){context=c;selectionVisibility=new VisibleWork(c,this::selectionVisibilityChanged);}
    boolean launchBusy(){return busy;}void refresh(List<Object> values){binds++;pendingRefresh=false;}
    void error(String op,Throwable t){throw new AssertionError(t);}
''' + block + '\n}'

with tempfile.TemporaryDirectory() as directory:
    output = Path(directory)
    paths = []
    for name, body in fixtures.items():
        path = output / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package ' + name.rsplit('.', 1)[0] + ';\n' + body, encoding='utf8')
        paths.append(path)
    subprocess.run([java, '-jar', tools/'ecj.jar', '-8', '-proc:none', '-nowarn', '-d', output,
                    *paths, source/'VisibleWork.java', source/'Reflect.java', source/'ExitTaskbarDeferral.java',
                    here/'IdleWorkTest.java'], check=True)
    subprocess.run([java, '-cp', output, 'dev.pixelmotion.a10.recents.IdleWorkTest'], check=True)
