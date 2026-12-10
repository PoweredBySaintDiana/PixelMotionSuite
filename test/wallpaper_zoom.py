from pathlib import Path
import subprocess
import sys
import tempfile

project = Path(__file__).resolve().parents[1]
tools = Path(sys.argv[1]).resolve()
java = next((tools / 'jre').rglob('java.exe'))
fixtures = {
    'android.os.IBinder': 'public interface IBinder {}',
    'android.content.Context': 'public class Context {}',
    'android.app.Activity': 'public class Activity extends android.content.Context {public android.view.Window getWindow(){return new android.view.Window();}}',
    'android.view.Window': 'public class Window {public android.view.View getDecorView(){return new android.view.View();}}',
    'android.view.View': 'public class View {public android.os.IBinder getWindowToken(){return null;}}',
    'android.view.SurfaceControl': 'public class SurfaceControl {}',
    'android.graphics.Rect': 'public class Rect {}',
    'android.graphics.RectF': 'public class RectF {}',
    'android.util.FloatProperty': '''public abstract class FloatProperty<T> {
        public FloatProperty(String name){}public abstract Float get(T target);public abstract void setValue(T target,float value);
    }''',
    'android.view.animation.AccelerateDecelerateInterpolator': '''public class AccelerateDecelerateInterpolator {
        public float getInterpolation(float f){return (float)(Math.cos((f+1)*Math.PI)/2)+.5f;}
    }''',
    'android.animation.AnimatorListenerAdapter': '''public class AnimatorListenerAdapter {
        public void onAnimationStart(Animator a){}public void onAnimationEnd(Animator a){}public void onAnimationCancel(Animator a){}
    }''',
    'android.animation.Animator': '''public class Animator {
        public boolean started;public long duration=300,delay;
        public java.util.List<AnimatorListenerAdapter> listeners=new java.util.ArrayList<>();
        public boolean isStarted(){return started;}public long getDuration(){return duration;}
        public void setStartDelay(long value){delay=value;}public long getStartDelay(){return delay;}
        public void addListener(AnimatorListenerAdapter listener){listeners.add(listener);}
        public void start(){started=true;for(AnimatorListenerAdapter l:listeners)l.onAnimationStart(this);}
        public void cancel(){if(!started)return;for(AnimatorListenerAdapter l:listeners)l.onAnimationCancel(this);end();}
        public void end(){started=false;for(AnimatorListenerAdapter l:listeners)l.onAnimationEnd(this);}
    }''',
    'android.animation.AnimatorSet': '''public class AnimatorSet extends Animator {
        public java.util.ArrayList<Animator> children=new java.util.ArrayList<>();
        public java.util.ArrayList<Animator> getChildAnimations(){return new java.util.ArrayList<>(children);}
        public void play(Animator animation){children.add(animation);}
        public void start(){super.start();for(Animator a:children)a.start();}
        public void cancel(){for(Animator a:children)a.cancel();super.cancel();}
    }''',
    'android.animation.ValueAnimator': '''public class ValueAnimator extends Animator {
        public interface AnimatorUpdateListener {void onAnimationUpdate(ValueAnimator value);}
        public void addUpdateListener(AnimatorUpdateListener listener){}
    }''',
    'android.animation.ObjectAnimator': '''public class ObjectAnimator extends ValueAnimator {
        public Object target;public android.util.FloatProperty property;public float from,to;
        public android.view.animation.AccelerateDecelerateInterpolator curve;
        public static ObjectAnimator ofFloat(Object target,android.util.FloatProperty property,float...values){
            ObjectAnimator a=new ObjectAnimator();a.target=target;a.property=property;a.to=values[0];return a;}
        public ObjectAnimator setDuration(long value){duration=value;return this;}
        public void setInterpolator(android.view.animation.AccelerateDecelerateInterpolator curve){this.curve=curve;}
        public void start(){from=(Float)property.get(target);super.start();sample(0);}
        public void sample(long time){if(!started)return;float f=Math.min(1,time/(float)duration);
            property.setValue(target,from+(to-from)*curve.getInterpolation(f));if(time>=duration)end();}
    }''',
    'android.app.WallpaperManager': '''public class WallpaperManager {
        public float last=-1; public int calls;
        public void setWallpaperZoomOut(android.os.IBinder token,float value){last=value;calls++;}
        public void submit(float value)throws Throwable {de.robv.android.xposed.XposedBridge.call(
            getClass().getMethod("setWallpaperZoomOut",android.os.IBinder.class,float.class),this,null,value);}
    }''',
    'dev.pixelsuite.FeatureConfig': '''public class FeatureConfig {
        public static final String MOTION_WALLPAPER="motion_wallpaper_zoom";
        public static boolean on=true; public static boolean enabled(String key,boolean fallback){return on;}
    }''',
    'dev.pixelmotion.a11.motion.Motion': '''class Motion {
        static boolean onUiThread(){return true;}
        static Class<?> load(String n,ClassLoader l)throws ClassNotFoundException{return l.loadClass(n);}
        static java.lang.reflect.Method method(Class<?> c,String n,Class<?>...a)throws NoSuchMethodException{return c.getDeclaredMethod(n,a);}
        static java.lang.reflect.Field field(Class<?> c,String n)throws NoSuchFieldException {
            java.lang.reflect.Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}
        static void log(String s){}
    }''',
    'de.robv.android.xposed.XC_MethodHook': '''public class XC_MethodHook {
        public static class MethodHookParam {
            public Object thisObject;public Object[] args;
            public boolean hasThrowable(){return false;}
            public Object result;public Object getResult(){return result;}public void setResult(Object value){result=value;}
            private final java.util.Map<String,Object> extras=new java.util.HashMap<>();
            public void setObjectExtra(String k,Object v){extras.put(k,v);}
            public Object getObjectExtra(String k){return extras.get(k);}
        }
        protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}
        protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
    }''',
    'de.robv.android.xposed.XposedBridge': '''public class XposedBridge {
        public static Object last;
        public static final java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
        public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}
        public static Object call(java.lang.reflect.Method m,Object target,Object...args)throws Throwable {
            XC_MethodHook h=hooks.get(m);XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();
            p.thisObject=target;p.args=args;if(h!=null)h.beforeHookedMethod(p);
            try {m.setAccessible(true);p.result=m.invoke(target,p.args);return p.result;}
            catch(java.lang.reflect.InvocationTargetException e){throw e.getCause();}
            finally {if(h!=null)h.afterHookedMethod(p);last=p.result;}
        }
    }''',
    'com.android.launcher3.Launcher': 'public class Launcher extends android.app.Activity {public void onDestroy(){}public void onResume(){}}',
    'dev.pixelmotion.a11.motion.OpeningIconSource': '''class OpeningIconSource {
        static OpeningIconSource load(ClassLoader loader){return new OpeningIconSource();}
        boolean matches(android.view.View v,android.graphics.Rect r,android.graphics.RectF f){return v!=null;}
    }''',
    'com.android.launcher3.QuickstepTransitionManager': '''public class QuickstepTransitionManager {
        public com.android.launcher3.Launcher mLauncher=new com.android.launcher3.Launcher();
    }''',
    'com.android.launcher3.QuickstepTransitionManager$7': '''public class QuickstepTransitionManager$7 implements android.animation.ValueAnimator.AnimatorUpdateListener {
        public QuickstepTransitionManager this$0=new QuickstepTransitionManager();
        public android.view.View val$v=new android.view.View();
        public android.graphics.Rect val$windowTargetBounds=new android.graphics.Rect(),val$crop=new android.graphics.Rect();
        public android.graphics.RectF val$launcherIconBounds=new android.graphics.RectF();
        public android.view.SurfaceControl val$scrimLayer=new android.view.SurfaceControl();
        public static class FloatProp {public float value=100;}
        public FloatProp mBlurRadius=new FloatProp();public float submittedBlur;
        public boolean fail;public com.android.quickstep.util.SurfaceTransaction transaction=new com.android.quickstep.util.SurfaceTransaction();
        public void onAnimationUpdate(android.animation.ValueAnimator a){}
        public void onUpdate(float fraction,boolean initial)throws Throwable {
            transaction.surface(val$scrimLayer);submittedBlur=mBlurRadius.value;if(fail)throw new IllegalStateException("cancelled");
        }
        public void frame()throws Throwable {de.robv.android.xposed.XposedBridge.call(
            getClass().getMethod("onUpdate",float.class,boolean.class),this,.5f,false);}
    }''',
    'com.android.launcher3.LauncherAnimationRunner$AnimationResult': '''public class LauncherAnimationRunner$AnimationResult {
        public boolean mInitialized,mFinished;
        public void setAnimation(android.animation.AnimatorSet a,android.content.Context c,Runnable r,boolean b){}
    }''',
    'com.android.launcher3.util.MultiPropertyFactory': 'public class MultiPropertyFactory {public static class MultiProperty {public float mValue;}}',
    'com.android.quickstep.util.SurfaceTransaction': '''public class SurfaceTransaction {
        public SurfaceProperties last;
        public static class SurfaceProperties {
            public android.graphics.Rect crop;
            public SurfaceProperties setWindowCrop(android.graphics.Rect value){crop=value;return this;}
        }
        public SurfaceProperties forSurface(android.view.SurfaceControl surface){return last=new SurfaceProperties();}
        public SurfaceProperties surface(android.view.SurfaceControl surface)throws Throwable {
            return (SurfaceProperties)de.robv.android.xposed.XposedBridge.call(
                getClass().getMethod("forSurface",android.view.SurfaceControl.class),this,surface);}
    }''',
    'com.android.quickstep.util.BaseDepthControllerImpl': '''public class BaseDepthControllerImpl {
        public Object mContainer=new com.android.launcher3.Launcher();
        public android.app.WallpaperManager mWallpaperManager=new android.app.WallpaperManager();
        public com.android.launcher3.util.MultiPropertyFactory.MultiProperty stateDepth=new com.android.launcher3.util.MultiPropertyFactory.MultiProperty();
        public float requested;public int blurCalls;public boolean fail;
        public BaseDepthControllerImpl nested;
        private void applyDepthAndBlur(SurfaceTransaction t,boolean a,boolean b)throws Throwable {
            if(nested!=null)nested.drive();if(fail)throw new IllegalStateException("cancelled");
            mWallpaperManager.submit(requested);blurCalls++;
        }
        public void drive()throws Throwable {de.robv.android.xposed.XposedBridge.call(
            getClass().getDeclaredMethod("applyDepthAndBlur",SurfaceTransaction.class,boolean.class,boolean.class),this,null,false,true);}
    }''',

}
with tempfile.TemporaryDirectory() as folder:
    root = Path(folder)
    paths = []
    for name, body in fixtures.items():
        path = root / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package ' + name.rsplit('.', 1)[0] + ';\n' + body, encoding='utf-8')
        paths.append(path)
    subprocess.run([java, '-jar', tools/'ecj.jar', '-8', '-proc:none', '-nowarn', '-d', root,
                    *paths, project/'pixel-suite/src/dev/pixelmotion/a11/motion/WallpaperZoom.java',
                    project/'pixel-suite/src/dev/pixelmotion/a11/motion/WallpaperOpening.java',
                    project/'test/WallpaperZoomTest.java', project/'test/WallpaperOpeningTest.java'], check=True)
    for mode in ('enabled', 'disabled'):
        subprocess.run([java, '-cp', root, 'dev.pixelmotion.a11.motion.WallpaperZoomTest', mode], check=True)
    subprocess.run([java, '-cp', root, 'dev.pixelmotion.a11.motion.WallpaperOpeningTest'], check=True)
