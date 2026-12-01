package dev.pixelmotion.a10.recents;

import android.content.Context;
import android.os.Handler;
import android.view.Choreographer;
import android.view.View;
import com.android.launcher3.statemanager.BaseState;
import com.android.launcher3.taskbar.PerDisplayTaskbarResource;
import com.android.launcher3.taskbar.TaskbarManagerImpl;
import de.robv.android.xposed.XposedBridge;

public final class IdleWorkTest {
    private static int checks;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("check " + checks);
        checks++;
    }

    public static void main(String[] args) throws Throwable {
        Context context = new Context();
        View view = new View();
        int[] changed = {0};
        VisibleWork work = new VisibleWork(context, () -> changed[0]++);
        check(work.visible(view));
        view.parent = new View();
        view.parent.visibility = View.INVISIBLE;
        check(!work.visible(view));
        view.parent.visibility = View.VISIBLE;
        view.windowVisibility = View.GONE;
        check(!work.visible(view));
        view.windowVisibility = View.VISIBLE;
        view.attached = false;
        check(!work.visible(view));
        view.attached = true;
        for (int i = 0; i < 30; i++) {
            work.start(); work.start();
            check(context.receivers.size() == 1);
            context.screen(false);
            check(!work.visible(view));
            context.screen(true);
            check(work.visible(view));
            work.stop(); work.stop();
            check(context.receivers.isEmpty());
        }
        check(changed[0] == 60);

        PollHost host = new PollHost(context);
        host.selectionVisibility.start();
        // Initial bind remains allowed before entry animation settles.
        host.pendingRefresh = true;
        host.selectionVisibilityChanged();
        Handler.flush();
        check(host.refreshes == 1 && DockSuggestions.requests == 0);
        host.settled = true;
        host.scheduleSelectionPoll(); host.scheduleSelectionPoll();
        Handler.flush();
        check(DockSuggestions.requests == 1);
        DockSuggestions.deliver();
        check(host.binds == 1 && Handler.size() == 1);
        Handler.advance(1999);
        check(DockSuggestions.requests == 1);
        Handler.advance(1);
        check(DockSuggestions.requests == 2);
        // An in-flight provider response arriving after SCREEN_OFF cannot rebind.
        context.screen(false);
        DockSuggestions.deliver();
        check(host.binds == 1 && Handler.size() == 0 && host.pendingRefresh);
        Handler.advance(60000);
        check(DockSuggestions.requests == 2);
        context.screen(true);
        host.selectionVisibilityChanged();
        Handler.flush();
        check(host.refreshes == 2 && Handler.size() == 1);
        Handler.advance(2000);
        check(DockSuggestions.requests == 3);
        DockSuggestions.deliver();
        check(host.binds == 2);
        host.parent = new View();
        host.parent.visibility = View.INVISIBLE;
        host.selectionVisibilityChanged();
        check(Handler.size() == 0);
        host.parent.visibility = View.VISIBLE;
        host.selectionVisibilityChanged(); Handler.flush();
        check(Handler.size() == 1);
        host.windowVisibility = View.GONE;
        host.selectionVisibilityChanged();
        check(Handler.size() == 0);
        host.windowVisibility = View.VISIBLE;
        host.selectionVisibilityChanged(); Handler.flush();
        host.routedTouch = true;
        Handler.advance(2000);
        check(DockSuggestions.requests == 3 && Handler.size() == 0);
        host.routedTouch = false;
        host.scheduleSelectionPoll(); Handler.advance(2000);
        check(DockSuggestions.requests == 4);
        host.disposed = true;
        host.selectionVisibility.stop(); host.stopSelectionPoll();
        DockSuggestions.deliver();
        check(host.binds == 2 && Handler.size() == 0 && context.receivers.isEmpty());
        host.selectionVisibilityChanged();
        check(Handler.size() == 0);

        // Provider updates cannot start a reel replacement while icons are
        // still flying. Successful release completion resumes the same cadence.
        PollHost flying = new PollHost(context);
        flying.selectionVisibility.start(); flying.settled = true;
        flying.iconEntrance.running = true;
        int requests = DockSuggestions.requests;
        flying.pendingRefresh = true;
        flying.selectionVisibilityChanged(); flying.scheduleSelectionPoll(); Handler.flush();
        check(DockSuggestions.requests == requests && Handler.size() == 0 && flying.pendingRefresh);
        flying.iconEntrance.running = false;
        flying.iconEntranceFinished(); Handler.flush();
        check(flying.refreshes == 1 && DockSuggestions.requests == requests + 1);
        DockSuggestions.deliver(); check(flying.binds == 1);
        Handler.advance(1999); check(DockSuggestions.requests == requests + 1);
        Handler.advance(1); check(DockSuggestions.requests == requests + 2);
        flying.iconEntrance.running = true;
        DockSuggestions.deliver(); check(flying.binds == 1 && flying.pendingRefresh);
        flying.disposed = true; flying.selectionVisibility.stop(); flying.stopSelectionPoll();
        flying.iconEntrance.running = false; flying.iconEntranceFinished();
        check(Handler.size() == 0 && context.receivers.isEmpty());

        ExitTaskbarDeferral.install(IdleWorkTest.class.getClassLoader());
        OverviewDock.Launcher launcher = OverviewDock.current;
        TaskbarManagerImpl manager = new TaskbarManagerImpl();
        Object clock = new Object();
        int[] completions = {0};
        ExitTaskbarDeferral.hold(clock);
        XposedBridge.fire(manager, "recreateTaskbarForDisplay",
                new Class<?>[]{PerDisplayTaskbarResource.class, int.class, String.class},
                manager.mPrimaryResource, 0, "onConfigChanged");
        ExitTaskbarDeferral.afterHomeFrame(clock, () -> completions[0]++);
        check(manager.rebuilt == 0 && Choreographer.frames.isEmpty());
        launcher.manager.transitioning = true;
        ExitTaskbarDeferral.release(clock);
        check(Choreographer.frames.size() == 1);
        Choreographer.frame();
        check(manager.rebuilt == 0 && completions[0] == 0 && Choreographer.frames.size() == 1);
        check(launcher.receivers.size() == 1 && launcher.layer.tree.listeners.size() == 1);
        launcher.screen(false);
        Choreographer.frame();
        check(Choreographer.frames.isEmpty() && Handler.size() == 0);
        for (int i = 0; i < 30; i++) Choreographer.frame();
        check(completions[0] == 0 && manager.rebuilt == 0);
        // A true native endpoint must finish required cleanup even while hidden.
        XposedBridge.fire(launcher.manager, "onStateTransitionEnd", new Class<?>[]{BaseState.class}, new BaseState());
        check(Choreographer.frames.size() == 1 && completions[0] == 0);
        Choreographer.frame();
        check(completions[0] == 1 && manager.rebuilt == 1);
        check(launcher.receivers.isEmpty() && launcher.layer.tree.listeners.isEmpty());

        // Hidden stale gestures resume only on a real window/screen/gesture event.
        launcher.overview.gesture = true;
        ExitTaskbarDeferral.afterHomeFrame(clock, () -> completions[0]++);
        Choreographer.frame();
        check(Choreographer.frames.isEmpty());
        launcher.screen(true);
        Choreographer.frame();
        check(Choreographer.frames.size() == 1);
        launcher.layer.windowVisibility = View.GONE;
        launcher.layer.tree.changed(); Choreographer.frame();
        check(Choreographer.frames.isEmpty());
        launcher.layer.windowVisibility = View.VISIBLE;
        launcher.layer.tree.changed();
        XposedBridge.fire(launcher.overview, "onGestureAnimationEnd", new Class<?>[]{});
        Choreographer.frame();
        check(completions[0] == 2 && launcher.receivers.isEmpty());

        launcher.manager.transitioning = true;
        ExitTaskbarDeferral.afterHomeFrame(clock, () -> completions[0]++);
        Choreographer.frame();
        ExitTaskbarDeferral.cancelAfterHomeFrame(clock);
        Choreographer.frame();
        check(completions[0] == 2 && Choreographer.frames.isEmpty());
        check(launcher.receivers.isEmpty() && launcher.layer.tree.listeners.isEmpty());

        // A configuration hold still delays rebuild until the completion releases it.
        launcher.manager.transitioning = false;
        ExitTaskbarDeferral.holdConfiguration(clock);
        XposedBridge.fire(manager, "recreateTaskbarForDisplay",
                new Class<?>[]{PerDisplayTaskbarResource.class, int.class, String.class},
                manager.mPrimaryResource, 0, "onConfigChanged");
        ExitTaskbarDeferral.afterHomeFrame(clock, () -> ExitTaskbarDeferral.releaseConfiguration(clock));
        Choreographer.frame(); Choreographer.frame();
        check(manager.rebuilt == 2 && Choreographer.frames.isEmpty() && Handler.size() == 0);
        System.out.println("PASS: " + checks + " idle gating, polling cadence, lock/unlock, native endpoints and disposal assertions");
    }
}
