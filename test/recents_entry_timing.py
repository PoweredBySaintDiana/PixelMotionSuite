"""Exercise actual timing hooks across native caller overwrites and nested scopes."""
from pathlib import Path
import subprocess
import sys
import tempfile

here = Path(__file__).resolve().parent
tools = Path(sys.argv[1]).resolve()
java = next((tools/'jre').rglob('java.exe'))
source = here.parent/'pixel-suite/src/dev/pixelmotion/a10/recents'
fixtures = {
    'android.animation.Animator': '''public class Animator {
        public long duration=300,played=-1;public Object curve=new Object();
        public Animator setDuration(long v){duration=v;return this;}public long getDuration(){return duration;}
    }''',
    'android.animation.AnimatorSet': '''public class AnimatorSet extends Animator {
        public final java.util.ArrayList<Animator> children=new java.util.ArrayList<>();
        public java.util.ArrayList<Animator> getChildAnimations(){return children;}
        public AnimatorSet setDuration(long v){super.setDuration(v);for(Animator a:children)a.setDuration(v);return this;}
        public void start(){played=children.isEmpty()?duration:children.get(0).duration;}
    }''',
    'android.animation.ValueAnimator': '''public class ValueAnimator extends Animator {
        public boolean retimed;public ValueAnimator setDuration(long v){super.setDuration(v);return this;}public void start(){played=duration;}
    }''',
    'android.graphics.PointF': 'public class PointF {}',
    'android.view.animation.Interpolator': 'public interface Interpolator {float getInterpolation(float input);}',
    'android.view.View': '''public class View {
        private final ViewPropertyAnimator animator=new ViewPropertyAnimator();
        public ViewPropertyAnimator animate(){return animator;}
    }''',
    'android.view.ViewPropertyAnimator': '''public class ViewPropertyAnimator {
        public long duration;public ViewPropertyAnimator setDuration(long v){duration=v;return this;}
    }''',
    'de.robv.android.xposed.XC_MethodHook': '''public class XC_MethodHook {
        public static class MethodHookParam {
            public Object thisObject;public Object[] args;private Object result;
            public Object getResult(){return result;}public void setResult(Object v){result=v;}public boolean hasThrowable(){return false;}
            private final java.util.Map<String,Object> extra=new java.util.HashMap<>();
            public void setObjectExtra(String k,Object v){extra.put(k,v);}public Object getObjectExtra(String k){return extra.get(k);}
        }
        protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}
        protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
    }''',
    'de.robv.android.xposed.XposedBridge': '''public class XposedBridge {
        public static final java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
        public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}public static void log(String s){}
        public interface Body {void run(XC_MethodHook.MethodHookParam p)throws Throwable;}
        public static void call(Class<?> c,String n,Class<?>[] types,Object owner,Object[] args,Body body)throws Throwable {
            XC_MethodHook hook=hooks.get(c.getDeclaredMethod(n,types));
            if(hook==null)throw new AssertionError("Missing hook: "+c+"."+n);
            XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=owner;p.args=args;
            hook.beforeHookedMethod(p);try{body.run(p);}finally{hook.afterHookedMethod(p);}
        }
    }''',
    'dev.pixelsuite.FeatureConfig': '''public class FeatureConfig {
        public static final String RECENTS_DOCK="dock";public static boolean active=true;
        public static boolean enabled(String key,boolean fallback){return active;}
    }''',
    'dev.pixelmotion.a10.recents.RecentsMotion': 'class RecentsMotion {static final boolean TRACE=false;}',
    'dev.pixelmotion.a10.recents.DockRevealTail': 'class DockRevealTail {static void retimeCard(android.animation.ValueAnimator a){a.retimed=true;}}',
    'com.android.quickstep.GestureState': '''public class GestureState {
        public enum GestureEndTarget{RECENTS,HOME,LAST_TASK,NEW_TASK,ALL_APPS}
        public GestureEndTarget target;public GestureEndTarget getEndTarget(){return target;}
    }''',
    'com.android.quickstep.AbsSwipeUpHandler': '''public class AbsSwipeUpHandler {
        public android.view.View mRecentsView=new android.view.View();
        public GestureState mGestureState=new GestureState();public boolean mIsLikelyToStartNewTask,mHasMotionEverBeenPaused;
        public void animateGestureEnd(float a,float b,long ms,android.view.animation.Interpolator i,GestureState.GestureEndTarget t,android.graphics.PointF v){}
        public void maybeUpdateRecentsAttachedState(boolean a,boolean b,boolean c){}
    }''',
    'com.android.quickstep.BaseContainerInterface': '''public class BaseContainerInterface {
        public interface AnimationFactory {default void setRecentsAttachedToAppWindow(boolean a,boolean b,boolean c){}}
    }''',
    'com.android.launcher3.statemanager.BaseState': 'public class BaseState {}',
    'com.android.launcher3.LauncherState': '''public class LauncherState extends com.android.launcher3.statemanager.BaseState {
        public static final LauncherState OVERVIEW=new OverviewState(),NORMAL=new LauncherState();
        public static final LauncherState HINT_STATE=new LauncherState(),HINT_STATE_TWO_BUTTON=new LauncherState(),ALL_APPS=new LauncherState();
        public static class OverviewState extends LauncherState{}
    }''',
    'com.android.launcher3.states.StateAnimationConfig': '''public class StateAnimationConfig {
        public long duration=80;public final android.view.animation.Interpolator[] mInterpolators=new android.view.animation.Interpolator[21];
    }''',
    'com.android.quickstep.util.RecentsAtomicAnimationFactory': '''public class RecentsAtomicAnimationFactory {
        public Object container;
        public void prepareForAtomicAnimation(com.android.launcher3.statemanager.BaseState a,com.android.launcher3.statemanager.BaseState b,
                com.android.launcher3.states.StateAnimationConfig c){}
    }''',
    'com.android.launcher3.statemanager.StateManager': '''public class StateManager {
        public Object mContainer;
        public android.animation.Animator createStateElementAnimation(int index,float[] values){return null;}
        public android.animation.AnimatorSet createAtomicAnimation(BaseState a,BaseState b,com.android.launcher3.states.StateAnimationConfig c){return null;}
    }''',
    'com.android.launcher3.uioverrides.touchcontrollers.NoButtonNavbarToOverviewTouchController': '''public class NoButtonNavbarToOverviewTouchController {
        public boolean mStartedOverview=true,mReachedOverview=true;
        public Object mCurrentAnimation=new Object();
        public android.view.View mRecentsView=new android.view.View();public Pause mMotionPauseDetector=new Pause();
        public static class Pause {public boolean paused=true;public boolean isPaused(){return paused;}}
        public void onDragEnd(float v){}
        public static void a(NoButtonNavbarToOverviewTouchController controller){}
    }''',
}
with tempfile.TemporaryDirectory() as directory:
    output = Path(directory)
    paths = []
    for name, body in fixtures.items():
        path = output/(name.replace('.', '/')+'.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package '+name.rsplit('.', 1)[0]+';\n'+body, encoding='utf8')
        paths.append(path)
    subprocess.run([java, '-jar', tools/'ecj.jar', '-8', '-proc:none', '-nowarn', '-d', output,
                    *paths, source/'Reflect.java', source/'CardEntryPhase.java', source/'RecentsEntryTiming.java', here/'RecentsEntryTimingTest.java'], check=True)
    subprocess.run([java, '-cp', output, 'dev.pixelmotion.a10.recents.RecentsEntryTimingTest'], check=True)
