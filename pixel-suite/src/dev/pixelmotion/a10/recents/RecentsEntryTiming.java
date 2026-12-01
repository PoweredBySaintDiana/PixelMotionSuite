package dev.pixelmotion.a10.recents;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.PointF;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.animation.Interpolator;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import dev.pixelsuite.FeatureConfig;

/** Playback timing for Launcher 907's overview entry, preserving native paths. */
final class RecentsEntryTiming {
    static final long DURATION_MS = 450L;
    private static final int HANDLER = 1, HOME = 2, HOME_PAUSE = 3;
    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<>();

    private RecentsEntryTiming() { }

    static void install(ClassLoader loader) throws Throwable {
        Class<?> handler = Class.forName("com.android.quickstep.AbsSwipeUpHandler", false, loader);
        Class<?> target = Class.forName("com.android.quickstep.GestureState$GestureEndTarget", false, loader);
        XposedBridge.hookMethod(Reflect.method(handler, "animateGestureEnd", float.class, float.class,
                long.class, Interpolator.class, target, PointF.class), new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                if (enabled() && "RECENTS".equals(String.valueOf(p.args[4]))) {
                    p.args[2] = DURATION_MS;
                    trace("gesture settle", DURATION_MS);
                }
            }
        });
        XposedBridge.hookMethod(Reflect.method(handler, "maybeUpdateRecentsAttachedState",
                boolean.class, boolean.class, boolean.class), new ScopedHook() {
            @Override Scope enter(MethodHookParam p) throws Throwable {
                if (!enabled() || !recentsIntent(p.thisObject)) return null;
                Object view = Reflect.get(p.thisObject, "mRecentsView");
                return view instanceof View ? new Scope(HANDLER, (View) view) : null;
            }
        });
        Class<?> manager = Class.forName("com.android.launcher3.statemanager.StateManager", false, loader);
        XposedBridge.hookMethod(Reflect.method(manager, "createStateElementAnimation", int.class, float[].class), new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                Scope scope = CURRENT.get();
                if (scope == null || scope.kind != HANDLER || ((Integer) p.args[0]) != 1) return;
                Object container = Reflect.get(p.thisObject, "mContainer");
                if (Reflect.call(container, "getOverviewPanel") != scope.recents) return;
                float[] values = (float[]) p.args[1];
                // Index 1 animates ADJACENT_PAGE_HORIZONTAL_OFFSET. Only the
                // native attachment endpoint (zero) reveals overview cards.
                scope.card = !p.hasThrowable() && p.getResult() instanceof Animator
                        && values != null && values.length > 0
                        && Math.abs(values[values.length - 1]) <= .001f ? (Animator) p.getResult() : null;
            }
        });
        // The factory writes 300ms AFTER creating its three card animators.
        // Override the final set immediately before start, not the spring's
        // physical duration, damping, or endpoints. Retime only its playback.
        XposedBridge.hookMethod(Reflect.method(AnimatorSet.class, "start"), new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                Scope scope = CURRENT.get();
                if (scope == null || scope.kind != HANDLER) return;
                p.setObjectExtra("pixelEntryStartScope", scope);
                scope.attachmentDepth++;
                AnimatorSet animation = (AnimatorSet) p.thisObject;
                if (scope.card != null && scope.card.getDuration() > 0L
                        && animation.getChildAnimations().contains(scope.card)) {
                    animation.setDuration(DURATION_MS);
                    if (scope.card instanceof ValueAnimator) DockRevealTail.retimeCard((ValueAnimator) scope.card);
                    trace("card attachment", DURATION_MS);
                }
            }
            @Override protected void afterHookedMethod(MethodHookParam p) {
                Scope scope = (Scope) p.getObjectExtra("pixelEntryStartScope");
                if (scope != null) scope.attachmentDepth--;
            }
        });
        // The native helper runs applyScrollAndTransform for the same interval.
        // It is the sole direct ValueAnimator.start in maybeUpdate...; child
        // animations are excluded while their AnimatorSet starts above.
        XposedBridge.hookMethod(Reflect.method(ValueAnimator.class, "start"), new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                Scope scope = CURRENT.get();
                if (scope == null || scope.kind != HANDLER || scope.helperStarted || scope.attachmentDepth != 0) return;
                scope.helperStarted = true;
                ((ValueAnimator) p.thisObject).setDuration(DURATION_MS);
                trace("card transform helper", DURATION_MS);
            }
        });

        Class<?> home = Class.forName(
                "com.android.launcher3.uioverrides.touchcontrollers.NoButtonNavbarToOverviewTouchController",
                false, loader);
        // In 907 this is onMotionPauseDetected: cancelling the hint synchronously
        // calls goToState(OVERVIEW). Its actual start is posted for a later frame,
        // so configure that animation before it is built, not on finger release.
        XposedBridge.hookMethod(Reflect.method(home, "a", home), new ScopedHook() {
            @Override Scope enter(MethodHookParam p) throws Throwable {
                Object controller = p.args[0];
                if (!enabled() || controller == null || Reflect.get(controller, "mCurrentAnimation") == null) return null;
                Object view = Reflect.get(controller, "mRecentsView");
                return view instanceof View ? new Scope(HOME_PAUSE, (View) view) : null;
            }
        });
        XposedBridge.hookMethod(Reflect.method(home, "onDragEnd", float.class), new ScopedHook() {
            @Override Scope enter(MethodHookParam p) throws Throwable {
                if (!enabled() || !Boolean.TRUE.equals(Reflect.get(p.thisObject, "mStartedOverview"))
                        || !Boolean.TRUE.equals(Reflect.get(p.thisObject, "mReachedOverview"))
                        || !Boolean.TRUE.equals(Reflect.call(Reflect.get(p.thisObject, "mMotionPauseDetector"), "isPaused"))) return null;
                Object view = Reflect.get(p.thisObject, "mRecentsView");
                return view instanceof View ? new Scope(HOME, (View) view) : null;
            }
        });
        XposedBridge.hookMethod(Reflect.method(ViewPropertyAnimator.class, "setDuration", long.class), new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                Scope scope = CURRENT.get();
                if (scope != null && scope.kind == HOME && scope.recents.animate() == p.thisObject) {
                    p.args[0] = DURATION_MS;
                    trace("home card settle", DURATION_MS);
                }
            }
        });
        Class<?> base = Class.forName("com.android.launcher3.statemanager.BaseState", false, loader);
        Class<?> config = Class.forName("com.android.launcher3.states.StateAnimationConfig", false, loader);
        Class<?> atomicFactory = Class.forName("com.android.quickstep.util.RecentsAtomicAnimationFactory", false, loader);
        XposedBridge.hookMethod(Reflect.method(atomicFactory, "prepareForAtomicAnimation", base, base, config), new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                Scope scope = CURRENT.get();
                if (p.hasThrowable() || scope == null || scope.kind != HOME_PAUSE
                        || !isHomeEntryStart(p.args[0]) || !isOverview(p.args[1])) return;
                Object container = Reflect.get(p.thisObject, "container");
                if (Reflect.call(container, "getOverviewPanel") != scope.recents) return;
                Object settings = p.args[2];
                Interpolator[] curves = (Interpolator[]) Reflect.get(settings, "mInterpolators");
                // RecentsViewStateController reads 6=scale, 7=adjacent horizontal
                // offset and 8=secondary translation. Retime the card together;
                // the original overshoot values and native endpoints survive.
                HomeEntryCurve shared = null;
                for (int index : new int[]{6, 7, 8}) {
                    if (curves[index] != null && !(curves[index] instanceof HomeEntryCurve)) {
                        if (shared == null || shared.original != curves[index]) shared = new HomeEntryCurve(curves[index]);
                        if (shared.phase != null) curves[index] = shared;
                    }
                }
                Reflect.field(settings.getClass(), "duration").setLong(settings, DURATION_MS);
                trace("home paused card entry", DURATION_MS);
            }
        });
        XposedBridge.hookMethod(Reflect.method(manager, "createAtomicAnimation", base, base, config), new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws Throwable {
                Scope scope = CURRENT.get();
                if (scope == null || scope.kind != HOME || p.args[0] != p.args[1]
                        || !isOverview(p.args[1])) return;
                Object container = Reflect.get(p.thisObject, "mContainer");
                if (Reflect.call(container, "getOverviewPanel") != scope.recents) return;
                Reflect.field(p.args[2].getClass(), "duration").setLong(p.args[2], DURATION_MS);
                trace("home overview settle", DURATION_MS);
            }
        });
    }

    private static boolean enabled() {
        return FeatureConfig.enabled(FeatureConfig.RECENTS_DOCK, true);
    }

    private static boolean recentsIntent(Object owner) throws Throwable {
        Object target = Reflect.call(Reflect.get(owner, "mGestureState"), "getEndTarget");
        if (target != null) return "RECENTS".equals(target.toString());
        return !Boolean.TRUE.equals(Reflect.get(owner, "mIsLikelyToStartNewTask"))
                && Boolean.TRUE.equals(Reflect.get(owner, "mHasMotionEverBeenPaused"));
    }

    private static boolean isOverview(Object state) throws Throwable {
        if (state == null) return false;
        return Reflect.field(state.getClass(), "OVERVIEW").get(null) == state;
    }

    private static boolean isHomeEntryStart(Object state) throws Throwable {
        if (state == null) return false;
        for (String name : new String[]{"NORMAL", "HINT_STATE", "HINT_STATE_TWO_BUTTON"}) {
            if (Reflect.field(state.getClass(), name).get(null) == state) return true;
        }
        return false;
    }

    private static final class HomeEntryCurve implements Interpolator {
        final Interpolator original;
        final CardEntryPhase phase;
        HomeEntryCurve(Interpolator original) {
            this.original = original;
            phase = CardEntryPhase.forCurve(original);
        }
        @Override public float getInterpolation(float input) {
            return original.getInterpolation(phase == null ? input : phase.getInterpolation(input));
        }
    }

    private static void trace(String stage, long duration) {
        if (RecentsMotion.TRACE) XposedBridge.log("[PixelMotion/Recents] " + stage + " duration=" + duration);
    }

    /** Restore nested scopes even when native code throws or skips its body. */
    private abstract static class ScopedHook extends XC_MethodHook {
        abstract Scope enter(MethodHookParam p) throws Throwable;
        @Override protected void beforeHookedMethod(MethodHookParam p) {
            p.setObjectExtra("pixelEntryPrevious", CURRENT.get());
            Scope scope = null;
            try { scope = enter(p); }
            catch (Throwable error) { XposedBridge.log("[PixelMotion/Recents] Entry timing unavailable: " + error); }
            CURRENT.set(scope);
        }
        @Override protected void afterHookedMethod(MethodHookParam p) {
            Scope previous = (Scope) p.getObjectExtra("pixelEntryPrevious");
            if (previous == null) CURRENT.remove(); else CURRENT.set(previous);
        }
    }

    private static final class Scope {
        final int kind;
        final View recents;
        Animator card;
        int attachmentDepth;
        boolean helperStarted;
        Scope(int kind, View recents) { this.kind = kind; this.recents = recents; }
    }
}
