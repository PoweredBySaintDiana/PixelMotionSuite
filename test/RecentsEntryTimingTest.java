package dev.pixelmotion.a10.recents;

import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.animation.Interpolator;
import com.android.quickstep.AbsSwipeUpHandler;
import com.android.quickstep.BaseContainerInterface.AnimationFactory;
import com.android.quickstep.GestureState.GestureEndTarget;
import com.android.quickstep.util.RecentsAtomicAnimationFactory;
import com.android.launcher3.LauncherState;
import com.android.launcher3.statemanager.BaseState;
import com.android.launcher3.statemanager.StateManager;
import com.android.launcher3.states.StateAnimationConfig;
import com.android.launcher3.uioverrides.touchcontrollers.NoButtonNavbarToOverviewTouchController;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedBridge.Body;
import dev.pixelsuite.FeatureConfig;

public final class RecentsEntryTimingTest {
    static int checks;
    static final Class<?>[] BOOLS={boolean.class,boolean.class,boolean.class};
    static void check(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
    static void near(float actual,float expected,String m){check(Math.abs(actual-expected)<.0001f,m);}
    static final Interpolator OVERSHOOT=t->{float x=t-1;return x*x*(2.2f*x+1.2f)+1;};
    static final float NATIVE_PEAK=1f+4f*1.2f*1.2f*1.2f/(27f*2.2f*2.2f);
    public static final class Container {final View view;Container(View v){view=v;}public View getOverviewPanel(){return view;}}
    public static final class Factory implements AnimationFactory {
        final Container container;Factory(View v){container=new Container(v);}public Object getContainer(){return container;}
    }
    static void handler(AbsSwipeUpHandler h,Body body)throws Throwable {
        XposedBridge.call(AbsSwipeUpHandler.class,"maybeUpdateRecentsAttachedState",BOOLS,h,new Object[]{true,true,true},body);
    }
    static AnimatorSet attach(Factory f,boolean attached,boolean animate)throws Throwable {
        AnimatorSet a=new AnimatorSet();Object curve=a.curve;
        StateManager m=new StateManager();m.mContainer=f.container;ValueAnimator card=new ValueAnimator();a.children.add(card);
        XposedBridge.call(StateManager.class,"createStateElementAnimation",new Class<?>[]{int.class,float[].class},m,
                new Object[]{1,new float[]{.5f,attached?0:1}},p->p.setResult(card));
        card.setDuration(animate?300:0); // Actual native overwrite after card creation.
        XposedBridge.call(AnimatorSet.class,"start",new Class<?>[0],a,new Object[0],q->{
            // Native children can call start while their set is starting.
            XposedBridge.call(ValueAnimator.class,"start",new Class<?>[0],card,new Object[0],p->card.start());
            a.start();
        });
        check(card.retimed==(a.played==450),"only animated overview attachment retimes its visible spring travel");
        check(a.curve==curve,"native attachment curve identity retained");return a;
    }
    static ValueAnimator helper()throws Throwable {
        ValueAnimator a=new ValueAnimator();Object curve=a.curve;a.setDuration(300);
        XposedBridge.call(ValueAnimator.class,"start",new Class<?>[0],a,new Object[0],p->a.start());
        check(a.curve==curve,"native helper curve identity retained");return a;
    }
    static void settle(GestureEndTarget target,long expected)throws Throwable {
        XposedBridge.call(AbsSwipeUpHandler.class,"animateGestureEnd",new Class<?>[]{float.class,float.class,long.class,
                android.view.animation.Interpolator.class,GestureEndTarget.class,android.graphics.PointF.class},new AbsSwipeUpHandler(),
                new Object[]{.4f,1f,220L,null,target,null},p->{
                    check(((Long)p.args[2])==expected,"settle duration for "+target);
                    check(((Float)p.args[0])==.4f && ((Float)p.args[1])==1f,"native settle endpoints retained");
                });
    }
    static void home(NoButtonNavbarToOverviewTouchController h,long expected)throws Throwable {
        XposedBridge.call(h.getClass(),"onDragEnd",new Class<?>[]{float.class},h,new Object[]{0f},p->{
            ViewPropertyAnimator a=h.mRecentsView.animate();
            XposedBridge.call(ViewPropertyAnimator.class,"setDuration",new Class<?>[]{long.class},a,new Object[]{80L},q->a.setDuration((Long)q.args[0]));
            check(a.duration==expected,"home card settle duration");
            ViewPropertyAnimator other=new View().animate();
            XposedBridge.call(ViewPropertyAnimator.class,"setDuration",new Class<?>[]{long.class},other,new Object[]{96L},q->other.setDuration((Long)q.args[0]));
            check(other.duration==96,"unrelated view duration retained");
            StateManager m=new StateManager();m.mContainer=new Container(h.mRecentsView);
            StateAnimationConfig c=new StateAnimationConfig();
            atomic(m,LauncherState.OVERVIEW,LauncherState.OVERVIEW,c);
            check(c.duration==expected,"home atomic animation matches card duration");
            c=new StateAnimationConfig();atomic(m,LauncherState.OVERVIEW,LauncherState.NORMAL,c);
            check(c.duration==80,"return home atomic animation untouched");
            m.mContainer=new Container(new View());c=new StateAnimationConfig();atomic(m,LauncherState.OVERVIEW,LauncherState.OVERVIEW,c);
            check(c.duration==80,"another container untouched");
        });
    }
    static void atomic(StateManager m,BaseState from,BaseState to,StateAnimationConfig c)throws Throwable {
        XposedBridge.call(StateManager.class,"createAtomicAnimation",new Class<?>[]{BaseState.class,BaseState.class,StateAnimationConfig.class},m,
                new Object[]{from,to,c},p->{});
    }
    static void pause(NoButtonNavbarToOverviewTouchController h,Body body)throws Throwable {
        XposedBridge.call(h.getClass(),"a",new Class<?>[]{h.getClass()},null,new Object[]{h},body);
    }
    static StateAnimationConfig prepare(NoButtonNavbarToOverviewTouchController h,BaseState from,BaseState to,boolean otherContainer,boolean changed)throws Throwable {
        RecentsAtomicAnimationFactory f=new RecentsAtomicAnimationFactory();f.container=new Container(otherContainer?new View():h.mRecentsView);
        StateAnimationConfig c=new StateAnimationConfig();
        XposedBridge.call(RecentsAtomicAnimationFactory.class,"prepareForAtomicAnimation",
                new Class<?>[]{BaseState.class,BaseState.class,StateAnimationConfig.class},f,new Object[]{from,to,c},p->{
                    c.duration=300;java.util.Arrays.fill(c.mInterpolators,OVERSHOOT); // Native factory overwrites config first.
                });
        check(c.duration==(changed?450:300),"pause-time overview entry duration");
        if(changed)check(c.mInterpolators[6]==c.mInterpolators[7] && c.mInterpolators[7]==c.mInterpolators[8],"card transforms share one precomputed phase table for the same native curve");
        for(int i=0;i<c.mInterpolators.length;i++){
            boolean card=i==6||i==7||i==8;Interpolator curve=c.mInterpolators[i];
            if(changed && card){
                check(curve.getInterpolation(.4f)>.7f && curve.getInterpolation(.4f)<1f,"all card transforms are still extending before the allocated peak");
                near(curve.getInterpolation(0),OVERSHOOT.getInterpolation(0),"card keeps its native start");
                near(curve.getInterpolation(1),OVERSHOOT.getInterpolation(1),"card keeps its native endpoint");
                near(curve.getInterpolation(.6f),NATIVE_PEAK,"original overshoot peak occurs at 270ms");
                near(curve.getInterpolation(.8f),(NATIVE_PEAK+1f)/2,"half the return is still visible halfway through its 180ms interval");
            }else check(curve==OVERSHOOT,"unrelated curve identity retained");
        }
        return c;
    }
    public static void main(String[] args)throws Throwable {
        CardEntryPhase phase=CardEntryPhase.forCurve(OVERSHOOT);
        check(phase!=null,"native rebounding curve is supported");
        near(phase.getInterpolation(-1),0,"time begins at zero");near(phase.getInterpolation(2),1,"time ends at one");
        float previousPhase=-1,previousValue=0;
        for(int i=0;i<=4500;i++){
            float t=i/4500f,nativePhase=phase.getInterpolation(t),value=OVERSHOOT.getInterpolation(nativePhase);
            check(nativePhase>=previousPhase-.00001f,"native phase never reverses at "+i+": "+previousPhase+" -> "+nativePhase);
            check(nativePhase>=0 && nativePhase<=1,"native phase remains inside the original trajectory");
            check(Math.abs(value-previousValue)<.002f,"card motion remains continuous through the phase boundary");
            if(i<=2700)check(value>=previousValue-.00001f,"extension has no intermediate rebound");
            else check(value<=previousValue+.00001f,"return has no second pop");
            previousPhase=nativePhase;previousValue=value;
        }
        near(OVERSHOOT.getInterpolation(phase.getInterpolation(.6f)),NATIVE_PEAK,"270ms reaches the full native overshoot");
        near(OVERSHOOT.getInterpolation(phase.getInterpolation(.8f)),(1f+NATIVE_PEAK)/2,"360ms is halfway through return travel");
        float late=OVERSHOOT.getInterpolation(phase.getInterpolation(.9f));
        check(late>1+(NATIVE_PEAK-1)*.05f && late<1+(NATIVE_PEAK-1)*.2f,"return keeps visible motion into its final quarter");
        check(CardEntryPhase.forCurve(t->t)==null,"non-rebounding curve remains native");
        check(CardEntryPhase.forCurve(t->Float.NaN)==null,"invalid curve is ignored");
        RecentsEntryTiming.install(RecentsEntryTimingTest.class.getClassLoader());
        settle(GestureEndTarget.RECENTS,450);
        for(GestureEndTarget t:new GestureEndTarget[]{GestureEndTarget.HOME,GestureEndTarget.LAST_TASK,GestureEndTarget.NEW_TASK,GestureEndTarget.ALL_APPS,null})settle(t,220);
        AbsSwipeUpHandler h=new AbsSwipeUpHandler();h.mGestureState.target=GestureEndTarget.RECENTS;
        Factory f=new Factory(h.mRecentsView);
        handler(h,p->{check(attach(f,true,true).played==450,"final caller-written card duration is replaced before start");
            check(helper().played==450,"native transform helper matches attachment");});
        check(helper().played==300,"scope removed after native return");
        check(attach(f,true,true).played==300,"unscoped attachment untouched");
        handler(h,p->{check(attach(f,false,true).played==300,"card detachment untouched");
            check(attach(f,true,false).played==0,"instant attachment stays instant");
            check(attach(new Factory(new View()),true,true).played==300,"another container attachment untouched");});
        h.mGestureState.target=null;h.mHasMotionEverBeenPaused=true;
        handler(h,p->check(attach(f,true,true).played==450,"paused recents intent before release uses same timing"));
        h.mIsLikelyToStartNewTask=true;
        handler(h,p->check(attach(f,true,true).played==300,"uncommitted quick switch untouched"));
        h.mIsLikelyToStartNewTask=false;h.mHasMotionEverBeenPaused=false;
        handler(h,p->check(helper().played==300,"unpaused gesture untouched"));
        for(GestureEndTarget t:new GestureEndTarget[]{GestureEndTarget.HOME,GestureEndTarget.LAST_TASK,GestureEndTarget.NEW_TASK}){
            h.mGestureState.target=t;h.mHasMotionEverBeenPaused=true;
            handler(h,p->{check(attach(f,true,true).played==300,"other committed target untouched");check(helper().played==300,"other helper untouched");});
        }
        h.mGestureState.target=GestureEndTarget.RECENTS;
        try{handler(h,p->{throw new IllegalStateException("native cancelled");});}catch(IllegalStateException expected){}
        check(helper().played==300,"scope removed on native failure");
        handler(h,p->{AbsSwipeUpHandler other=new AbsSwipeUpHandler();other.mGestureState.target=GestureEndTarget.NEW_TASK;
            handler(other,q->check(helper().played==300,"nested unrelated handler isolated"));
            check(helper().played==450,"parent scope restored after nested handler");});
        home(new NoButtonNavbarToOverviewTouchController(),450);
        NoButtonNavbarToOverviewTouchController c=new NoButtonNavbarToOverviewTouchController();c.mMotionPauseDetector.paused=false;home(c,80);
        c=new NoButtonNavbarToOverviewTouchController();c.mReachedOverview=false;home(c,80);
        c=new NoButtonNavbarToOverviewTouchController();c.mStartedOverview=false;home(c,80);
        NoButtonNavbarToOverviewTouchController paused=new NoButtonNavbarToOverviewTouchController();
        // Motion pause happens before these flags, so onDragEnd alone cannot cover entry.
        paused.mStartedOverview=false;paused.mReachedOverview=false;
        StateAnimationConfig[] posted=new StateAnimationConfig[1];
        pause(paused,p->{
            posted[0]=prepare(paused,LauncherState.HINT_STATE,LauncherState.OVERVIEW,false,true);
            prepare(paused,LauncherState.NORMAL,LauncherState.OVERVIEW,false,true);
            prepare(paused,LauncherState.HINT_STATE_TWO_BUTTON,LauncherState.OVERVIEW,false,true);
            prepare(paused,LauncherState.ALL_APPS,LauncherState.OVERVIEW,false,false);
            prepare(paused,LauncherState.OVERVIEW,LauncherState.NORMAL,false,false);
            prepare(paused,LauncherState.OVERVIEW,LauncherState.OVERVIEW,false,false);
            prepare(paused,LauncherState.HINT_STATE,LauncherState.OVERVIEW,true,false);
        });
        check(posted[0].duration==450,"posted native animation retains timing after pause scope exits");
        near(posted[0].mInterpolators[7].getInterpolation(.6f),NATIVE_PEAK,"posted native card retains the new extension/return split");
        prepare(paused,LauncherState.HINT_STATE,LauncherState.OVERVIEW,false,false);
        NoButtonNavbarToOverviewTouchController empty=new NoButtonNavbarToOverviewTouchController();empty.mCurrentAnimation=null;
        pause(empty,p->prepare(empty,LauncherState.HINT_STATE,LauncherState.OVERVIEW,false,false));
        try{pause(paused,p->{throw new IllegalStateException("cancelled hint");});}catch(IllegalStateException expected){}
        prepare(paused,LauncherState.HINT_STATE,LauncherState.OVERVIEW,false,false);
        FeatureConfig.active=false;settle(GestureEndTarget.RECENTS,220);
        handler(h,p->check(attach(f,true,true).played==300,"disabled dock timing untouched"));home(new NoButtonNavbarToOverviewTouchController(),80);
        pause(paused,p->prepare(paused,LauncherState.HINT_STATE,LauncherState.OVERVIEW,false,false));
        System.out.println("Recents entry timing: "+checks+" checks passed");
    }
}
