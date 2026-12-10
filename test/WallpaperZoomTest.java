package dev.pixelmotion.a11.motion;

import com.android.quickstep.util.BaseDepthControllerImpl;
import de.robv.android.xposed.XposedBridge;
import dev.pixelsuite.FeatureConfig;

public final class WallpaperZoomTest {
    private static void equal(float expected, float actual) {
        if (Math.abs(expected - actual) > .00001f) throw new AssertionError(expected + " != " + actual);
    }
    public static void main(String[] args) throws Throwable {
        FeatureConfig.on = "enabled".equals(args[0]);
        WallpaperZoom.install(WallpaperZoomTest.class.getClassLoader());
        BaseDepthControllerImpl home = new BaseDepthControllerImpl();
        home.stateDepth.mValue = .7f; home.requested = .7f;
        home.drive();
        equal(FeatureConfig.on ? 1f : .7f, home.mWallpaperManager.last);
        if (!FeatureConfig.on) {
            if (!XposedBridge.hooks.isEmpty()) throw new AssertionError("disabled hooks installed");
            System.out.println("Wallpaper zoom disabled: native behavior retained"); return;
        }
        float last = -1;
        for (int i=0; i<=256; i++) {
            float depth = .7f * i / 256;
            home.stateDepth.mValue = depth; home.requested = depth;
            home.drive();
            float zoom = home.mWallpaperManager.last;
            if (zoom < last || zoom > 1 || Math.abs(zoom - i/256f) > 1f/256)
                throw new AssertionError("discontinuous gesture progress");
            last = zoom;
            equal(depth, home.stateDepth.mValue);
        }
        home.stateDepth.mValue=.35f; home.requested=.35f; home.drive();
        equal(.5f, home.mWallpaperManager.last);
        home.requested=.9f; home.drive(); equal(.9f,home.mWallpaperManager.last);
        home.stateDepth.mValue=0; home.requested=0; home.drive(); equal(0,home.mWallpaperManager.last);
        // Notification/picker callers sharing the manager must keep their native zoom.
        home.mWallpaperManager.submit(.2f);equal(.2f,home.mWallpaperManager.last);
        BaseDepthControllerImpl picker=new BaseDepthControllerImpl();
        picker.mContainer=new Object();picker.stateDepth.mValue=.7f;picker.requested=.4f;
        home.nested=picker;home.stateDepth.mValue=.7f;home.requested=.7f;home.drive();
        equal(.4f,picker.mWallpaperManager.last);equal(1,home.mWallpaperManager.last);
        // An exception in the original call must still release the override scope.
        home.fail=true;
        try {home.drive();throw new AssertionError("expected cancellation");}
        catch(IllegalStateException expected){}
        home.mWallpaperManager.submit(.25f);equal(.25f,home.mWallpaperManager.last);
        if(home.blurCalls!=262)throw new AssertionError("native blur calls altered: "+home.blurCalls);
        equal(.3f,WallpaperZoom.zoom(.3f,Float.NaN));
        equal(1,WallpaperZoom.zoom(.2f,4));
        equal(.2f,WallpaperZoom.zoom(.2f,-1));
        System.out.println("Wallpaper zoom: range, gesture progress, folder precedence, scope, cancellation and native blur passed");
    }
}
