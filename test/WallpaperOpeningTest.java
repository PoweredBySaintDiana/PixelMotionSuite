package dev.pixelmotion.a11.motion;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;

public final class WallpaperOpeningTest {
    static final class Surface implements WallpaperOpening.Surface {
        final Object owner=new Object();float depth,nativeZoom,last;int writes;
        public Object key(){return owner;}
        public float stateDepth(){return depth;}
        public float zoom(){return nativeZoom;}
        public void submit(float value){last=value;writes++;}
    }
    static void equal(float a,float b){if(Math.abs(a-b)>.0001)throw new AssertionError(a+" != "+b);}
    static ObjectAnimator prepare(AnimatorSet parent,Surface surface)throws Exception {
        WallpaperOpening.attach(parent,surface);
        ObjectAnimator child=(ObjectAnimator)parent.getChildAnimations().get(0);
        if(child.getDuration()!=450||child.getStartDelay()!=0)throw new AssertionError("wrong R timing");
        return child;
    }
    public static void main(String[] args)throws Throwable {
        Surface surface=new Surface();AnimatorSet parent=new AnimatorSet();parent.setStartDelay(32);
        ObjectAnimator opening=prepare(parent,surface);parent.start();opening.sample(225);
        equal(.5f,surface.last);equal(0,surface.depth);
        if(parent.getStartDelay()!=32)throw new AssertionError("window lead-in modified");
        equal(.5f,WallpaperOpening.include(surface.owner,0,0));
        // Native callback during the launch must not jump the wallpaper back.
        equal(.9f,WallpaperOpening.include(surface.owner,0,.9f));
        opening.sample(450);equal(1,surface.last);
        equal(1,WallpaperOpening.include(surface.owner,0,0));
        int writes=surface.writes;opening.sample(600);if(surface.writes!=writes)throw new AssertionError("idle writes");
        WallpaperOpening.destroy(surface.owner);equal(0,WallpaperOpening.include(surface.owner,0,0));
        // Explicit cancellation restores the native zoom once.
        parent=new AnimatorSet();opening=prepare(parent,surface);parent.start();opening.sample(225);
        parent.cancel();equal(0,surface.last);
        writes=surface.writes;opening.sample(400);if(surface.writes!=writes)throw new AssertionError("cancelled writes");
        // A home/overview depth update takes ownership without resetting its frame.
        parent=new AnimatorSet();opening=prepare(parent,surface);parent.start();opening.sample(150);
        writes=surface.writes;surface.depth=.35f;
        equal(.5f,WallpaperOpening.include(surface.owner,surface.depth,.5f));
        if(surface.writes!=writes||opening.isStarted())throw new AssertionError("native takeover fought launch");
        // Reopening mid-launch continues from the current visible zoom.
        surface.depth=0;parent=new AnimatorSet();opening=prepare(parent,surface);parent.start();opening.sample(225);
        AnimatorSet second=new AnimatorSet();ObjectAnimator next=prepare(second,surface);second.start();
        equal(.5f,surface.last);if(opening.isStarted())throw new AssertionError("old opening still running");
        next.sample(225);equal(.75f,surface.last);
        surface.nativeZoom=.9f;next.sample(250);equal(.9f,surface.last);
        WallpaperOpening.destroy(surface.owner);if(next.isStarted())throw new AssertionError("destroy leaked opening");
        writes=surface.writes;next.sample(400);if(surface.writes!=writes)throw new AssertionError("destroyed writes");
        // Joining an already running animation must leave it alone.
        parent=new AnimatorSet();parent.start();WallpaperOpening.attach(parent,surface);
        if(!parent.getChildAnimations().isEmpty())throw new AssertionError("late attachment");
        WallpaperOpening.install(WallpaperOpeningTest.class.getClassLoader(), launcher -> surface);
        com.android.launcher3.QuickstepTransitionManager$7 frame=new com.android.launcher3.QuickstepTransitionManager$7();
        frame.frame();
        equal(100,frame.submittedBlur);equal(100,frame.mBlurRadius.value);
        frame.transaction.surface(new android.view.SurfaceControl());
        if(frame.transaction.last.crop!=null)throw new AssertionError("unrelated blur cropped");
        frame.fail=true;
        try {frame.frame();throw new AssertionError("expected frame cancellation");}catch(IllegalStateException expected){}
        frame.transaction.surface(frame.val$scrimLayer);
        if(frame.transaction.last.crop!=null)throw new AssertionError("scrim geometry changed");
        equal(100,frame.mBlurRadius.value);
        frame.fail=false;frame.val$v=null;frame.frame();
        if(frame.transaction.last.crop!=null)throw new AssertionError("unrecognized launch cropped");
        equal(100,frame.submittedBlur);
        System.out.println("Opening wallpaper: R timing/curve, shared delay, native precedence, cancellation, takeover, repeat launch, teardown and idle checks passed");
    }
}
