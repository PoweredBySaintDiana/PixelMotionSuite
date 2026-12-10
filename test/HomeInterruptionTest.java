package dev.pixelmotion.a11.motion;

import android.util.FloatProperty;
import android.view.MotionEvent;
import com.android.launcher3.Launcher;
import com.android.launcher3.uioverrides.QuickstepLauncher;
import com.android.launcher3.LauncherState;
import com.android.launcher3.LauncherAnimUtils;
import com.android.launcher3.QuickstepTransitionManager;
import com.android.launcher3.views.FloatingIconView;
import com.android.launcher3.views.FloatingIconView$$ExternalSyntheticLambda4;
import com.android.launcher3.views.ListenerView;
import com.android.launcher3.statemanager.BaseState;
import com.android.quickstep.util.ScalingWorkspaceRevealAnim;
import com.android.quickstep.LauncherSwipeHandlerV2;
import de.robv.android.xposed.XposedBridge;

public final class HomeInterruptionTest {
    private static int checks;

    private static void check(boolean value) {
        if (!value) throw new AssertionError("check " + checks);
        checks++;
    }

    private static ListenerView listener(FloatingIconView icon) {
        ListenerView listener = new ListenerView();
        FloatingIconView$$ExternalSyntheticLambda4 callback = new FloatingIconView$$ExternalSyntheticLambda4();
        callback.c = icon;
        listener.mCloseListener = callback;
        return listener;
    }

    private static Object touch(ListenerView listener, int action) throws Throwable {
        de.robv.android.xposed.XC_MethodHook.MethodHookParam call = XposedBridge.fire(listener, "onControllerInterceptTouchEvent",
                new Class<?>[]{MotionEvent.class}, new MotionEvent(action));
        return call.skip ? call.getResult() : null;
    }

    public static void main(String[] args) throws Throwable {
        HomeInterruption.install(HomeInterruptionTest.class.getClassLoader());
        QuickstepLauncher launcher = new QuickstepLauncher();
        FloatingIconView icon = new FloatingIconView();
        icon.mLauncher = launcher;
        ListenerView listener = listener(icon);
        check(Boolean.FALSE.equals(touch(listener, MotionEvent.ACTION_DOWN)));
        check(!listener.isOpen() && icon.finishes == 0 && Motion.settled == 1);
        QuickstepTransitionManager launch = new QuickstepTransitionManager();
        launch.mLauncher = new Launcher();
        Class<?>[] options = {android.view.View.class, com.android.launcher3.model.data.ItemInfo.class};
        XposedBridge.fire(launch, "getActivityLaunchOptions", options, icon, null);
        check(icon.finishes == 0);
        launch.mLauncher = launcher;
        XposedBridge.fire(launch, "getActivityLaunchOptions", options, icon, null);
        check(icon.finishes == 1);

        icon = new FloatingIconView();
        icon.mLauncher = launcher;
        icon.mIsOpening = true;
        listener = listener(icon);
        check(touch(listener, 0) == null && listener.isOpen());
        icon.mIsOpening = false;
        launcher.mStateManager.mState = LauncherState.OVERVIEW;
        check(touch(listener, 0) == null);
        launcher.mStateManager.mState = LauncherState.NORMAL;
        check(touch(listener, 2) == null);
        check(Boolean.FALSE.equals(touch(listener, 0)));
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.BACKGROUND_APP);
        check(icon.finishes == 0);
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.OVERVIEW);
        check(icon.finishes == 1);

        // Horizontal paging remains NORMAL: it must explicitly release closing
        // icon ownership, without changing simple touches or native page state.
        launcher.mStateManager.mState=LauncherState.NORMAL;
        com.android.launcher3.Workspace workspace=new com.android.launcher3.Workspace(launcher);workspace.focus=true;
        int[] handoffs={0};
        WorkspacePageInterruption.install(HomeInterruptionTest.class.getClassLoader(),activity->{check(activity==launcher);handoffs[0]++;HomeInterruption.finishForPage(activity,launcher.mHotseat);});
        FloatingIconView pageIcon=new FloatingIconView();pageIcon.mLauncher=launcher;ListenerView pageListener=listener(pageIcon);
        check(Boolean.FALSE.equals(touch(pageListener,0))&&pageIcon.finishes==0);
        FloatingIconView dockIcon=new FloatingIconView();dockIcon.mLauncher=launcher;
        dockIcon.mOriginalIcon=new android.view.View();dockIcon.mOriginalIcon.parent=launcher.mHotseat;
        check(Boolean.FALSE.equals(touch(listener(dockIcon),0)));
        XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);
        check(handoffs[0]==0&&pageIcon.finishes==0); // no accepted drag
        workspace.mIsBeingDragged=true;workspace.scroll=83;
        int nativeCalls=workspace.calls;
        XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);
        check(handoffs[0]==1&&pageIcon.finishes==1&&workspace.calls==nativeCalls+1&&workspace.scroll==83);
        check(dockIcon.finishes==0);
        check(workspace.transitions==1); // native transition already active
        XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);
        check(handoffs[0]==2&&pageIcon.finishes==1); // repeated callbacks cannot finish twice
        FloatingIconView otherIcon=new FloatingIconView();otherIcon.mLauncher=new Launcher();touch(listener(otherIcon),0);
        XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);check(otherIcon.finishes==0);
        int count=handoffs[0];workspace.focus=false;XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);check(handoffs[0]==count);
        workspace.focus=true;launcher.mStateManager.mState=LauncherState.OVERVIEW;XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);check(handoffs[0]==count);
        launcher.mStateManager.mState=LauncherState.BACKGROUND_APP;XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);check(handoffs[0]==count);
        launcher.mStateManager.mState=LauncherState.NORMAL;Motion.ui=false;XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);check(handoffs[0]==count);Motion.ui=true;
        com.android.launcher3.PagedView recents=new com.android.launcher3.PagedView();recents.focus=true;recents.mIsBeingDragged=true;
        XposedBridge.fire(recents,"pageBeginTransition",new Class<?>[0]);check(handoffs[0]==count);
        FloatingIconView openingIcon=new FloatingIconView();openingIcon.mLauncher=launcher;openingIcon.mIsOpening=true;
        check(touch(listener(openingIcon),0)==null);XposedBridge.fire(workspace,"pageBeginTransition",new Class<?>[0]);check(openingIcon.finishes==0);
        XposedBridge.fire(launcher,"onStateSetStart",new Class<?>[]{BaseState.class},LauncherState.OVERVIEW);
        check(dockIcon.finishes==1);

        RevealScaleCleanup.install(HomeInterruptionTest.class.getClassLoader());
        launcher.mStateManager.mState = LauncherState.NORMAL;
        ScalingWorkspaceRevealAnim first = new ScalingWorkspaceRevealAnim();
        first.launcher = launcher;
        FloatProperty reveal = LauncherAnimUtils.WORKSPACE_SCALE_PROPERTY_FACTORY.get(2);
        FloatProperty state = LauncherAnimUtils.WORKSPACE_SCALE_PROPERTY_FACTORY.get(3);
        FloatProperty dock = LauncherAnimUtils.HOTSEAT_SCALE_PROPERTY_FACTORY.get(2);
        state.setValue(launcher.mWorkspace, .75f);
        reveal.setValue(launcher.mWorkspace, .86f);
        dock.setValue(launcher.mHotseat, .92f);
        XposedBridge.fire(first, "start", new Class<?>[0]);
        first.animation.mAnim.end();
        check((Float) reveal.get(launcher.mWorkspace) == 1f);
        check((Float) dock.get(launcher.mHotseat) == 1f);
        check((Float) state.get(launcher.mWorkspace) == .75f);
        XposedBridge.fire(first, "start", new Class<?>[0]);
        ScalingWorkspaceRevealAnim second = new ScalingWorkspaceRevealAnim();
        second.launcher = launcher;
        XposedBridge.fire(second, "start", new Class<?>[0]);
        reveal.setValue(launcher.mWorkspace, .89f);
        first.animation.mAnim.end();
        check((Float) reveal.get(launcher.mWorkspace) == .89f);
        second.animation.mAnim.end();
        check((Float) reveal.get(launcher.mWorkspace) == 1f);
        check((Float) state.get(launcher.mWorkspace) == .75f);
        XposedBridge.fire(second, "start", new Class<?>[0]);
        launcher.mStateManager.mState = LauncherState.OVERVIEW;
        reveal.setValue(launcher.mWorkspace, .8f);
        second.animation.mAnim.end();
        check((Float) reveal.get(launcher.mWorkspace) == .8f);

        WorkspaceReturn.install(HomeInterruptionTest.class.getClassLoader());
        int[] starts = {0};
        float[] speed = {0};
        boolean[] dockTarget = {false};
        LauncherSwipeHandlerV2 swipe = new LauncherSwipeHandlerV2();
        swipe.mContainer = launcher;
        WorkspaceReturn.installHomeAnimation(HomeInterruptionTest.class.getClassLoader(), (activity, velocity, target) -> {
            check(activity == launcher);
            starts[0]++; speed[0] = velocity;
            dockTarget[0] = target;
        });
        LauncherSwipeHandlerV2.GenericHome generic = new LauncherSwipeHandlerV2.GenericHome();
        generic.this$0 = swipe;
        // Drawer and app-to-app navigation can return without a desktop icon/sibling spring.
        // Start restoring at the same committed HOME event as an icon return, before focus returns.
        launcher.layer.focus = false;
        XposedBridge.fire(generic, "playAtomicAnimation", new Class<?>[]{float.class}, -6f);
        check(generic.playing && starts[0] == 1 && speed[0] == -6f);
        check(!dockTarget[0]);
        XposedBridge.fire(generic, "playAtomicAnimation", new Class<?>[]{float.class}, -18f);
        check(starts[0] == 2 && speed[0] == -18f);
        LauncherSwipeHandlerV2.FloatingHome floating = new LauncherSwipeHandlerV2.FloatingHome();
        floating.this$0 = swipe;
        XposedBridge.fire(floating, "playAtomicAnimation", new Class<?>[]{float.class}, -10f);
        check(starts[0] == 3 && speed[0] == -10f);
        check(!dockTarget[0]);
        // Use the current HOME target, regardless of where the old app launch
        // originated. Nested Hotseat icon containers are common on Launcher 907.
        com.android.quickstep.LauncherSwipeHandlerV2$3 iconReturn=new com.android.quickstep.LauncherSwipeHandlerV2$3();
        iconReturn.this$0=swipe;
        android.view.View row=new android.view.View();row.parent=launcher.mHotseat;
        android.view.View targetIcon=new android.view.View();targetIcon.parent=row;iconReturn.val$workspaceView=targetIcon;
        XposedBridge.fire(iconReturn,"playAtomicAnimation",new Class<?>[]{float.class},-2f);
        check(dockTarget[0] && speed[0]==-2f);
        targetIcon.parent=launcher.mWorkspace;
        XposedBridge.fire(iconReturn,"playAtomicAnimation",new Class<?>[]{float.class},-14f);
        check(!dockTarget[0] && speed[0]==-14f);
        targetIcon.parent=null;
        XposedBridge.fire(iconReturn,"playAtomicAnimation",new Class<?>[]{float.class},-4f);
        check(!dockTarget[0]);
        iconReturn.val$workspaceView=null;
        XposedBridge.fire(iconReturn,"playAtomicAnimation",new Class<?>[]{float.class},-4f);
        check(!dockTarget[0]);
        XposedBridge.fire(generic,"playAtomicAnimation",new Class<?>[]{float.class},-8f);
        check(!dockTarget[0]);
        int completedStarts=starts[0];
        swipe.mContainer = null;
        XposedBridge.fire(generic, "playAtomicAnimation", new Class<?>[]{float.class}, -6f);
        swipe.mContainer = new Object();
        XposedBridge.fire(generic, "playAtomicAnimation", new Class<?>[]{float.class}, -6f);
        check(starts[0] == completedStarts);
        swipe.mContainer = launcher;
        Motion.ui = false;
        XposedBridge.fire(generic, "playAtomicAnimation", new Class<?>[]{float.class}, -6f);
        check(starts[0] == completedStarts);
        Motion.ui = true;
        generic.fail = true;
        XposedBridge.fire(generic, "playAtomicAnimation", new Class<?>[]{float.class}, -6f);
        check(starts[0] == completedStarts);
        int settled = Motion.settled;
        launcher.mStateManager.mState = LauncherState.NORMAL;
        launcher.layer.focus = false;
        // Launcher resumes and prepares NORMAL/OVERVIEW behind a still-dragged app.
        // None of those events may consume the raised desktop's return animation.
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.NORMAL);
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.OVERVIEW);
        XposedBridge.fire(launcher.layer, "proxyTouchEvent", new Class<?>[]{MotionEvent.class, boolean.class}, new MotionEvent(0), false);
        XposedBridge.fire(launcher.layer, "dispatchTouchEvent", new Class<?>[]{MotionEvent.class}, new MotionEvent(0));
        XposedBridge.fire(launcher, "onWindowFocusChanged", new Class<?>[]{boolean.class}, false);
        check(Motion.settled == settled);
        // Even a stale focus notification must not start a sink in the background.
        XposedBridge.fire(launcher, "onWindowFocusChanged", new Class<?>[]{boolean.class}, true);
        check(Motion.settled == settled);
        launcher.layer.focus = true;
        XposedBridge.fire(launcher, "onWindowFocusChanged", new Class<?>[]{boolean.class}, true);
        check(Motion.settled == ++settled);
        XposedBridge.fire(launcher.layer, "dispatchTouchEvent", new Class<?>[]{MotionEvent.class}, new MotionEvent(0));
        check(Motion.settled == ++settled);
        XposedBridge.fire(launcher.layer, "dispatchTouchEvent", new Class<?>[]{MotionEvent.class}, new MotionEvent(2));
        check(Motion.settled == settled);
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.NORMAL);
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.BACKGROUND_APP);
        check(Motion.settled == settled);
        XposedBridge.fire(launcher, "onStateSetStart", new Class<?>[]{BaseState.class}, LauncherState.OVERVIEW);
        check(Motion.settled == ++settled);
        launcher.mStateManager.mState = LauncherState.BACKGROUND_APP;
        XposedBridge.fire(launcher, "onWindowFocusChanged", new Class<?>[]{boolean.class}, true);
        XposedBridge.fire(launcher.layer, "proxyTouchEvent", new Class<?>[]{MotionEvent.class, boolean.class}, new MotionEvent(0), true);
        check(Motion.settled == settled);
        System.out.println("PASS: " + checks + " committed icon/generic home, closing touch, gesture preparation, focus fallback and scale ownership assertions");
    }
}
