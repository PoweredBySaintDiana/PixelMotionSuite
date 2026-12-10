from pathlib import Path
import subprocess
import sys
import tempfile

here = Path(__file__).resolve().parent
tools = Path(sys.argv[1]).resolve()
java = next((tools / 'jre').rglob('java.exe'))
motion = here.parent / 'pixel-suite/src/dev/pixelmotion/a11/motion'
sources = [motion / name for name in ('OpeningIconSource.java', 'OpeningContent.java', 'MotionCurve.java', 'OpeningTiming.java')]
sources.append(here.parent/'pixel-suite/src/dev/pixelsuite/FeatureConfig.java')
fixtures = {
    'android.view.animation.Interpolator': 'public interface Interpolator {float getInterpolation(float fraction);}',
    'android.graphics.Rect': 'public class Rect {public int left,top,right,bottom;public Rect(int width,int height){right=width;bottom=height;}public boolean isEmpty(){return width()<=0||height()<=0;}public int width(){return right-left;}public int height(){return bottom-top;}}',
    'android.graphics.RectF': 'public class RectF {public float width(){return 96;}public float height(){return 96;}public boolean isEmpty(){return false;}}',
    'android.view.ViewParent': 'public interface ViewParent {ViewParent getParent();}',
    'android.view.WindowInsets': 'public class WindowInsets {public int getStableInsetBottom(){return 80;}}',
    'android.view.View': 'public class View implements ViewParent {public View parent; public boolean attached=true;public int width=1080,height=2400;public View getParent(){return parent;}public View getRootView(){return parent==null?this:parent.getRootView();}public Object getWindowToken(){return attached?this:null;}public WindowInsets getRootWindowInsets(){return new WindowInsets();}public int getWidth(){return width;}public int getHeight(){return height;}}',
    'android.content.res.Resources': 'public class Resources {}',
    'android.util.Log': 'public class Log {public static int i(String t,String m){return 0;}public static int w(String t,String m,Throwable e){return 0;}}',
    'de.robv.android.xposed.XSharedPreferences': '''public class XSharedPreferences {
        public static final java.util.Map<String,Object> saved=new java.util.HashMap<>();
        public static int reads;
        public XSharedPreferences(String pkg,String file){}public java.util.Map<String,?> getAll(){reads++;return saved;}
    }''',
    'de.robv.android.xposed.XC_MethodHook': '''public class XC_MethodHook {
        public static class MethodHookParam {public Object thisObject;public Object[] args;public boolean error;public boolean hasThrowable(){return error;}}
        protected void afterHookedMethod(MethodHookParam p)throws Throwable{}
    }''',
    'de.robv.android.xposed.XposedBridge': '''public class XposedBridge {
        public static java.lang.reflect.Member member;public static XC_MethodHook hook;
        public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){member=m;hook=h;}
        public static void constructed(Object object,Object[] args,boolean error)throws Throwable {
            if(hook==null)return;XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();
            p.thisObject=object;p.args=args;p.error=error;hook.afterHookedMethod(p);
        }
    }''',
    'com.android.launcher3.remoteanimations.AnimOpenProperties': '''public class AnimOpenProperties {
        public int cropWidthStart=108,cropHeightStart=108,cropCenterXStart=540,cropCenterYStart=1200;
        public int cropWidthEnd=1080,cropHeightEnd=2400,cropCenterXEnd=540,cropCenterYEnd=1200;
        public float dX=17,dY=23,initialAppIconScale=1,finalAppIconScale=11,iconAlphaStart=1;
        public AnimOpenProperties(android.content.res.Resources r,android.graphics.Rect t,android.graphics.RectF s,android.view.View icon,
                int dx,int dy,boolean splash,boolean themed){}
    }''',
    'dev.pixelmotion.a11.motion.Motion': '''class Motion {
        static final boolean TRACE=false;static boolean ui=true;
        static boolean onUiThread(){return ui;}
        static void log(String message){throw new AssertionError(message);}
        static Class<?> load(String n,ClassLoader loader)throws ClassNotFoundException{return loader.loadClass(n);}
        static java.lang.reflect.Field field(Class<?> c,String n)throws NoSuchFieldException{
            java.lang.reflect.Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}
    }''',
}
for view in ['BubbleTextView','Workspace','Hotseat','allapps.ActivityAllAppsContainerView']:
    fixtures['com.android.launcher3.'+view] = 'public class '+view.split('.')[-1]+' extends android.view.View {}'
with tempfile.TemporaryDirectory() as temp:
    root = Path(temp)
    paths = []
    for name, body in fixtures.items():
        path = root / (name.replace('.', '/')+'.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package '+name.rsplit('.',1)[0]+';\n'+body, encoding='utf-8')
        paths.append(path)
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',root,*paths,*sources,here/'OpeningContentTest.java',here/'OpeningContentHookTest.java',here/'FeatureConfigTest.java'],check=True)
    subprocess.run([java,'-cp',root,'dev.pixelmotion.a11.motion.OpeningContentTest'],check=True)
    for mode in ('default','enabled','disabled'):
        subprocess.run([java,'-cp',root,'dev.pixelmotion.a11.motion.OpeningContentHookTest',mode],check=True)
    for mode in ('default','zero','saved','max','negative','overflow','boolean','text','float'):
        subprocess.run([java,'-cp',root,'dev.pixelsuite.FeatureConfigTest',mode],check=True)
