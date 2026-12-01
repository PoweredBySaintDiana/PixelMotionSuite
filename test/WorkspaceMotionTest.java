package dev.pixelmotion.a11.motion;

import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import java.util.Arrays;

public final class WorkspaceMotionTest {
    private static int checks;

    private static void near(float actual, float expected) {
        checks++;
        if (Math.abs(actual - expected) > .002f)
            throw new AssertionError("check " + checks + ": " + actual + " vs " + expected);
    }

    private static void check(boolean value) {
        checks++;
        if (!value) throw new AssertionError("check " + checks);
    }

    private static ValueAnimator first() { return (ValueAnimator) AnimatorSet.latest.children.get(0); }

    public static void main(String[] args) throws Exception {
        for(float density:new float[]{1f,2f,3f,4f}){
            float last=0;
            for(float speed:new float[]{0f,1f,3f,6f,12f,22f}){
                float base=60*density*(.2f+.9f*speed/22);
                float dock=WorkspaceSink.dockDistance(base,density,true);
                near(WorkspaceSink.dockDistance(base,density,false),base);
                check(dock>=base*1.35f+10*density-.001f);
                check(dock>=base*1.8f-.001f && dock>last);
                last=dock;
            }
        }
        WorkspaceMotion.install();
        Context context = new Context();
        WorkspaceMotion motion = new WorkspaceMotion(WorkspaceMotionTest.class.getClassLoader());
        View view = new View();
        view.setTranslationY(23f);
        int[] clips = {0};
        Runnable acquire = () -> clips[0]++;
        Runnable release = () -> clips[0]--;

        motion.animate(context, Arrays.asList(view), Arrays.asList(90f), Arrays.asList(15L), true, acquire, release);
        near(view.y, 23f);
        check(first().delay == 15);
        first().sample(85);
        float before = view.y;
        ValueAnimator old = first();
        motion.animate(context, Arrays.asList(view), Arrays.asList(90f), Arrays.asList(15L), false, acquire, release);
        near(view.y, before);
        check(first().velocity < -1);
        check(first().delay == 0 && clips[0] == 1);
        for (android.animation.AnimatorListenerAdapter callback : old.listeners) callback.onAnimationEnd(old);
        near(view.y, before);

        // A native state/layout update while a module spring runs must survive its completion.
        view.setTranslationY(47f);
        near(view.y - 47f, before - 23f);
        first().sample(60);
        AnimatorSet.latest.end();
        near(view.y, 47f);
        check(!motion.active() && !motion.raised() && clips[0] == 0);

        // Revealing the desktop without a prior launch may seed its covered start.
        motion.animate(context, Arrays.asList(view), Arrays.asList(80f), Arrays.asList(0L), false, acquire, release);
        near(view.y, -33f);
        first().sample(50);
        before = view.y;
        motion.animate(context, Arrays.asList(view), Arrays.asList(80f), Arrays.asList(0L), true, acquire, release);
        near(view.y, before);
        check(first().velocity > 1);
        AnimatorSet.latest.end();
        near(view.y, -33f);

        // A page switch releases the old page and retains the dock's current offset.
        View next = new View();
        next.setTranslationY(11);
        motion.animate(context, Arrays.asList(next), Arrays.asList(80f), Arrays.asList(0L), true, acquire, release);
        near(view.y, 47f);
        near(next.y, 11f);
        first().sample(70);
        before = next.y;
        motion.settle(context);
        near(next.y, before);
        check(clips[0] == 1);
        AnimatorSet.latest.end();
        near(next.y, 11f);
        check(clips[0] == 0);

        // A completed app opening must keep its full return travel, even after a long drag.
        motion.animate(context, Arrays.asList(view), Arrays.asList(90f), Arrays.asList(0L), true, acquire, release);
        AnimatorSet.latest.end();
        near(view.y, 47f - 90f);
        check(!motion.active() && motion.raised());
        motion.returnToHome(context, Arrays.asList(view), Arrays.asList(60f), Arrays.asList(0L), acquire, release);
        near(view.y, 47f - 60f);
        first().sample(100);
        check(view.y > 47f - 60f && view.y < 47f);
        ValueAnimator returning = first();
        before = view.y;
        motion.settle(context);
        near(view.y, before);
        check(first() == returning);
        AnimatorSet.latest.end();
        near(view.y, 47f);
        check(!motion.raised() && clips[0] == 0);

        // A generic HOME return finishes before desktop focus arrives. Late recovery
        // must neither seed a second descent nor create another animator.
        AnimatorSet completed = AnimatorSet.latest;
        motion.settle(context);
        near(view.y, 47f);
        check(AnimatorSet.latest == completed && !motion.active() && clips[0] == 0);

        // A stronger release has a different starting distance, not the fixed launch lift.
        motion.animate(context, Arrays.asList(view), Arrays.asList(90f), Arrays.asList(0L), true, acquire, release);
        AnimatorSet.latest.end();
        motion.returnToHome(context, Arrays.asList(view), Arrays.asList(130f), Arrays.asList(0L), acquire, release);
        near(view.y, 47f - 130f);
        first().sample(100);
        before = view.y;
        returning = first();
        motion.returnToHome(context, Arrays.asList(view), Arrays.asList(50f), Arrays.asList(0L), acquire, release);
        near(view.y, before);
        check(first() != returning && first().velocity > 1f);
        AnimatorSet.latest.end();
        near(view.y, 47f);
        check(clips[0] == 0);

        // A rapid close during the launch rise must retain the current pose and velocity.
        motion.animate(context, Arrays.asList(view), Arrays.asList(90f), Arrays.asList(0L), true, acquire, release);
        first().sample(70);
        before = view.y;
        motion.returnToHome(context, Arrays.asList(view), Arrays.asList(130f), Arrays.asList(0L), acquire, release);
        near(view.y, before);
        check(first().velocity < -1f);
        AnimatorSet.latest.end();
        near(view.y, 47f);
        check(clips[0] == 0);

        // Rapid successive reversals must never accumulate offsets or leave child rows shifted.
        for (int i = 0; i < 60; i++) {
            motion.animate(context, Arrays.asList(view, next), Arrays.asList(90f, 20f),
                    Arrays.asList(0L, 15L), (i & 1) == 0, acquire, release);
            for (android.animation.Animator animator : AnimatorSet.latest.children)
                ((ValueAnimator) animator).sample(30);
            check(clips[0] == 1);
        }
        motion.clear();
        near(view.y, 47f);
        near(next.y, 11f);
        check(clips[0] == 0);
        view.setTranslationY(71f);
        near(view.y, 71f);
        // A slow return to Hotseat must visibly exceed the combined page +
        // strongest child-row motion, including after a completed app opening.
        View page=new View(),dock=new View(),row=new View();
        float base=36f,boost=WorkspaceSink.dockDistance(base,3,true);
        motion.animate(context,Arrays.asList(page,dock,row),Arrays.asList(base,base*1.45f,base*.35f),
                Arrays.asList(0L,15L,0L),true,acquire,release);
        AnimatorSet.latest.end();
        motion.returnToHome(context,Arrays.asList(page,dock,row),Arrays.asList(base,boost,base*.35f),
                Arrays.asList(0L,15L,0L),acquire,release);
        near(page.y,-base);near(row.y,-base*.35f);near(dock.y,-boost);
        check(Math.abs(dock.y)>=Math.abs(page.y+row.y)+30f-.001f);
        for(android.animation.Animator a:AnimatorSet.latest.children)((ValueAnimator)a).sample(100);
        check(Math.abs(dock.y)>Math.abs(page.y+row.y));
        float pageBefore=page.y,dockBefore=dock.y,rowBefore=row.y;
        motion.returnToHome(context,Arrays.asList(page,dock,row),Arrays.asList(base,base,base*.35f),
                Arrays.asList(0L,15L,0L),acquire,release);
        near(page.y,pageBefore);near(dock.y,dockBefore);near(row.y,rowBefore);
        AnimatorSet.latest.end();near(page.y,0);near(dock.y,0);near(row.y,0);
        check(clips[0]==0 && !motion.raised());
        System.out.println("PASS: " + checks + " workspace interruption, native layout, page replacement and cleanup assertions");
    }
}
