package dev.pixelsuite.clock;

import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.view.View;
import android.util.AttributeSet;
import android.widget.TextClock;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.graphics.Color;
import dev.pixelsuite.FeatureConfig;

/** Old external ABI only. Android 17 owns clock lifecycle, theme, date/weather and wakefulness. */
public final class ClockServices {
    private ClockServices() { }

    /** Q's hidden refresh() ABI through supported TextClock entry points. */
    public static final class LegacyTextClock extends TextClock {
        public LegacyTextClock(Context context,AttributeSet attrs) {
            super(context,attrs);
            shadow(0f);
        }
        public void refresh() { setTimeZone(getTimeZone()); }
        void shadow(float doze) {
            // Q's TextAppearance + Theme.SystemUI.Keyguard: radius 5.0 (px),
            // keyguard_shadow_color=#b2000000. This is a blurred shadow, not stroke.
            int alpha=Math.round(0xb2*(1f-Math.max(0f,Math.min(1f,doze))));
            int color=Color.argb(alpha,0,0,0);
            float radius=alpha==0?0f:5f;
            if(getShadowRadius()!=radius || getShadowColor()!=color)
                setShadowLayer(radius,0f,0f,color);
        }
    }

    public static Context context(Context host) throws android.content.pm.PackageManager.NameNotFoundException {
        Context module = host.createPackageContext(FeatureConfig.PACKAGE, Context.CONTEXT_IGNORE_SECURITY)
                .createConfigurationContext(host.getResources().getConfiguration());
        Resources resources = module.getResources();
        Resources.Theme theme = resources.newTheme();
        theme.applyStyle(id(resources, "style", "QClockTheme"), true);
        init(resources);
        // Keep host identity, receiver registration, user and resolver; only assets/theme
        // come from the suite. A package context alone would attribute SystemUI calls to us.
        return new ContextWrapper(host) {
            @Override public Resources getResources() { return resources; }
            @Override public android.content.res.AssetManager getAssets() { return resources.getAssets(); }
            @Override public Resources.Theme getTheme() { return theme; }
            @Override public ClassLoader getClassLoader() { return ClockServices.class.getClassLoader(); }
        };
    }

    static int id(Resources resources, String type, String name) {
        int result = resources.getIdentifier(name, type, FeatureConfig.PACKAGE);
        if (result == 0) throw new Resources.NotFoundException(type + "/" + name);
        return result;
    }

    private static synchronized void init(Resources r) {
        Ids.clock_view = id(r,"id","qclock_clock_view");
        Ids.default_clock_view = id(r,"id","qclock_default_clock_view");
        Ids.default_clock_view_bold = id(r,"id","qclock_default_clock_view_bold");
        Ids.keyguard_status_area = id(r,"id","qclock_keyguard_status_area");
        Dimens.title_clock_padding = id(r,"dimen","qclock_title_clock_padding");
        Dimens.widget_vertical_padding_clock = id(r,"dimen","qclock_widget_vertical_padding_clock");
        Dimens.widget_small_font_size = id(r,"dimen","qclock_widget_small_font_size");
        Dimens.widget_big_font_size = id(r,"dimen","qclock_widget_big_font_size");
    }

    public static final class Ids {
        public static int clock_view, default_clock_view, default_clock_view_bold, keyguard_status_area;
    }
    public static final class Dimens {
        public static int title_clock_padding, widget_vertical_padding_clock, widget_small_font_size, widget_big_font_size;
    }
    public interface StateListener { void onStateChanged(int state); }
    public interface StatusController {
        int getState(); void addCallback(StateListener listener); void removeCallback(StateListener listener);
    }
    static final StatusController STATUS = new StatusController() {
        @Override public int getState() { return 1; }
        @Override public void addCallback(StateListener listener) { }
        @Override public void removeCallback(StateListener listener) { }
    };
    public interface ClockChangedListener { void onClockChanged(Plugin plugin); }
    public static final class Manager { }
    public interface Plugin {
        View getView(); View getBigClockView(); int getPreferredY(int height);
        void onDestroyView(); void onTimeTick(); void onTimeZoneChanged(java.util.TimeZone zone);
        void setTextColor(int color); void setDarkAmount(float amount); void setStyle(android.graphics.Paint.Style style);
        void setColorPalette(boolean supportsDarkText, int[] colors); boolean shouldShowStatusArea();
    }
    public interface OnColorsChangedListener { void onColorsChanged(ColorExtractor source, int which); }
    public static class ColorExtractor {
        public GradientColors getColors(int which) { return new GradientColors(); }
        public void addOnColorsChangedListener(OnColorsChangedListener listener) { }
        public void removeOnColorsChangedListener(OnColorsChangedListener listener) { }
    }
    public static final class SysuiColorExtractor extends ColorExtractor { }
    public static final class GradientColors {
        public boolean supportsDarkText() { return false; }
        public int[] getColorPalette() { return new int[0]; }
    }
    public static final class Interpolators {
        public static final Interpolator LINEAR_OUT_SLOW_IN = new PathInterpolator(0f, 0f, .2f, 1f);
    }
    // The old class's animation listener API is retained. Host ClockEventController
    // owns doze animation wakefulness; do not create a second Q-specific wake lock.
    public static class AnimationListener extends AnimatorListenerAdapter {
        public AnimationListener(Context context) { }
    }
}
