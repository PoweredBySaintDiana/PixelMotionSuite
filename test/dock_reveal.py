"""Run real app-entry callbacks and reveal tails against controllable native clocks."""
from pathlib import Path
import subprocess
import sys
import tempfile

here = Path(__file__).resolve().parent
tools = Path(sys.argv[1]).resolve()
java = next((tools/'jre').rglob('java.exe'))
source = here.parent/'pixel-suite/src/dev/pixelmotion/a10/recents'
fixtures = {
    'android.view.ViewParent': 'public interface ViewParent {}',
    'android.view.View': '''public class View implements ViewParent {
        public static final int VISIBLE=0;public boolean attached=true;public ViewParent parent=new ViewParent(){};
        public Object getWindowToken(){return attached?this:null;}public ViewParent getParent(){return parent;}
        public void setAlpha(float value){}public void setVisibility(int value){}
    }''',
    'android.view.animation.LinearInterpolator': 'public class LinearInterpolator {}',
    'android.view.animation.Interpolator': 'public interface Interpolator {float getInterpolation(float input);}',
    'android.util.Log': 'public class Log {public static int i(String tag,String text){return 0;}}',
    'android.animation.Animator': '''public class Animator {
        public interface AnimatorListener {void onAnimationStart(Animator a);void onAnimationEnd(Animator a);void onAnimationCancel(Animator a);void onAnimationRepeat(Animator a);}
        public java.util.List<AnimatorListener> listeners=new java.util.ArrayList<>();
        public void addListener(AnimatorListener l){listeners.add(l);}public void removeListener(AnimatorListener l){listeners.remove(l);}
        public void removeAllListeners(){listeners.clear();}
    }''',
    'android.animation.AnimatorListenerAdapter': '''public class AnimatorListenerAdapter implements Animator.AnimatorListener {
        public void onAnimationStart(Animator a){}public void onAnimationEnd(Animator a){}
        public void onAnimationCancel(Animator a){}public void onAnimationRepeat(Animator a){}
    }''',
    'android.animation.ValueAnimator': '''public class ValueAnimator extends Animator {
        public interface AnimatorUpdateListener{void onAnimationUpdate(ValueAnimator a);}
        public static java.util.List<ValueAnimator> starts=new java.util.ArrayList<>();
        java.util.List<AnimatorUpdateListener> updates=new java.util.ArrayList<>();long duration=300,time;float from,to=1;
        public static ValueAnimator ofFloat(float... values){ValueAnimator a=new ValueAnimator();a.from=values[0];a.to=values[values.length-1];return a;}
        public ValueAnimator setDuration(long ms){duration=ms;return this;}public long getDuration(){return duration;}public long getCurrentPlayTime(){return time;}
        public Object interpolator;public Object getAnimatedValue(){return from+(to-from)*time/(float)duration;}public void setInterpolator(Object i){interpolator=i;}
        public void addUpdateListener(AnimatorUpdateListener l){updates.add(l);}public void removeUpdateListener(AnimatorUpdateListener l){updates.remove(l);}
        public void removeAllUpdateListeners(){updates.clear();}
        public void start(){starts.add(this);for(AnimatorListener l:new java.util.ArrayList<>(listeners))l.onAnimationStart(this);sample(0);}
        public void sample(long ms){time=ms;for(AnimatorUpdateListener l:new java.util.ArrayList<>(updates))l.onAnimationUpdate(this);}
        public void cancel(){for(AnimatorListener l:new java.util.ArrayList<>(listeners))l.onAnimationCancel(this);for(AnimatorListener l:new java.util.ArrayList<>(listeners))l.onAnimationEnd(this);}
        public void end(){sample(duration);for(AnimatorListener l:new java.util.ArrayList<>(listeners))l.onAnimationEnd(this);}
    }''',
    'de.robv.android.xposed.XC_MethodHook': '''public class XC_MethodHook {
        public static class MethodHookParam {public Object thisObject;public Object[] args;public Object getResult(){return null;}public boolean hasThrowable(){return false;}
            public Object getObjectExtra(String key){return null;}public void setObjectExtra(String key,Object value){}}
        protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
    }''',
    'de.robv.android.xposed.XposedBridge': 'public class XposedBridge {public static void hookMethod(java.lang.reflect.Method m,XC_MethodHook h){}}',
    'dev.pixelsuite.FeatureConfig': 'public class FeatureConfig {public static final String RECENTS_SHELF="shelf";public static boolean enabled(String key,boolean value){return value;}}',
    'dev.pixelmotion.a10.recents.TaskShelf': 'class TaskShelf {static void handToEntry(Object owner){}}',
    'dev.pixelmotion.a10.recents.RecentsMotion': 'class RecentsMotion {static final boolean TRACE=false;}',
    'dev.pixelmotion.a10.recents.DockAppBubble': 'class DockAppBubble {static void cancel(){}}',
}

host = (source/'RecentsDockHost.java').read_text(encoding='utf8')
def block(signature):
    start = host.index(signature)
    brace = host.index('{', start)
    level = 1
    end = brace + 1
    while level:
        level += (host[end] == '{') - (host[end] == '}')
        end += 1
    return host[start:end]

fixtures['dev.pixelmotion.a10.recents.RecentsDockHost'] = '''
import android.view.View;import java.lang.ref.WeakReference;import java.lang.reflect.Field;import java.lang.reflect.Method;import java.util.WeakHashMap;
final class RecentsDockHost {
    static Panel active;private static final WeakHashMap<Object,RecentsReveal> REVEALS=new WeakHashMap<>();
    private static final Field appRecentsView,appDisplacement,gestureState,likelyNewTask,paused;
    private static final Method gestureEndTarget;
    static {
        try {
            Class<?> handler=DockRevealTest.Handler.class;
            appRecentsView=Reflect.field(handler,"mRecentsView");
            appDisplacement=Reflect.field(handler,"mCurrentDisplacement");
            gestureState=Reflect.field(handler,"mGestureState");
            likelyNewTask=Reflect.field(handler,"mIsLikelyToStartNewTask");
            paused=Reflect.field(handler,"mHasMotionEverBeenPaused");
            gestureEndTarget=Reflect.method(gestureState.getType(),"getEndTarget");
        } catch(ReflectiveOperationException error){throw new ExceptionInInitializerError(error);}
    }
    static int obtains;
    static Panel current(View view){return active!=null&&active.recents.get()==view?active:null;}
    static Panel obtain(View view){obtains++;if(current(view)==null)active=new Panel(view);return active;}
    static void removeIfCurrent(View view,Panel panel){if(current(view)==panel)active=null;}
    static void log(String value){}static void error(String op,Throwable failed){throw new AssertionError(op,failed);}
    static Object get(Object object,String name)throws Throwable{return Reflect.get(object,name);}
    static Object call(Object object,String name)throws Throwable{return Reflect.call(object,name);}
    static float clamp(float v){return Math.max(0,Math.min(1,v));}
    static void commit(Object handler){finishOverviewEntry(active,handler);}
    static final class StateTrack {String name;boolean nativeActive(Panel p){return false;}}
    static final class Panel extends View {
        static final class Entrance {void reset(){}void cancelPendingRelease(){}}final Entrance iconEntrance=new Entrance();
        int iconReleases,captures;void releaseIconEntrance(){iconReleases++;}void captureIconRelease(){captures++;}
        final WeakReference<View> recents;WeakReference<Object> owner=new WeakReference<>(null),committedOwner=new WeakReference<>(null);
        float shelf=500,revealOffset=500,homeFingerY,cancelShift=Float.NaN,cancelVisible;
        int generation,progressWrites;boolean entryMotionFinished,entryCommitted,entryHoldForFinger,settled,awaitingHomeSpring,returningHome,taskLaunchAnimating,busy,landscape;
        StateTrack stateTrack;Object windowHandoff;
        Panel(View view){recents=new WeakReference<>(view);}
        boolean launchBusy(){return busy;}boolean entryLandscape(){return landscape;}
        void stopSelectionPoll(){}void setInteractive(boolean value){}void refresh(){}
        void clearStateAnimation(){DockRevealTail.cancel(this);stateTrack=null;}
        void setRevealOffset(float y){revealOffset=y;}void setProgress(float value){progressWrites++;setRevealOffset(shelf*(1-clamp(value)));}
    }
''' + '\n'.join(block(name) for name in (
    '    static void onProgress(', '    static void onAppFingerReleased(', '    static void onAppFingerReleaseStart(', '    static void onAppFingerProgress(', '    private static void followAppFinger(',
    '    private static boolean hasRecentsIntent(', '    private static boolean endsInRecents(', '    private static void finishOverviewEntry(',
    '    private static void stopReveal(', '    private static final class RecentsReveal {')) + '\n}'

with tempfile.TemporaryDirectory() as directory:
    output = Path(directory)
    paths = []
    for name, body in fixtures.items():
        path = output/(name.replace('.', '/')+'.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package '+name.rsplit('.', 1)[0]+';\n'+body, encoding='utf8')
        paths.append(path)
    subprocess.run([java, '-jar', tools/'ecj.jar', '-8', '-proc:none', '-nowarn', '-d', output,
                    *paths, source/'Reflect.java', source/'DockEntryCurve.java', source/'CardEntryPhase.java', source/'DockRevealTail.java', here/'DockRevealTest.java'], check=True)
    subprocess.run([java, '-cp', output, 'dev.pixelmotion.a10.recents.DockRevealTest'], check=True)
