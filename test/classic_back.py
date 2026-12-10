"""Verify the imported APK code is unchanged and exercise the actual event bridge."""
from pathlib import Path
import argparse, hashlib, json, re, subprocess, tempfile

parser = argparse.ArgumentParser()
parser.add_argument('tools', type=Path)
args = parser.parse_args()
tools = args.tools.resolve()
here = Path(__file__).resolve().parent
project = here.parent / 'pixel-suite'
legacy = project / 'legacy-back'
manifest = json.loads((legacy / 'provenance.json').read_text(encoding='utf-8'))
definitions, references = set(), set()
for record in manifest['classes']:
    value = (legacy / 'smali' / record['file']).read_text(encoding='utf-8')
    definitions.add(re.search(r'^\.class .*?(L[^;]+;)',value,re.M)[1])
    references.update(re.findall(r'Ldev/pixelsuite/back/ported/[\w/$-]+;',value))
    for original, relocated in reversed(list(manifest['aliases'].items())):
        value = value.replace(relocated, original)
    assert hashlib.sha256(value.encode()).hexdigest() == record['original_sha256'], record['file']
assert references <= definitions, references - definitions
assert len(definitions) == len(manifest['classes']) == len(list((legacy/'smali').glob('*.smali')))
print(f'PASS {len(definitions)} original APK classes: instruction hashes and internal dependency closure')

fixtures = {
 'android.animation.ValueAnimator': 'public class ValueAnimator {public boolean cancelled;public void cancel(){cancelled=true;}}',
 'android.graphics.Point': 'public class Point {public int x,y;public Point(){}public Point(int x,int y){this.x=x;this.y=y;}}',
 'android.view.Display': 'public class Display {public static int width=1200,height=2670;public void getRealSize(android.graphics.Point p){p.x=width;p.y=height;}}',
 'android.util.DisplayMetrics': 'public class DisplayMetrics {public float density=3.25f;public int heightPixels=2670,widthPixels=1200;}',
 'android.util.Log': 'public class Log {public static int i(String t,String s){return 0;}public static int w(String t,String s,Throwable e){return 0;}}',
 'android.content.res.Configuration': 'public class Configuration {public static final int UI_MODE_NIGHT_MASK=48,UI_MODE_NIGHT_YES=32;public int uiMode;}',
 'android.content.res.Resources': 'public class Resources {public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}public Configuration getConfiguration(){return new Configuration();}}',
 'android.content.Context': 'public class Context {public android.content.res.Resources getResources(){return new android.content.res.Resources();}}',
 'android.os.Looper': 'public class Looper {static final Looper MAIN=new Looper();public static Looper myLooper(){return MAIN;}public static Looper getMainLooper(){return MAIN;}}',
 'android.view.View': '''public class View {public static final int GONE=8,IMPORTANT_FOR_ACCESSIBILITY_NO=2;
    public boolean attached=true;public int visibility;
    public android.content.Context getContext(){return new android.content.Context();}
    public android.content.res.Resources getResources(){return getContext().getResources();}
    public Display getDisplay(){return new Display();}public int getWidth(){return 228;}public int getHeight(){return 312;}
    public void setImportantForAccessibility(int value){}public boolean isAttachedToWindow(){return attached;}
    public void setVisibility(int value){visibility=value;}}''',
 'android.view.MotionEvent': '''public class MotionEvent {public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5;
    int action;float y;public MotionEvent(int a,float y){action=a;this.y=y;}
    public static MotionEvent obtain(MotionEvent e){return new MotionEvent(e.action,e.y);}public void recycle(){}
    public void setAction(int a){action=a;}public int getActionMasked(){return action;}public float getY(){return y;}}''',
 'android.view.VelocityTracker': 'public class VelocityTracker {public boolean recycled;public void recycle(){recycled=true;}}',
 'android.view.WindowManager': '''public interface WindowManager {
    public static class LayoutParams {public int width,height,y;}
    void addView(View v,LayoutParams p);void updateViewLayout(View v,LayoutParams p);void removeViewImmediate(View v);}''',
 'dev.pixelsuite.back.LegacySupport': '''public class LegacySupport {
    static android.content.Context context(android.content.Context c){return c;}static void begin(android.content.Context c){}static void end(){}}''',
 'dev.pixelsuite.back.BackContrast': '''class BackContrast {int starts,stops,updates,width;
    static BackContrast create(ClassLoader loader,android.view.View view){return new BackContrast();}
    void start(android.view.View view,android.view.WindowManager.LayoutParams params,int width){starts++;this.width=width;}
    void update(android.view.View view,android.view.WindowManager.LayoutParams params,int width){updates++;this.width=width;}void stop(){stops++;}}''',
 'de.robv.android.xposed.XC_MethodHook': '''public class XC_MethodHook {public static class MethodHookParam {public Object thisObject;public Object[] args;public void setResult(Object result){}}
    protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}protected void afterHookedMethod(MethodHookParam p)throws Throwable{}}''',
 'de.robv.android.xposed.XposedBridge': 'public class XposedBridge {public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){}}',
}
java = next((tools/'jre').rglob('java.exe'))
with tempfile.TemporaryDirectory() as temp:
    root=Path(temp)
    paths=[]
    for name,body in fixtures.items():
        path=root/(name.replace('.','/')+'.java');path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');paths.append(path)
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-d',root,*paths,
        project/'src/dev/pixelsuite/back/ClassicBack.java',here/'ClassicBackTest.java'],check=True)
    subprocess.run([java,'-cp',root,'dev.pixelsuite.back.ClassicBackTest'],check=True)
    # Compile the real contrast adapter separately; the first suite uses an observable
    # probe to test Session's sampler lifetime, this one tests the native API boundary.
    (root/'dev/pixelsuite/back/BackContrast.class').unlink()
    extra={
        'android.graphics.Rect': '''public class Rect {public int left,top,right,bottom;
            public void set(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}
            public void set(Rect r){set(r.left,r.top,r.right,r.bottom);}
            public boolean equals(Object other){if(!(other instanceof Rect))return false;Rect r=(Rect)other;return left==r.left&&top==r.top&&right==r.right&&bottom==r.bottom;}}''',
        'android.view.Gravity': 'public class Gravity {public static final int HORIZONTAL_GRAVITY_MASK=7,LEFT=3;}',
        'android.view.WindowManager': fixtures['android.view.WindowManager'].replace('width,height,y','width,height,y,gravity'),
        'android.content.Context': fixtures['android.content.Context'].replace('public class Context {',
            'public class Context {public java.util.concurrent.Executor getMainExecutor(){return Runnable::run;}'),
        'com.android.wm.shell.shared.handles.RegionSamplingHelper': '''public class RegionSamplingHelper {
            public interface SamplingCallback {android.graphics.Rect getSampledRegion();boolean isSamplingEnabled();void onRegionDarknessChanged(boolean dark);}
            public static RegionSamplingHelper latest;public boolean mWindowVisible;public SamplingCallback callback;
            public int starts,stops,updates;public android.graphics.Rect region;
            public final android.graphics.Rect mSamplingRequestBounds=new android.graphics.Rect();
            public RegionSamplingHelper(android.view.View v,SamplingCallback c,java.util.concurrent.Executor m,java.util.concurrent.Executor b){latest=this;callback=c;}
            public void start(android.graphics.Rect r){region=r;mSamplingRequestBounds.set(r);starts++;}
            public void updateSamplingListener(){updates++;}public void stop(){stops++;}}''',
    }
    paths=[]
    for name,body in extra.items():
        path=root/(name.replace('.','/')+'.java');path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text('package '+name.rsplit('.',1)[0]+';\n'+body,encoding='utf-8');paths.append(path)
    subprocess.run([java,'-jar',tools/'ecj.jar','-8','-proc:none','-nowarn','-cp',root,'-d',root,*paths,
        project/'src/dev/pixelsuite/back/BackContrast.java',here/'BackContrastTest.java'],check=True)
    subprocess.run([java,'-cp',root,'dev.pixelsuite.back.BackContrastTest'],check=True)
