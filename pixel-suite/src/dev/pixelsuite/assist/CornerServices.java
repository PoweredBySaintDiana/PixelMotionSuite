package dev.pixelsuite.assist;

import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.view.RoundedCorner;
import android.view.View;
import java.lang.ref.WeakReference;

/** External ABI for the unchanged Q corner path and ScreenDecorations methods. */
public final class CornerServices {
    interface AnimationOwner { void running(AnimatorSet set); }
    private static final ThreadLocal<AnimationOwner> OWNER=new ThreadLocal<>();
    private static final ArgbEvaluator EVALUATOR=new ArgbEvaluator();
    public static ArgbEvaluator evaluator() { return EVALUATOR; }
    public static void start(AnimatorSet animation) {
        AnimationOwner owner=OWNER.get();
        if(owner!=null)owner.running(animation);
        animation.start();
    }
    static void begin(AnimationOwner owner) { OWNER.set(owner); }
    static void end() { OWNER.remove(); }

    static Context context(Context host,View root) {
        Resources original=host.getResources();
        WeakReference<View> reference=new WeakReference<>(root);
        Resources resources=new Resources(original.getAssets(),original.getDisplayMetrics(),original.getConfiguration()) {
            @Override public int getDimensionPixelSize(int id) {
                if(id>=0x7efd0101 && id<=0x7efd0103) {
                    View view=reference.get();
                    int position=id==0x7efd0103?RoundedCorner.POSITION_TOP_LEFT:RoundedCorner.POSITION_BOTTOM_LEFT;
                    if(view!=null && view.getRootWindowInsets()!=null) {
                        RoundedCorner corner=view.getRootWindowInsets().getRoundedCorner(position);
                        if(corner!=null)return corner.getRadius();
                    }
                    String name=id==0x7efd0101?"rounded_corner_radius_bottom":id==0x7efd0102?"rounded_corner_radius":"rounded_corner_radius_top";
                    int actual=original.getIdentifier(name,"dimen","android");
                    return actual==0?0:original.getDimensionPixelSize(actual);
                }
                return original.getDimensionPixelSize(id);
            }
        };
        return new ContextWrapper(host) { @Override public Resources getResources(){return resources;} };
    }
    private CornerServices() { }
}
