package dev.pixelmotion.a10.recents;

import android.animation.ValueAnimator;
import android.view.View;
import java.lang.reflect.*;
import java.util.Map;

public final class DockRevealTest {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(float actual,float expected,String message){check(Math.abs(actual-expected)<.02f,message+": "+actual+" vs "+expected);}
    public static final class Gesture {String target;public Object getEndTarget(){return target;}}
    public static final class Builder {
        public double a=1,b=4.0/3,beta=2*.8*Math.sqrt(250),gamma=.6*Math.sqrt(250);
        public float mDuration=.5272095f,mStartValue=1,mEndValue=0;
    }
    public static final class Handler {
        public View mRecentsView=new View();public Gesture mGestureState=new Gesture();
        public boolean mIsLikelyToStartNewTask,mHasMotionEverBeenPaused=true;public int mTransitionDragLength=1000;
        public float mCurrentDisplacement,shift;public float getCurrentShiftValue(){return shift;}
    }
    private static Object observe(Handler handler)throws Exception {
        Method method=DockRevealTail.class.getDeclaredMethod("observe",Object.class);method.setAccessible(true);return method.invoke(null,handler);
    }
    private static ValueAnimator clock(Handler handler,long playTime)throws Exception {
        return clock(handler,playTime,false);
    }
    private static Object spring(ValueAnimator animator)throws Exception {
        Class<?> type=Class.forName(DockRevealTail.class.getName()+"$Spring");
        Constructor<?> ctor=type.getDeclaredConstructor(Object.class);ctor.setAccessible(true);
        Object spring=ctor.newInstance(new Builder());
        Field map=DockRevealTail.class.getDeclaredField("SPRINGS");map.setAccessible(true);((Map)map.get(null)).put(animator,spring);
        return spring;
    }
    private static float remaining(Object spring,float raw)throws Exception {
        Method m=spring.getClass().getDeclaredMethod("remaining",float.class);m.setAccessible(true);return (Float)m.invoke(spring,raw);
    }
    private static float nativeRemaining(Object spring,float raw)throws Exception {
        Method m=spring.getClass().getDeclaredMethod("nativeRemaining",float.class);m.setAccessible(true);return (Float)m.invoke(spring,raw);
    }
    private static ValueAnimator clock(Handler handler,long playTime,boolean nativeSpring)throws Exception {
        Object session=observe(handler);Class<?> type=Class.forName(DockRevealTail.class.getName()+"$Clock");
        Constructor<?> ctor=type.getDeclaredConstructor(View.class,ValueAnimator.class,String.class,session.getClass());ctor.setAccessible(true);
        ValueAnimator animator=ValueAnimator.ofFloat(0,1);animator.setDuration(300);animator.sample(playTime);
        if(nativeSpring)spring(animator);
        Object value=ctor.newInstance(handler.mRecentsView,animator,"test attachment",session);
        Field map=DockRevealTail.class.getDeclaredField("ATTACHMENTS");map.setAccessible(true);((Map)map.get(null)).put(handler.mRecentsView,value);
        return animator;
    }
    private static Handler fresh()throws Exception {
        if(RecentsDockHost.active!=null)DockRevealTail.cancel(RecentsDockHost.active);
        RecentsDockHost.active=null;Handler handler=new Handler();observe(handler);return handler;
    }
    private static void progress(Handler handler,float shift){
        handler.shift=shift;handler.mCurrentDisplacement=1000*shift;
        RecentsDockHost.onProgress(handler,handler.mRecentsView,shift,false);
        RecentsDockHost.onAppFingerProgress(handler);
    }
    private static void release(Handler handler){RecentsDockHost.onAppFingerReleaseStart(handler);RecentsDockHost.onAppFingerReleased(handler);}
    private static ValueAnimator latest(){return ValueAnimator.starts.get(ValueAnimator.starts.size()-1);}

    public static void main(String[] args)throws Exception {
        Handler gesture=fresh();
        int obtains=RecentsDockHost.obtains;
        progress(gesture,.3f);
        RecentsDockHost.Panel held=RecentsDockHost.active;
        check(held.progressWrites==1,"intent callback and its raw displacement share a single write");
        for(int i=0;i<30;i++)progress(gesture,.3f+i*.01f);
        check(RecentsDockHost.obtains==obtains+1,"held portrait updates never re-obtain the panel");
        check(held.progressWrites==30,"one write per changed held displacement");
        progress(gesture,gesture.shift);
        check(held.progressWrites==30,"a repeated sample does not update the panel");

        ValueAnimator physical=ValueAnimator.ofFloat(0,1);Object spring=spring(physical);
        float stock=remaining(spring,.4f),peak=-(float)Math.exp(-.8*Math.PI/.6),nativeEnd=nativeRemaining(spring,1);
        check(stock<.1f,"native spring completes nine tenths during the first 180ms of a 450ms clock");
        DockRevealTail.retimeCard(physical);
        check(physical.interpolator instanceof CardEntryPhase,"retime native spring playback without replacing animator");
        check(remaining(spring,.4f)>0 && remaining(spring,.4f)<1,"native spring is still extending before its 270ms peak");
        check(Math.abs(remaining(spring,.6f)-peak)<.0001f,"original spring rebound amplitude reached at 270ms");
        check(Math.abs(remaining(spring,.8f)-(peak+nativeEnd)/2)<.0001f,"spring returns halfway through its physical rebound over the next 90ms");
        near(remaining(spring,0),1,"retimed spring starts at captured card offset");near(remaining(spring,1),0,"retimed spring retains exact endpoint");
        ValueAnimator ordinary=ValueAnimator.ofFloat(0,1);DockRevealTail.retimeCard(ordinary);
        check(ordinary.interpolator==null,"unknown non-spring card is left alone");
        // Card attachment may run during a pause; portrait Dock must remain finger-driven.
        Handler h=fresh();ValueAnimator nativeClock=clock(h,0);progress(h,.4f);
        RecentsDockHost.Panel panel=RecentsDockHost.active;
        check(panel.entryHoldForFinger,"finger still held");check(!DockRevealTail.isActive(panel),"RECENTS intent alone cannot pop up portrait Dock");
        near(panel.revealOffset,500,"no first-frame jump on intent");
        nativeClock.sample(100);float y=panel.revealOffset;near(y,500,"paused finger is unaffected by the card clock");
        progress(h,.7f);near(panel.revealOffset,200,"further finger displacement still raises Dock");
        nativeClock.end();near(panel.revealOffset,200,"native endpoint cannot teleport held Dock");
        check(!panel.entryMotionFinished && !panel.settled,"held Dock is not marked completed");
        h.mGestureState.target="RECENTS";release(h);RecentsDockHost.commit(h);
        check(panel.captures==1,"native release pose is captured before starting the RECENTS handoff");
        check(panel.iconReleases>0,"portrait release requests icon pop");
        check(!panel.settled && DockRevealTail.isActive(panel),"release starts continuation before enabling Dock");
        near(panel.revealOffset,200,"release preserves the last finger position");latest().end();
        check(panel.settled,"completed continuation enables Dock");near(panel.revealOffset,0,"release continuation reaches destination");

        h=fresh();progress(h,.85f);panel=RecentsDockHost.active;progress(h,1f);near(panel.revealOffset,350,"native shift reaches one before Dock reaches its destination");
        h.mCurrentDisplacement=1250;RecentsDockHost.onAppFingerProgress(h);near(panel.revealOffset,100,"continued upward finger travel works beyond normalized shift one");
        h.mCurrentDisplacement=1400;RecentsDockHost.onAppFingerProgress(h);near(panel.revealOffset,0,"finger can fully reveal Dock before release");
        h.mCurrentDisplacement=1100;RecentsDockHost.onAppFingerProgress(h);near(panel.revealOffset,250,"reverse finger motion still lowers held Dock");
        check(!DockRevealTail.isActive(panel),"raw finger updates never start autoplay");
        h.mGestureState.target="RECENTS";release(h);y=panel.revealOffset;h.mCurrentDisplacement=1800;RecentsDockHost.onAppFingerProgress(h);
        near(panel.revealOffset,y,"late raw touch cannot overwrite the release continuation");latest().end();

        // No clock is available yet: preserve physical finger movement until one appears.
        h=fresh();progress(h,.3f);panel=RecentsDockHost.active;
        near(panel.revealOffset,500,"no first-frame position jump");progress(h,.5f);near(panel.revealOffset,300,"follow displacement before attachment");
        nativeClock=clock(h,40);progress(h,.5f);near(panel.revealOffset,300,"late native capture preserves current Y");
        nativeClock.sample(120);near(panel.revealOffset,300,"late clock still cannot override held finger");
        h.mGestureState.target="RECENTS";release(h);near(panel.revealOffset,300,"handoff at release keeps actual Y");latest().end();

        // Capturing close to a native zero crossing also preserves the displayed frame.
        h=fresh();nativeClock=clock(h,285);progress(h,.4f);panel=RecentsDockHost.active;
        h.mGestureState.target="RECENTS";release(h);
        near(panel.revealOffset,500,"late clock cannot divide into a visible jump");
        check(DockRevealTail.isActive(panel),"late clock retains a running continuation");
        latest().sample(100);check(panel.revealOffset<500,"late-clock continuation advances");latest().end();near(panel.revealOffset,0,"late clock finishes normally");

        // Long pause: native clock has already ended when the finger finally releases.
        h=fresh();nativeClock=clock(h,0);nativeClock.end();progress(h,.3f);progress(h,.55f);panel=RecentsDockHost.active;
        near(panel.revealOffset,250,"partial reveal after expired clock");h.mGestureState.target="RECENTS";release(h);
        check(DockRevealTail.isActive(panel),"expired clock gets bounded continuation");near(panel.revealOffset,250,"fallback does not snap at release");
        ValueAnimator fallback=latest();check(fallback.getDuration()==450,"fallback uses the 450ms overview entry duration");
        fallback.sample(100);check(panel.revealOffset<250 && panel.revealOffset>0,"expired-clock continuation is animated");
        RecentsDockHost.commit(h);check(!panel.settled,"state endpoint waits for tail");fallback.end();
        near(panel.revealOffset,0,"fallback reaches endpoint");check(panel.settled,"tail completion makes dock interactive");

        // State publication can arrive before the finger release or native clock callback.
        h=fresh();progress(h,.3f);progress(h,.45f);panel=RecentsDockHost.active;RecentsDockHost.commit(h);
        check(panel.owner.get()==h && panel.entryHoldForFinger,"early commitment retains gesture observation");
        nativeClock=clock(h,0);progress(h,.5f);near(panel.revealOffset,300,"early commit retains finger following");
        check(!DockRevealTail.isActive(panel),"early commit cannot force portrait autoplay");
        nativeClock.end();h.mGestureState.target="RECENTS";release(h);check(DockRevealTail.isActive(panel),"early commit can continue on release");
        latest().end();check(panel.settled,"early-commit continuation finishes");

        // onGestureEnded can defer choosing its target to a later native callback.
        h=fresh();progress(h,.3f);progress(h,.45f);panel=RecentsDockHost.active;release(h);
        near(panel.revealOffset,350,"no speculative completion before RECENTS target");
        h.mGestureState.target="RECENTS";progress(h,.45f);check(DockRevealTail.isActive(panel),"late RECENTS target starts continuation");
        near(panel.revealOffset,350,"late target keeps displayed position");RecentsDockHost.commit(h);latest().end();check(panel.settled,"late-target continuation finishes");

        for(String target:new String[]{"HOME","LAST_TASK","NEW_TASK"}) {
            h=fresh();progress(h,.3f);progress(h,.45f);panel=RecentsDockHost.active;h.mGestureState.target=target;
            release(h);check(!DockRevealTail.isActive(panel),"non-recents release cannot start fallback: "+target);
            check(panel.iconReleases==0,"non-recents release cannot pop icons: "+target);
        }

        // Landscape has no entryHoldForFinger, but ACTION_UP still triggers icon animation.
        h=fresh();progress(h,.4f);panel=RecentsDockHost.active;panel.landscape=true;panel.entryHoldForFinger=false;
        check(panel.iconReleases==0,"landscape intent alone does not pop icons");
        h.mGestureState.target="RECENTS";release(h);check(panel.iconReleases==1,"landscape release triggers icon pop");
        release(h);check(panel.iconReleases==1,"duplicate landscape ACTION_UP ignored");

        h=fresh();nativeClock=clock(h,0);progress(h,.4f);panel=RecentsDockHost.active;h.mGestureState.target="RECENTS";release(h);nativeClock.sample(100);
        y=panel.revealOffset;nativeClock.cancel();
        near(panel.revealOffset,y,"native cancellation keeps the current frame");
        check(latest().getDuration()==200 && DockRevealTail.isActive(panel),"cancelled RECENTS clock continues only its remaining duration");
        latest().end();near(panel.revealOffset,0,"cancelled native clock still reaches overview");
        h=fresh();nativeClock=clock(h,0);progress(h,.4f);panel=RecentsDockHost.active;h.mGestureState.target="RECENTS";release(h);nativeClock.sample(100);
        y=panel.revealOffset;h.mGestureState.target="HOME";nativeClock.cancel();
        near(panel.revealOffset,y,"HOME cancellation cannot complete old overview clock");check(!DockRevealTail.isActive(panel),"HOME releases old tail");

        // Old tails and completions cannot touch a replacement window or new gesture.
        h=fresh();nativeClock=clock(h,0);progress(h,.4f);panel=RecentsDockHost.active;h.mGestureState.target="RECENTS";release(h);
        nativeClock.sample(100);y=panel.revealOffset;DockRevealTail.cancel(panel);nativeClock.end();near(panel.revealOffset,y,"cancelled tail cannot write endpoint");
        h=fresh();nativeClock=clock(h,0);progress(h,.4f);panel=RecentsDockHost.active;h.mGestureState.target="RECENTS";release(h);panel.attached=false;
        nativeClock.sample(100);check(!DockRevealTail.isActive(panel),"detached panel releases tail");
        h=fresh();nativeClock=clock(h,0);progress(h,.4f);panel=RecentsDockHost.active;h.mGestureState.target="RECENTS";release(h);nativeClock.sample(80);y=panel.revealOffset;
        Handler next=new Handler();next.mRecentsView=h.mRecentsView;observe(next);nativeClock.end();near(panel.revealOffset,y,"new gesture invalidates old endpoint");

        h=fresh();nativeClock=clock(h,0,true);nativeClock.setDuration(450);DockRevealTail.retimeCard(nativeClock);progress(h,.4f);
        panel=RecentsDockHost.active;h.mGestureState.target="RECENTS";release(h);nativeClock.sample(225);
        near(panel.revealOffset,500*remaining(spring,.5f),"Dock handoff samples the same retimed physical phase as cards");
        y=panel.revealOffset;nativeClock.cancel();near(panel.revealOffset,y,"retimed cancellation preserves current pose");
        check(latest().getDuration()==225,"retimed cancellation continues only the remaining half of the 450ms clock");
        latest().sample(100);near(panel.revealOffset,500*remaining(spring,.5f+.5f*100/225),"cancelled continuation preserves the retimed spring trajectory");
        latest().end();near(panel.revealOffset,0,"retimed cancelled entry completes normally");
        System.out.println("PASS: "+checks+" held pause, native clock, late release, early commit, deferred target, cancellation and stale-owner assertions");
    }
}
