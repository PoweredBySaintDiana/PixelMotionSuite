package dev.pixelsuite.back;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/** Resource and service ABI adapters used by the unchanged Android 10 APK instructions. */
public final class LegacySupport {
    private static final ThreadLocal<Context> CONSTRUCTION = new ThreadLocal<>();

    static void begin(Context context) { CONSTRUCTION.set(context); }
    static void end() { CONSTRUCTION.remove(); }

    static Context context(Context host) {
        final Resources original = host.getResources();
        final Resources adapted = new Resources(original.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public android.util.DisplayMetrics getDisplayMetrics() { return original.getDisplayMetrics(); }
            @Override public android.content.res.Configuration getConfiguration() { return original.getConfiguration(); }
            @Override public float getDimension(int id) {
                if (id == Dimens.navigation_edge_action_drag_threshold) return 16f * getDisplayMetrics().density;
                if (id == Dimens.navigation_edge_panel_padding) return 8f * getDisplayMetrics().density;
                return super.getDimension(id);
            }
            @Override public int getDimensionPixelSize(int id) {
                if (id == Dimens.navigation_edge_action_drag_threshold || id == Dimens.navigation_edge_panel_padding)
                    return Math.round(getDimension(id));
                return super.getDimensionPixelSize(id);
            }
        };
        return new ContextWrapper(host) {
            @Override public Resources getResources() { return adapted; }
        };
    }

    public static final class Dimens {
        public static final int navigation_edge_action_drag_threshold = 0x7efe0001;
        public static final int navigation_edge_panel_padding = 0x7efe0002;
    }

    public static final class Attrs {
        public static final int darkIconTheme = 1, lightIconTheme = 2, singleToneColor = 3;
    }

    public static final class Theme {
        private static int attr(Context context, String name) {
            return context.getResources().getIdentifier(name, "attr", "com.android.systemui");
        }
        public static int getThemeAttr(Context context, int key) {
            int id = attr(context, key == Attrs.darkIconTheme ? "darkIconTheme" : "lightIconTheme");
            TypedValue value = new TypedValue();
            if (id != 0 && context.getTheme().resolveAttribute(id, value, true) && value.resourceId != 0)
                return value.resourceId;
            return key == Attrs.darkIconTheme ? android.R.style.Theme_Material_Light : android.R.style.Theme_Material;
        }
        public static int getColorAttrDefaultColor(Context context, int ignored) {
            int id = attr(context, "singleToneColor");
            android.content.res.TypedArray values = context.obtainStyledAttributes(new int[]{
                    id == 0 ? android.R.attr.textColorPrimary : id});
            try { return values.getColor(0, Color.WHITE); }
            finally { values.recycle(); }
        }
    }

    public static final class Dependency {
        public static Object get(Class<?> type) {
            Context context = CONSTRUCTION.get();
            if (type != Haptics.class || context == null) throw new IllegalStateException("Unexpected legacy dependency");
            return new Haptics(context);
        }
    }

    public static final class Haptics {
        private final Context context;
        Haptics(Context context) { this.context = context; }
        public void vibrate(int effect) {
            if (Settings.System.getInt(context.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return;
            Vibrator vibrator = context.getSystemService(Vibrator.class);
            if (vibrator != null && vibrator.hasVibrator()) vibrator.vibrate(VibrationEffect.createPredefined(effect),
                    new VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build());
        }
    }

    public static final class Interpolators {
        public static final Interpolator FAST_OUT_SLOW_IN = new PathInterpolator(.4f, 0f, .2f, 1f);
    }
    public static final class Colors {
        public static int blendARGB(int from, int to, float ratio) {
            float inverse = 1f - ratio;
            return Color.argb((int)(Color.alpha(from)*inverse+Color.alpha(to)*ratio),
                    (int)(Color.red(from)*inverse+Color.red(to)*ratio),
                    (int)(Color.green(from)*inverse+Color.green(to)*ratio),
                    (int)(Color.blue(from)*inverse+Color.blue(to)*ratio));
        }
    }
    public static final class Views {
        public static float getZ(View view) { return view.getZ(); }
        public static void setZ(View view, float z) { view.setZ(z); }
        public static float getTranslationZ(View view) { return view.getTranslationZ(); }
        public static void setTranslationZ(View view, float z) { view.setTranslationZ(z); }
    }
    public static final class Maths {
        public static float lerp(float from, float to, float fraction) { return from + (to - from) * fraction; }
        public static float abs(float value) { return Math.abs(value); }
        public static float saturate(float value) { return constrain(value, 0f, 1f); }
        public static float mag(float x, float y) { return (float)Math.sqrt(x*x+y*y); }
        public static float constrain(float value, float min, float max) { return Math.max(min, Math.min(max, value)); }
    }
}
