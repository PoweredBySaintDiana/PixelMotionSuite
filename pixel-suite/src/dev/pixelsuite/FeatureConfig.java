package dev.pixelsuite;

import de.robv.android.xposed.XSharedPreferences;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Loads one immutable preference snapshot per injected process. */
public final class FeatureConfig {
    public static final String PACKAGE = "dev.pixelmotion.a10.recents";
    public static final String PREFS = "motion_switches";
    public static final String MOTION_ICON = "motion_icon_transition";
    public static final String MOTION_CONTENT_SCALE = "motion_open_content_scale";
    public static final String MOTION_WALLPAPER = "motion_wallpaper_zoom";
    public static final String SPLASH_LAYERS = "motion_splash_layers";
    public static final String MOTION_WORKSPACE = "motion_workspace_dip";
    public static final String MOTION_WORKSPACE_MIN_DP = "motion_workspace_min_dp";
    public static final int WORKSPACE_MIN_DEFAULT_DP = 22;
    public static final int WORKSPACE_MIN_DP = 0;
    public static final int WORKSPACE_MAX_DP = 60;
    public static final String MOTION_PAGE = "motion_page_recoil";
    public static final String CLASSIC_BACK = "system_classic_back_arrow";
    public static final String CLASSIC_TILE_ICONS = "system_classic_tile_icons";
    public static final String CLASSIC_STATUS = "system_classic_status_icons";
    public static final String CLASSIC_NAVIGATION = "system_classic_navigation";
    public static final String CLASSIC_CLOCK = "system_classic_lockscreen_clock";
    public static final String CLASSIC_ASSIST = "system_classic_assist_corners";
    public static final String CLASSIC_ROUNDING = "system_classic_rounding";
    public static final String CORNER_RADIUS_DP = "system_corner_radius_dp";
    public static final String LAUNCHER_ICON_RADIUS_DP = "launcher_icon_radius_dp";
    public static final int CORNER_RADIUS_DEFAULT_DP = 8;
    public static final int CORNER_RADIUS_MAX_DP = 8388607; // Signed 24-bit Android dimension mantissa.
    public static final String GOOGLE_BLUE_THEME = "system_google_blue_theme";
    public static final String PORTRAIT_VOLUME_OFFSET_DP = "system_portrait_volume_offset_dp";
    public static final String PORTRAIT_VOLUME_LENGTH_DP = "system_portrait_volume_length_dp";
    public static final int PORTRAIT_VOLUME_LENGTH_DEFAULT_DP = 254;
    public static final String GOOGLE_CELL_LOCATION = "network_google_cell_location";
    public static final String RECENTS_DOCK = "recents_overview_dock";
    public static final String RECENTS_LAYOUT = "recents_card_layout";
    public static final String RECENTS_SHELF = "recents_task_shelf";
    public static final String RECENTS_FLOAT = "recents_float_launch";
    public static final String AOD_RESTORE = "aod_restore_earth";
    public static final String AOD_VISIBILITY = "aod_visibility";
    public static final String AOD_GAIN = "aod_wallpaper_gain";

    private static volatile Map<String, Object> snapshot;

    private FeatureConfig() { }

    public static boolean enabled(String key, boolean fallback) {
        Map<String, Object> values = snapshot;
        if (values == null) values = load();
        Object value = values.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    public static int workspaceMinDp() {
        Map<String, Object> values = snapshot;
        if (values == null) values = load();
        return workspaceMinDp(values.get(MOTION_WORKSPACE_MIN_DP));
    }

    public static int workspaceMinDp(Object value) {
        if (!(value instanceof Integer)) return WORKSPACE_MIN_DEFAULT_DP;
        return Math.max(WORKSPACE_MIN_DP, Math.min(WORKSPACE_MAX_DP, (Integer) value));
    }

    public static int cornerRadiusDp() {
        Map<String, Object> values = snapshot;
        if (values == null) values = load();
        return cornerRadiusDp(values.get(CORNER_RADIUS_DP));
    }

    public static boolean validCornerRadius(int value) {
        return value >= 0 && value <= CORNER_RADIUS_MAX_DP;
    }

    public static int cornerRadiusDp(Object value) {
        return value instanceof Integer && validCornerRadius((Integer)value)
                ? (Integer)value : CORNER_RADIUS_DEFAULT_DP;
    }

    public static int launcherIconRadiusDp() {
        Map<String, Object> values = snapshot;
        return launcherIconRadiusDp(values == null ? load() : values);
    }

    static int launcherIconRadiusDp(Map<String, ?> values) {
        Object radius = values.get(LAUNCHER_ICON_RADIUS_DP);
        return radius instanceof Integer && validCornerRadius((Integer)radius)
                ? (Integer)radius : cornerRadiusDp(values.get(CORNER_RADIUS_DP));
    }

    public static int portraitVolumeOffsetDp() {
        Map<String, Object> values = snapshot;
        if (values == null) values = load();
        return portraitVolumeOffsetDp(values.get(PORTRAIT_VOLUME_OFFSET_DP));
    }

    public static int portraitVolumeOffsetDp(Object value) {
        return value instanceof Integer ? (Integer) value : 0;
    }

    static boolean validPortraitVolumeOffset(int value) {
        return true;
    }

    public static int portraitVolumeLengthDp() {
        Map<String, Object> values = snapshot;
        if (values == null) values = load();
        return portraitVolumeLengthDp(values.get(PORTRAIT_VOLUME_LENGTH_DP));
    }

    public static int portraitVolumeLengthDp(Object value) {
        return value instanceof Integer && validPortraitVolumeLength((Integer) value)
                ? (Integer) value : PORTRAIT_VOLUME_LENGTH_DEFAULT_DP;
    }

    static boolean validPortraitVolumeLength(int value) {
        return value > 0;
    }

    static boolean isMotionKey(String key) {
        return SPLASH_LAYERS.equals(key) || MOTION_ICON.equals(key) || MOTION_CONTENT_SCALE.equals(key) || MOTION_WALLPAPER.equals(key)
                || MOTION_WORKSPACE.equals(key) || MOTION_PAGE.equals(key) || CLASSIC_BACK.equals(key) || CLASSIC_STATUS.equals(key)
                || CLASSIC_TILE_ICONS.equals(key) || CLASSIC_NAVIGATION.equals(key) || CLASSIC_CLOCK.equals(key) || CLASSIC_ASSIST.equals(key)
                || CLASSIC_ROUNDING.equals(key) || GOOGLE_BLUE_THEME.equals(key) || GOOGLE_CELL_LOCATION.equals(key)
                || RECENTS_DOCK.equals(key) || RECENTS_LAYOUT.equals(key) || RECENTS_SHELF.equals(key)
                || RECENTS_FLOAT.equals(key);
    }

    private static synchronized Map<String, Object> load() {
        if (snapshot != null) return snapshot;
        Map<String, Object> values = new HashMap<>();
        try {
            XSharedPreferences preferences = new XSharedPreferences(PACKAGE, PREFS);
            for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
                if (isMotionKey(entry.getKey()) && entry.getValue() instanceof Boolean)
                    values.put(entry.getKey(), entry.getValue());
                else if ((MOTION_WORKSPACE_MIN_DP.equals(entry.getKey()) || CORNER_RADIUS_DP.equals(entry.getKey())
                        || LAUNCHER_ICON_RADIUS_DP.equals(entry.getKey())
                        || PORTRAIT_VOLUME_OFFSET_DP.equals(entry.getKey())
                        || PORTRAIT_VOLUME_LENGTH_DP.equals(entry.getKey()))
                        && entry.getValue() instanceof Integer)
                    values.put(entry.getKey(), entry.getValue());
            }
            android.util.Log.i("PixelSuite", "Loaded " + values.size() + " saved motion settings");
        } catch (Throwable error) {
            android.util.Log.w("PixelSuite", "Feature preferences unavailable; using defaults", error);
        }
        snapshot = Collections.unmodifiableMap(values);
        return snapshot;
    }

}
