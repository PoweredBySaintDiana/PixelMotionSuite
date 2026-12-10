package dev.pixelsuite.back;

import android.animation.ValueAnimator;
import android.graphics.Point;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.WindowManager;
import java.lang.reflect.*;

/** Exercises the real adapter with callback/window probes, independently of Q's animation code. */
public final class ClassicBackTest {
    private static int checks;
    private static void check(boolean value) { checks++; if (!value) throw new AssertionError("check " + checks); }
    public static final class Callback {
        public int commits, cancels; public boolean armed;
        public void triggerBack() { commits++; }
        public void cancelBack() { cancels++; }
        public void setTriggerBack(boolean value) { armed = value; }
    }
    public static final class Owner {
        public Callback callback = new Callback(); public Point size = new Point(1200,2670);
    }
    public static final class Panel extends View {
        public boolean armed; public int cancellations, resets;
        public VelocityTracker tracker = new VelocityTracker();
        public ValueAnimator color = new ValueAnimator();
        public void handle(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) armed = false;
            if (e.getActionMasked() == MotionEvent.ACTION_MOVE) armed = true;
            if (e.getActionMasked() == MotionEvent.ACTION_CANCEL) cancellations++;
        }
        public boolean shouldTrigger() { return armed; }
        public void setState(boolean value, boolean animate) { armed = value; }
        public void reset() { resets++; armed = false; }
    }
    public static final class Window implements WindowManager {
        public int updates, removals;
        public void updateViewLayout(View view, WindowManager.LayoutParams params) { updates++; }
        public void removeViewImmediate(View view) { removals++; view.attached=false; }
        public void addView(View view, WindowManager.LayoutParams params) { view.attached=true; }
    }
    private static final class Fixture {
        final Owner owner=new Owner(); final Panel panel=new Panel(); final Window window=new Window();
        final WindowManager.LayoutParams params=new WindowManager.LayoutParams();
        final Object session; final Method event, close; final BackContrast contrast=new BackContrast();
        Fixture() throws Exception {
            Class<?> type=Class.forName("dev.pixelsuite.back.ClassicBack$Session");
            Constructor<?> constructor=type.getDeclaredConstructors()[0]; constructor.setAccessible(true);
            params.height=312;
            session=constructor.newInstance(owner,panel,window,params,Owner.class.getField("callback"),
                    Owner.class.getField("size"),Panel.class.getMethod("handle",MotionEvent.class),
                    Panel.class.getMethod("shouldTrigger"),Panel.class.getMethod("setState",boolean.class,boolean.class),
                    Panel.class.getMethod("reset"),Panel.class.getField("tracker"),Panel.class.getField("color"),
                    Callback.class.getMethod("triggerBack"),Callback.class.getMethod("cancelBack"),
                    Callback.class.getMethod("setTriggerBack",boolean.class));
            event=type.getDeclaredMethod("event",MotionEvent.class); event.setAccessible(true);
            Field sampling=type.getDeclaredField("contrast"); sampling.setAccessible(true); sampling.set(session,contrast);
            close=type.getDeclaredMethod("close"); close.setAccessible(true);
        }
        void event(int action,float y) throws Exception { event.invoke(session,new MotionEvent(action,y)); }
        void drag() throws Exception { event(MotionEvent.ACTION_DOWN,1300); event(MotionEvent.ACTION_MOVE,1310); }
    }
    public static void main(String[] args) throws Exception {
        Fixture commit=new Fixture();
        commit.event(MotionEvent.ACTION_UP,1300);
        check(commit.owner.callback.commits==0 && commit.owner.callback.cancels==0);
        commit.drag(); check(commit.owner.callback.armed);
        commit.event(MotionEvent.ACTION_UP,1310); commit.event(MotionEvent.ACTION_UP,1310);
        check(commit.owner.callback.commits==1 && commit.owner.callback.cancels==0);
        check(commit.contrast.starts==1 && commit.contrast.stops==1 && commit.contrast.updates==1);
        Fixture cancel=new Fixture(); cancel.drag(); cancel.event(MotionEvent.ACTION_CANCEL,1310);
        check(!cancel.owner.callback.armed && cancel.owner.callback.commits==0 && cancel.owner.callback.cancels==1);
        check(cancel.panel.cancellations==1);
        cancel.event(MotionEvent.ACTION_UP,1310); check(cancel.owner.callback.commits==0);
        Fixture pointer=new Fixture(); pointer.drag(); pointer.event(MotionEvent.ACTION_POINTER_DOWN,1310);
        pointer.event(MotionEvent.ACTION_MOVE,1310); pointer.event(MotionEvent.ACTION_UP,1310);
        check(pointer.panel.cancellations==1 && pointer.owner.callback.cancels==1 && pointer.owner.callback.commits==0);
        check(pointer.contrast.starts==1 && pointer.contrast.stops==1);
        check(!pointer.owner.callback.armed);
        Fixture tap=new Fixture(); tap.event(MotionEvent.ACTION_DOWN,0); tap.event(MotionEvent.ACTION_UP,0);
        check(tap.owner.callback.commits==0 && tap.owner.callback.cancels==1);
        check(tap.params.y>=0 && tap.window.updates==1);
        Fixture closing=new Fixture(); closing.drag(); VelocityTracker tracker=closing.panel.tracker;
        closing.close.invoke(closing.session);
        check(closing.owner.callback.cancels==1 && !closing.owner.callback.armed);
        check(tracker.recycled && closing.panel.tracker==null && closing.panel.color.cancelled);
        check(!closing.panel.attached && closing.panel.visibility==View.GONE && closing.window.removals==1);
        check(closing.contrast.stops==1);
        Fixture reused=new Fixture();
        for(int i=0;i<10;i++) { reused.drag(); reused.event(MotionEvent.ACTION_CANCEL,1310); reused.drag(); reused.event(MotionEvent.ACTION_UP,1310); }
        check(reused.owner.callback.commits==10 && reused.owner.callback.cancels==10);
        android.view.Display.width=2670;android.view.Display.height=1200;
        Fixture rotated=new Fixture();rotated.event(MotionEvent.ACTION_DOWN,1190);
        check(rotated.params.y<=1200-rotated.params.height && rotated.contrast.width==2670);
        rotated.event(MotionEvent.ACTION_CANCEL,1190);
        System.out.println("PASS " + checks + " callback, cancellation, multi-touch, cleanup and rapid gesture checks");
    }
}
