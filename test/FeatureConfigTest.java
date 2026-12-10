package dev.pixelsuite;

import de.robv.android.xposed.XSharedPreferences;

/** Numeric settings survive the same immutable snapshot as the existing switches. */
public final class FeatureConfigTest {
    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }

    public static void main(String[] args) {
        String mode = args[0];
        int expected = 22;
        Object value = null;
        if (mode.equals("zero")) { value = 0; expected = 0; }
        else if (mode.equals("saved")) { value = 37; expected = 37; }
        else if (mode.equals("max")) { value = 60; expected = 60; }
        else if (mode.equals("negative")) { value = -1; expected = 0; }
        else if (mode.equals("overflow")) { value = Integer.MAX_VALUE; expected = 60; }
        else if (mode.equals("boolean")) value = Boolean.FALSE;
        else if (mode.equals("text")) value = "35";
        else if (mode.equals("float")) value = Float.NaN;
        if (value != null) XSharedPreferences.saved.put(FeatureConfig.MOTION_WORKSPACE_MIN_DP, value);
        XSharedPreferences.saved.put(FeatureConfig.MOTION_WALLPAPER, false);
        check(FeatureConfig.isMotionKey(FeatureConfig.MOTION_WALLPAPER));
        XSharedPreferences.saved.put(FeatureConfig.MOTION_WORKSPACE, false);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_BACK, false);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_STATUS, false);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_NAVIGATION, false);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_CLOCK, false);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_ASSIST, true);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_ROUNDING, false);
        XSharedPreferences.saved.put(FeatureConfig.GOOGLE_BLUE_THEME, true);
        XSharedPreferences.saved.put(FeatureConfig.CORNER_RADIUS_DP, mode.equals("saved") ? 20 : mode.equals("max") ? 32 : value);
        if (mode.equals("saved")) XSharedPreferences.saved.put(FeatureConfig.LAUNCHER_ICON_RADIUS_DP, 12);
        if (mode.equals("zero")) XSharedPreferences.saved.put(FeatureConfig.LAUNCHER_ICON_RADIUS_DP, 0);
        if (mode.equals("max")) XSharedPreferences.saved.put(FeatureConfig.LAUNCHER_ICON_RADIUS_DP, "12");
        XSharedPreferences.saved.put(FeatureConfig.GOOGLE_CELL_LOCATION, true);
        XSharedPreferences.saved.put("unknown", 30);
        check(!FeatureConfig.enabled(FeatureConfig.MOTION_WALLPAPER, true));
        check(!FeatureConfig.enabled(FeatureConfig.MOTION_WORKSPACE, true));
        check(FeatureConfig.workspaceMinDp() == expected);
        int cornerExpected = mode.equals("saved") ? 20 : mode.equals("max") ? 32
                : mode.equals("zero") ? 0 : 8;
        int iconExpected = mode.equals("saved") ? 12 : cornerExpected;
        check(FeatureConfig.cornerRadiusDp() == cornerExpected);
        check(FeatureConfig.launcherIconRadiusDp() == iconExpected);
        check(FeatureConfig.isMotionKey(FeatureConfig.CLASSIC_ROUNDING));
        check(FeatureConfig.isMotionKey(FeatureConfig.GOOGLE_BLUE_THEME));
        check(!FeatureConfig.isMotionKey(FeatureConfig.CORNER_RADIUS_DP));
        check(!FeatureConfig.isMotionKey(FeatureConfig.LAUNCHER_ICON_RADIUS_DP));
        check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_ROUNDING,true));
        check(FeatureConfig.enabled(FeatureConfig.GOOGLE_BLUE_THEME,false));
        for(int radius:new int[]{0,2,4,6,8,12,20,32,100})check(FeatureConfig.cornerRadiusDp(radius)==radius);
        for(Object invalid:new Object[]{null,-1,8388608,"12",12f,true})check(FeatureConfig.cornerRadiusDp(invalid)==8);
        check(FeatureConfig.enabled(FeatureConfig.MOTION_ICON, true));
        check(FeatureConfig.isMotionKey(FeatureConfig.CLASSIC_BACK));
        check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_BACK, true));
        check(FeatureConfig.isMotionKey(FeatureConfig.CLASSIC_TILE_ICONS));
        check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_TILE_ICONS,false));
        check(FeatureConfig.isMotionKey(FeatureConfig.CLASSIC_STATUS));
        check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_STATUS, true));
        check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_NAVIGATION, true));
        check(FeatureConfig.isMotionKey(FeatureConfig.CLASSIC_CLOCK));
        check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_CLOCK, true));
        check(FeatureConfig.isMotionKey(FeatureConfig.CLASSIC_ASSIST));
        check(FeatureConfig.enabled(FeatureConfig.CLASSIC_ASSIST, false));
        check(FeatureConfig.enabled(FeatureConfig.GOOGLE_CELL_LOCATION, false));
        check(!FeatureConfig.isMotionKey(FeatureConfig.MOTION_WORKSPACE_MIN_DP));
        check(!FeatureConfig.enabled("unknown", false));
        check(FeatureConfig.enabled(FeatureConfig.MOTION_WORKSPACE_MIN_DP, true));
        XSharedPreferences.saved.put(FeatureConfig.MOTION_WORKSPACE_MIN_DP, 48);
        XSharedPreferences.saved.put(FeatureConfig.MOTION_WORKSPACE, true);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_BACK, true);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_STATUS, true);
        XSharedPreferences.saved.put(FeatureConfig.CLASSIC_ASSIST, false);
        XSharedPreferences.saved.put(FeatureConfig.CORNER_RADIUS_DP, 4);
        XSharedPreferences.saved.put(FeatureConfig.LAUNCHER_ICON_RADIUS_DP, 18);
        for (int i = 0; i < 100; i++) {
            check(FeatureConfig.workspaceMinDp() == expected);
            check(!FeatureConfig.enabled(FeatureConfig.MOTION_WORKSPACE, true));
            check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_BACK, true));
            check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_STATUS, true));
            check(FeatureConfig.enabled(FeatureConfig.CLASSIC_ASSIST, false));
            check(FeatureConfig.cornerRadiusDp() == cornerExpected);
            check(FeatureConfig.launcherIconRadiusDp() == iconExpected);
            check(!FeatureConfig.enabled(FeatureConfig.CLASSIC_NAVIGATION, true));
        }
        check(XSharedPreferences.reads == 1);
        System.out.println("PASS numeric snapshot " + mode + ": defaults, type, bounds, switch isolation and one read");
    }
}
