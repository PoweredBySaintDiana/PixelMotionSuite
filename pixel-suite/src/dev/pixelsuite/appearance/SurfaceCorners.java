package dev.pixelsuite.appearance;

import android.appwidget.AppWidgetHostView;
import android.content.res.Resources;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewParent;
import android.widget.ImageView;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Use the drawable's existing path cache so fills, ripple masks and strokes agree. */
public final class SurfaceCorners {
    private static final String SYSTEM_UI = "com.android.systemui";
    private static final String LAUNCHER = "com.google.android.apps.nexuslauncher";
    private static final String GOOGLE = "com.google.android.googlequicksearchbox";
    private static final String QSB_BACKGROUND = "googleapp_search_widget_background";
    private static final String[] SYSTEM_SURFACES = {
            "volume_dialog_background", "volume_dialog_background_horizontal",
            "volume_dialog_captions_button_transition_bg", "volume_dialog_captions_button_transition_bg_horizontal",
            "volume_dialog_floating_slider_background", "volume_dialog_ringer_background",
            "volume_dialog_settings_bg_horizontal", "volume_drawer_selection_bg", "volume_drawer_selection_bg_horizontal",
            "volume_ringer_item_bg", "volume_ringer_item_bg_horizontal", "notif_footer_btn_background",
            "qs_media_outline_layout_bg", "qs_media_outline_album_bg",
            "qs_media_seamless_background", "qs_media_bordered_button"
    };
    private static final String[] MEDIA_BUTTONS = {"ic_media_play_button_container", "ic_media_pause_button_container"};
    private static final String[] SEARCH = {"bg_google_qsb_shape", "bg_google_qsb_ripple_only"};
    private static final String DIRTY = "pixelsuite.surface.dirty";
    private final Map<GradientDrawable, CornerScale> marked = Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<Resources, int[]> resources = new WeakHashMap<>();
    private final int dp;

    public static void install(ClassLoader loader, boolean launcher, int dp) {
        ArrayList<XC_MethodHook.Unhook> hooks = new ArrayList<>();
        try {
            SurfaceCorners corners = new SurfaceCorners(dp);
            corners.installPaths(hooks);
            corners.installResources(hooks, launcher);
            if (launcher) corners.installSearchHost(loader, hooks);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            for (XC_MethodHook.Unhook hook : hooks) if (hook != null) hook.unhook();
            Log.w("PixelSuite", launcher ? "Search bar corners unavailable" : "System UI surface corners unavailable", error);
        }
    }

    private SurfaceCorners(int dp) {
        this.dp = dp;
    }

    private void installPaths(ArrayList<XC_MethodHook.Unhook> hooks) throws ReflectiveOperationException {
        Class<GradientDrawable> gradient = GradientDrawable.class;
        Method build = gradient.getDeclaredMethod("buildPathIfDirty");
        Field dirty = gradient.getDeclaredField("mPathIsDirty");
        Field bounds = gradient.getDeclaredField("mRect");
        Field path = gradient.getDeclaredField("mPath");
        dirty.setAccessible(true);
        bounds.setAccessible(true);
        path.setAccessible(true);
        hooks.add(XposedBridge.hookMethod(build, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws IllegalAccessException {
                CornerScale scale = marked.get(p.thisObject);
                if (scale != null && dirty.getBoolean(p.thisObject)) p.setObjectExtra(DIRTY, scale);
            }

            @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                CornerScale scale = (CornerScale)p.getObjectExtra(DIRTY);
                if (p.hasThrowable() || scale == null) return;
                float[] radii = ((GradientDrawable)p.thisObject).getCornerRadii();
                if (radii == null) return;
                CapsulePath.set((Path)path.get(p.thisObject), (RectF)bounds.get(p.thisObject),
                        scale.radius(radii[0]), scale.radius(radii[2]), scale.radius(radii[4]), scale.radius(radii[6]));
            }
        }));
        hooks.add(XposedBridge.hookMethod(gradient.getMethod("setCornerRadius", float.class), new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (!p.hasThrowable() && marked.containsKey(p.thisObject)) {
                    setUniform((GradientDrawable)p.thisObject, (Float)p.args[0]);
                }
            }
        }));
        XposedBridge.deoptimizeMethod(gradient.getMethod("draw", android.graphics.Canvas.class));
        XposedBridge.deoptimizeMethod(gradient.getMethod("getOutline", android.graphics.Outline.class));
    }

    private void installResources(ArrayList<XC_MethodHook.Unhook> hooks, boolean launcher)
            throws ReflectiveOperationException {
        Class<?> impl = Class.forName("android.content.res.ResourcesImpl");
        Method load = impl.getDeclaredMethod("loadDrawable", Resources.class, TypedValue.class,
                int.class, int.class, Resources.Theme.class);
        hooks.add(XposedBridge.hookMethod(load, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (p.hasThrowable() || !(p.getResult() instanceof Drawable)) return;
                int id = (Integer)p.args[2];
                if ((id >>> 24) != 0x7f) return;
                Resources res = (Resources)p.args[0];
                int[] targets = targetIds(res, launcher);
                for (int i = 0; i < targets.length; i++) {
                    if (id != targets[i]) continue;
                    float radius = dp * res.getDisplayMetrics().density;
                    if (!launcher && i >= SYSTEM_SURFACES.length) {
                        p.setResult(mediaButtonBackground((Drawable)p.getResult(), radius));
                    } else {
                        mark((Drawable)p.getResult(), radius);
                    }
                    return;
                }
            }
        }));
        XposedBridge.deoptimizeMethod(Resources.class.getMethod("getDrawableForDensity",
                int.class, int.class, Resources.Theme.class));
    }

    private synchronized int[] targetIds(Resources res, boolean launcher) {
        int[] ids = resources.get(res);
        if (ids != null) return ids;
        String[] names = launcher ? SEARCH : SYSTEM_SURFACES;
        ids = new int[names.length + (launcher ? 0 : MEDIA_BUTTONS.length)];
        for (int i = 0; i < names.length; i++) {
            ids[i] = res.getIdentifier(names[i], "drawable", launcher ? LAUNCHER : SYSTEM_UI);
        }
        if (!launcher) for (int i = 0; i < MEDIA_BUTTONS.length; i++) {
            ids[names.length + i] = res.getIdentifier(MEDIA_BUTTONS[i], "drawable", SYSTEM_UI);
        }
        resources.put(res, ids);
        return ids;
    }

    private Drawable mediaButtonBackground(Drawable original, float radius) {
        // Keep the visible size of the original 72 x 48 dp path in its 88 x 56 dp viewport.
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xff3d90ff);
        fill.setCornerRadius(1f);
        float insetX = 8f / 88f;
        float insetY = 4f / 56f;
        fill.setSize(Math.round(original.getIntrinsicWidth() * (1 - 2 * insetX)),
                Math.round(original.getIntrinsicHeight() * (1 - 2 * insetY)));
        mark(fill, radius);
        return new InsetDrawable(fill, insetX, insetY, insetX, insetY);
    }

    private void installSearchHost(ClassLoader loader, ArrayList<XC_MethodHook.Unhook> hooks)
            throws ReflectiveOperationException {
        Class<?> widget = loader.loadClass("com.android.launcher3.qsb.OseWidgetView");
        Class<?> hotseat = loader.loadClass("com.android.launcher3.Hotseat");
        Field search = hotseat.getField("mQsb");
        Method apply = AppWidgetHostView.class.getDeclaredMethod("applyContent", View.class, boolean.class, Exception.class);
        hooks.add(XposedBridge.hookMethod(apply, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws IllegalAccessException {
                if (!widget.isInstance(p.thisObject) || !(p.args[0] instanceof View)) return;
                View host = (View)p.thisObject;
                // QsbWidgetFactory can supply a host without an Android view ID.
                ViewParent parent = host.getParent();
                if (hotseat.isInstance(parent) && search.get(parent) == host) markSearch((View)p.args[0]);
            }
        }));
    }

    private void markSearch(View root) {
        Resources res = root.getResources();
        int background = res.getIdentifier(QSB_BACKGROUND, "id", GOOGLE);
        if (background == 0 || root.findViewById(background) == null) return;
        float radius = dp * res.getDisplayMetrics().density;
        for (String suffix : new String[]{"", "_dark_mode", "_light_mode", "_protection",
                "_protection_dark_mode", "_protection_light_mode"}) {
            int id = res.getIdentifier(QSB_BACKGROUND + suffix, "id", GOOGLE);
            if (id == 0) continue;
            View view = root.findViewById(id);
            if (view instanceof ImageView) {
                mark(((ImageView)view).getDrawable(), radius);
                mark(view.getForeground(), radius);
                mark(view.getBackground(), radius);
            }
        }
        View effect = root.findViewById(android.R.id.background);
        if (effect != null && effect != root) mark(effect.getBackground(), radius);
    }

    private void mark(Drawable drawable, float radius) {
        if (drawable instanceof GradientDrawable) {
            GradientDrawable gradient = (GradientDrawable)drawable;
            if (gradient.getShape() != GradientDrawable.RECTANGLE || marked.containsKey(gradient)) return;
            float[] radii = gradient.getCornerRadii();
            float max = gradient.getCornerRadius();
            if (radii != null) for (float value : radii) max = Math.max(max, value);
            if (!(max > 0)) return;
            gradient.mutate();
            marked.put(gradient, new CornerScale(radius, max));
            if (radii == null) setUniform(gradient, max);
            else gradient.setCornerRadii(radii);
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable)drawable;
            layers.mutate();
            for (int i = 0; i < layers.getNumberOfLayers(); i++) mark(layers.getDrawable(i), radius);
        } else if (drawable instanceof DrawableWrapper) {
            drawable.mutate();
            mark(((DrawableWrapper)drawable).getDrawable(), radius);
        } else if (drawable instanceof DrawableContainer) {
            drawable.mutate();
            Drawable.ConstantState state = drawable.getConstantState();
            if (state instanceof DrawableContainer.DrawableContainerState) {
                DrawableContainer.DrawableContainerState children = (DrawableContainer.DrawableContainerState)state;
                for (int i = 0; i < children.getChildCount(); i++) mark(children.getChild(i), radius);
            }
        }
    }

    private static void setUniform(GradientDrawable drawable, float radius) {
        drawable.setCornerRadii(new float[]{radius, radius, radius, radius, radius, radius, radius, radius});
    }

    private static final class CornerScale {
        final float target;
        final float original;

        CornerScale(float target, float original) {
            this.target = target;
            this.original = original;
        }

        float radius(float value) {
            return target * Math.min(1f, value / original);
        }
    }
}
