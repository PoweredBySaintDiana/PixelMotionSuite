from pathlib import Path
import subprocess
import sys
import tempfile

here = Path(__file__).resolve().parent
tools = Path(sys.argv[1]).resolve()
java = next((tools/'jre').rglob('java.exe'))
source = here.parent/'pixel-suite/src/dev/pixelmotion/a10/recents'
fixtures = {
    'android.view.View': '''public class View {
        public float x,y,sx=1,sy=1,alpha=1;
        public boolean shown=true,attached=true;public boolean isShown(){return shown;}public Object getWindowToken(){return attached?this:null;}
        public float getTranslationX(){return x;}public float getTranslationY(){return y;}
        public float getScaleX(){return sx;}public float getScaleY(){return sy;}public float getAlpha(){return alpha;}
        public void setTranslationX(float v){x=v;}public void setTranslationY(float v){y=v;}
        public void setScaleX(float v){sx=v;}public void setScaleY(float v){sy=v;}public void setAlpha(float v){alpha=v;}
    }''',
    'android.view.ViewGroup': '''public class ViewGroup extends View {
        public java.util.List<View> children=new java.util.ArrayList<>();
        public int getChildCount(){return children.size();}public View getChildAt(int i){return children.get(i);}
    }''',
    'android.view.animation.LinearInterpolator': 'public class LinearInterpolator {}',
    'android.animation.Animator': '''public class Animator {
        public java.util.List<AnimatorListenerAdapter> listeners=new java.util.ArrayList<>();
        public void addListener(AnimatorListenerAdapter l){listeners.add(l);}public void removeAllListeners(){listeners.clear();}
    }''',
    'android.animation.AnimatorListenerAdapter': '''public class AnimatorListenerAdapter {
        public void onAnimationEnd(Animator animation){}
    }''',
    'android.animation.ValueAnimator': '''public class ValueAnimator extends Animator {
        public interface AnimatorUpdateListener{void onAnimationUpdate(ValueAnimator a);}
        public static java.util.List<ValueAnimator> starts=new java.util.ArrayList<>();
        public java.util.List<AnimatorUpdateListener> updates=new java.util.ArrayList<>();
        public long duration,time;public boolean cancelled;
        public static ValueAnimator ofFloat(float... values){return new ValueAnimator();}
        public ValueAnimator setDuration(long value){duration=value;return this;}public long getDuration(){return duration;}
        public void setInterpolator(Object value){}public Object getAnimatedValue(){return time/(float)duration;}
        public void addUpdateListener(AnimatorUpdateListener l){updates.add(l);}public void removeAllUpdateListeners(){updates.clear();}
        public void start(){starts.add(this);sample(0);}public void sample(long ms){time=ms;for(AnimatorUpdateListener l:new java.util.ArrayList<>(updates))l.onAnimationUpdate(this);}
        public void end(){sample(duration);for(AnimatorListenerAdapter l:new java.util.ArrayList<>(listeners))l.onAnimationEnd(this);}
        public void cancel(){cancelled=true;for(AnimatorListenerAdapter l:new java.util.ArrayList<>(listeners))l.onAnimationEnd(this);}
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
                    *paths, source/'DockEdge.java', source/'DockIconEntrance.java', here/'DockIconEntranceTest.java'], check=True)
    subprocess.run([java, '-cp', output, 'dev.pixelmotion.a10.recents.DockIconEntranceTest'], check=True)
