package dev.pixelsuite;

import android.os.Build;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;
import dev.pixelambient.aod.AmbientAodModule;
import dev.pixelmotion.a10.recents.RecentsMotion;
import dev.pixelmotion.a11.motion.Motion;
import dev.pixelsuite.splash.HomeSplash;
import dev.pixelsuite.splash.LaunchOrigin;
import dev.pixelsuite.splash.ShellSplash;
import dev.pixelsuite.back.ClassicBack;
import dev.pixelsuite.status.ClassicStatusIcons;
import dev.pixelsuite.navigation.ClassicNavigation;
import dev.pixelsuite.location.LocationGuard;
import dev.pixelsuite.clock.ClassicClock;
import dev.pixelsuite.assist.ClassicAssistCorners;
import dev.pixelsuite.appearance.ClassicAppearance;
import dev.pixelsuite.appearance.NotificationCorners;
import dev.pixelsuite.appearance.RecentsCorners;
import dev.pixelsuite.appearance.ShadeCorners;
import dev.pixelsuite.appearance.TileCorners;
import dev.pixelsuite.appearance.LauncherIconCorners;
import dev.pixelsuite.appearance.SliderCorners;
import dev.pixelsuite.appearance.SurfaceCorners;

public final class PixelSuiteModule implements IXposedHookLoadPackage {
    private static final String LAUNCHER = "com.google.android.apps.nexuslauncher";

    @Override public void handleLoadPackage(LoadPackageParam pkg) throws Throwable {
        if (Build.VERSION.SDK_INT != 37) return;

        if ("com.google.android.gms".equals(pkg.packageName) && "com.google.android.gms".equals(pkg.processName)) {
            LocationGuard.install(pkg.classLoader, FeatureConfig.enabled(FeatureConfig.GOOGLE_CELL_LOCATION, false));
            return;
        }

        if (LAUNCHER.equals(pkg.packageName) && LAUNCHER.equals(pkg.processName)) {
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_ASSIST, true)) dev.pixelsuite.assist.HomeAssistCorners.install(pkg.classLoader);
            boolean rounding = FeatureConfig.enabled(FeatureConfig.CLASSIC_ROUNDING, true);
            int radius = FeatureConfig.cornerRadiusDp();
            ClassicAppearance.install(pkg.classLoader, true, rounding, radius, false);
            if (rounding) {
                int launcherRadius = FeatureConfig.launcherIconRadiusDp();
                RecentsCorners.install(pkg.classLoader, radius);
                LauncherIconCorners.install(pkg.classLoader, launcherRadius);
                SurfaceCorners.install(pkg.classLoader, true, launcherRadius);
            }
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_NAVIGATION, true)) ClassicNavigation.install(pkg.classLoader, true);
            if (FeatureConfig.enabled(FeatureConfig.SPLASH_LAYERS, true)) HomeSplash.install(pkg.classLoader);
            if (FeatureConfig.enabled(FeatureConfig.MOTION_ICON, true)
                    || FeatureConfig.enabled(FeatureConfig.MOTION_CONTENT_SCALE, true)
                    || FeatureConfig.enabled(FeatureConfig.MOTION_WALLPAPER, true)
                    || FeatureConfig.enabled(FeatureConfig.MOTION_WORKSPACE, true)
                    || FeatureConfig.enabled(FeatureConfig.MOTION_PAGE, true)) {
                new Motion().handleLoadPackage(pkg);
            }
            if (FeatureConfig.enabled(FeatureConfig.RECENTS_DOCK, true)) {
                new RecentsMotion().handleLoadPackage(pkg);
            }
            return;
        }

        if ("com.android.systemui".equals(pkg.packageName)
                && "com.android.systemui".equals(pkg.processName)) {
            boolean rounding = FeatureConfig.enabled(FeatureConfig.CLASSIC_ROUNDING, true);
            int radius = FeatureConfig.cornerRadiusDp();
            ClassicAppearance.install(pkg.classLoader, false, rounding, radius,
                    FeatureConfig.enabled(FeatureConfig.GOOGLE_BLUE_THEME, true));
            if (rounding) {
                NotificationCorners.install(pkg.classLoader, radius);
                TileCorners.install(pkg.classLoader, radius);
                ShadeCorners.install(pkg.classLoader);
                SliderCorners.install(pkg.classLoader, radius);
                SurfaceCorners.install(pkg.classLoader, false, radius);
            }
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_TILE_ICONS, false)) {
                try { dev.pixelsuite.shade.RTileIcons.install(pkg.classLoader); }
                catch (RuntimeException | LinkageError error) { android.util.Log.w("PixelSuite", "Tile icons unavailable", error); }
            }
            new dev.pixelsuite.network.SystemUiHook().handleLoadPackage(pkg);
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_NAVIGATION, true)) ClassicNavigation.install(pkg.classLoader, false);
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_BACK, true)) ClassicBack.install(pkg.classLoader);
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_STATUS, true)) ClassicStatusIcons.install(pkg.classLoader);
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_CLOCK, true)) ClassicClock.install(pkg.classLoader);
            if (FeatureConfig.enabled(FeatureConfig.CLASSIC_ASSIST, true)) ClassicAssistCorners.install(pkg.classLoader);
            int volumeOffset = FeatureConfig.portraitVolumeOffsetDp();
            int volumeLength = FeatureConfig.portraitVolumeLengthDp();
            if (volumeOffset != 0 || volumeLength != FeatureConfig.PORTRAIT_VOLUME_LENGTH_DEFAULT_DP) {
                dev.pixelsuite.volume.PortraitVolumePosition.install(pkg.classLoader, volumeOffset, volumeLength);
            }
            ShellSplash.install(pkg.classLoader);
            if (FeatureConfig.enabled(FeatureConfig.RECENTS_DOCK, true)
                    && FeatureConfig.enabled(FeatureConfig.RECENTS_FLOAT, true)) {
                new RecentsMotion().handleLoadPackage(pkg);
            }
            new AmbientAodModule().handleLoadPackage(pkg);
            return;
        }

        if ("android".equals(pkg.packageName)) {
            LaunchOrigin.install(pkg.classLoader);
            new AmbientAodModule().handleLoadPackage(pkg);
        }
    }
}
