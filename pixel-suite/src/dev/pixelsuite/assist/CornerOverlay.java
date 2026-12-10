package dev.pixelsuite.assist;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Non-interactive overlay; it never reserves navigation insets or handles input. */
final class CornerOverlay extends FrameLayout implements CornerServices.AnimationOwner {
    final View left,right;
    private final Object animations;
    private final Method fade;
    private final Method updateDarkness;
    private AnimatorSet leftAnimation,rightAnimation;
    private View animating;
    private boolean shown;
    private float darkness;
    private final int side;

    CornerOverlay(Context host,View root) throws ReflectiveOperationException {
        super(host);
        setClipChildren(false);setClipToPadding(false);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        setClickable(false);setFocusable(false);
        Context context=CornerServices.context(host,root);
        ClassLoader loader=CornerOverlay.class.getClassLoader();
        Class<?> corner=Class.forName("dev.pixelsuite.assist.ported.CornerHandleView",true,loader);
        updateDarkness=corner.getMethod("updateDarkness",float.class);
        Constructor<?> ctor=corner.getConstructor(Context.class,android.util.AttributeSet.class);
        left=(View)ctor.newInstance(context,null);right=(View)ctor.newInstance(context,null);
        // The old theme ABI is adapted, but lockscreen handles are always light.
        for(View view:new View[]{left,right}) {
            Field light=corner.getDeclaredField("mLightColor");light.setAccessible(true);light.setInt(view,0xffffffff);
            Field dark=corner.getDeclaredField("mDarkColor");dark.setAccessible(true);dark.setInt(view,0xff000000);
            updateDarkness.invoke(view,0f);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            view.setClickable(false);view.setFocusable(false);
            view.setVisibility(View.INVISIBLE);
        }
        // Original rotation assignments for logical bottom-left / bottom-right.
        left.setRotation(270);right.setRotation(180);
        int radius=context.getResources().getDimensionPixelSize(0x7efd0101);
        side=Math.max(dp(36),radius+dp(8));
        addView(left,new FrameLayout.LayoutParams(side,side));
        addView(right,new FrameLayout.LayoutParams(side,side));
        Class<?> type=Class.forName("dev.pixelsuite.assist.ported.HandleAnimations",true,loader);
        animations=type.getConstructor().newInstance();
        fade=type.getDeclaredMethod("fade",View.class,boolean.class,boolean.class);fade.setAccessible(true);
    }

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        left.layout(0,Math.max(0,getHeight()-side),side,getHeight());
        right.layout(Math.max(0,getWidth()-side),Math.max(0,getHeight()-side),getWidth(),getHeight());
    }

    void fit(int width,int height) {
        measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));
        layout(0,0,width,height);
    }

    void darkness(float intensity)throws ReflectiveOperationException {
        if(darkness==intensity)return;darkness=intensity;
        for(View view:new View[]{left,right})updateDarkness.invoke(view,intensity);
    }

    void visible(boolean visible) throws ReflectiveOperationException {
        if(shown==visible)return;
        shown=visible;
        stop();
        for(View view:new View[]{left,right}) {
            view.animate().cancel();
            if(visible) {
                animating=view;CornerServices.begin(this);
                try { fade.invoke(animations,view,true,view==left); }
                finally { CornerServices.end();animating=null; }
            } else {
                // Do not leave the Q hide fade drawing over an unlocked app/AOD.
                view.setAlpha(0);view.setVisibility(View.INVISIBLE);
            }
        }
    }

    @Override public void running(AnimatorSet set) {
        if(animating==left)leftAnimation=set;else if(animating==right)rightAnimation=set;
        set.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                if(leftAnimation==animation)leftAnimation=null;
                if(rightAnimation==animation)rightAnimation=null;
            }
        });
    }

    void stop() {
        AnimatorSet a=leftAnimation,b=rightAnimation;leftAnimation=null;rightAnimation=null;
        if(a!=null)a.cancel();if(b!=null)b.cancel();
        left.animate().cancel();right.animate().cancel();
    }
    boolean shown() { return shown; }
    boolean animating() { return leftAnimation!=null || rightAnimation!=null; }
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
}
