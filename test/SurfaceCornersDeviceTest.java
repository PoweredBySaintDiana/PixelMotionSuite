package dev.pixelsuite.appearance;

import android.appwidget.AppWidgetHostView;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;

final class SurfaceCornersDeviceTest {
    static void run(Context context) throws Throwable {
        ClassLoader loader = context.getClassLoader();
        Method build = GradientDrawable.class.getDeclaredMethod("buildPathIfDirty");
        build.setAccessible(true);
        Field path = GradientDrawable.class.getDeclaredField("mPath");
        path.setAccessible(true);
        Method load = Class.forName("android.content.res.ResourcesImpl").getDeclaredMethod("loadDrawable",
                Resources.class, TypedValue.class, int.class, int.class, Resources.Theme.class);
        XposedBridge.hooks.clear();
        SurfaceCorners.install(loader, false, 8);
        check(XposedBridge.hooks.containsKey(build), "native gradient hook");
        for (String name : new String[]{"volume_dialog_background", "volume_dialog_background_horizontal",
                "volume_dialog_captions_button_transition_bg", "volume_ringer_item_bg",
                "volume_dialog_settings_bg_horizontal", "notif_footer_btn_background",
                "qs_media_outline_layout_bg", "qs_media_outline_album_bg", "qs_media_seamless_background"}) {
            Resources resources = context.getResources();
            int id = resources.getIdentifier(name, "drawable", "com.android.systemui");
            Drawable stock = resources.getDrawable(id, context.getTheme());
            Drawable rounded = resources.getDrawable(id, context.getTheme());
            XposedBridge.Param result = XposedBridge.before(load, null, resources, new TypedValue(), id, 0, context.getTheme());
            result.setResult(rounded);
            XposedBridge.after(load, result);
            GradientDrawable gradient = gradient(rounded);
            check(gradient.getCornerRadii() != null && gradient(stock).getCornerRadii() == null, name + " resource isolation");
            checkPath(build, path, gradient, name);
        }
        for (String name : new String[]{"ic_media_play_button_container", "ic_media_pause_button_container"}) {
            Resources resources = context.getResources();
            int id = resources.getIdentifier(name, "drawable", "com.android.systemui");
            Drawable stock = resources.getDrawable(id, context.getTheme());
            XposedBridge.Param result = XposedBridge.before(load, null, resources, new TypedValue(), id, 0, context.getTheme());
            result.setResult(stock);
            XposedBridge.after(load, result);
            Drawable replacement = (Drawable)result.getResult();
            check(Math.abs(replacement.getIntrinsicWidth() - stock.getIntrinsicWidth()) <= 1
                    && Math.abs(replacement.getIntrinsicHeight() - stock.getIntrinsicHeight()) <= 1, name + " dimensions");
            checkPath(build, path, gradient(replacement), name);
        }
        checkSliders(loader);

        Context launcher = context.createPackageContext("com.google.android.apps.nexuslauncher",
                Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
        ClassLoader home = launcher.getClassLoader();
        Class<?> state = home.loadClass("com.android.launcher3.graphics.ThemeManager$IconState");
        Method parse = home.loadClass("com.android.launcher3.graphics.ThemeManager").getDeclaredMethod("parseIconState", state);
        for (int dp : new int[]{0, 8, 44}) {
            XposedBridge.hooks.clear();
            LauncherIconCorners.install(home, dp);
            check(XposedBridge.hooks.containsKey(parse), "launcher icon state hook at " + dp);
            Object iconState = AppearanceAssetsDeviceTest.allocate(state);
            XposedBridge.Param parsed = XposedBridge.before(parse, null, new Object[]{null});
            parsed.setResult(iconState);
            XposedBridge.after(parse, parsed);
            Object shape = state.getField("iconShape").get(iconState);
            Path mask = new Path();
            shape.getClass().getMethod("addToPath", float.class, float.class, float.class, Path.class)
                    .invoke(shape, 0f, 0f, 50f, mask);
            RectF bounds = new RectF();
            mask.computeBounds(bounds, true);
            check(bounds.equals(new RectF(0, 0, 100, 100)), "native icon mask at " + dp + ": " + bounds);
            check(state.getField("iconShapeInfo").get(iconState) != null, "notification dot positions");
        }

        checkDrawerIcons(launcher);
        XposedBridge.hooks.clear();
        int launcherRadiusDp = 15;
        SurfaceCorners.install(home, true, launcherRadiusDp);
        Method apply = null;
        for (java.lang.reflect.Member member : XposedBridge.hooks.keySet()) {
            if (member.getDeclaringClass() == AppWidgetHostView.class && member.getName().equals("applyContent")) {
                apply = (Method)member;
            }
        }
        check(apply != null, "native search widget bind");
        View widget = (View)AppearanceAssetsDeviceTest.allocate(home.loadClass("com.android.launcher3.qsb.OseWidgetView"));
        Field viewContext = View.class.getDeclaredField("mContext");
        viewContext.setAccessible(true);
        viewContext.set(widget, launcher);
        Field viewResources = View.class.getDeclaredField("mResources");
        viewResources.setAccessible(true);
        viewResources.set(widget, launcher.getResources());
        check(widget.getId() == View.NO_ID || widget.getId() == 0, "test the ID-less host");
        Class<?> hotseatType = home.loadClass("com.android.launcher3.Hotseat");
        Object hotseat = AppearanceAssetsDeviceTest.allocate(hotseatType);
        Field searchBar = hotseatType.getField("mQsb");
        searchBar.setAccessible(true);
        searchBar.set(hotseat, widget);
        Field parent = View.class.getDeclaredField("mParent");
        parent.setAccessible(true);
        parent.set(widget, hotseat);
        Context google = context.createPackageContext("com.google.android.googlequicksearchbox", 0);
        Resources g = google.getResources();
        int layout = g.getIdentifier("googleapp_search_widget_background_component", "layout", google.getPackageName());
        FrameLayout content = new FrameLayout(google);
        LayoutInflater.from(google).inflate(layout, content, true);
        ImageView background = content.findViewById(g.getIdentifier("googleapp_search_widget_background",
                "id", google.getPackageName()));
        GradientDrawable search = gradient(background.getDrawable());
        check(search.getCornerRadii() == null, "Google search background before bind");
        XposedBridge.before(apply, widget, content, false, null);
        check(search.getCornerRadii() != null, "Google search background marked on bind without a host ID");
        background.setImageResource(g.getIdentifier("googleapp_search_widget_dynamic_bg", "drawable", google.getPackageName()));
        search = gradient(background.getDrawable());
        XposedBridge.before(apply, widget, content, true, null);
        check(search.getCornerRadii() != null, "Google search background marked after a remote update");
        Path actual = checkPath(build, path, search, "Google search widget");
        Path expected = new Path();
        float radius = launcherRadiusDp * g.getDisplayMetrics().density;
        CapsulePath.set(expected, new RectF(0, 0, 144, 84), radius, radius, radius, radius);
        check(Arrays.equals(actual.approximate(0.1f), expected.approximate(0.1f)),
                "Google search widget uses the desktop icon radius");
        System.out.println("PASS portrait and landscape slider shapes, native volume and notification footer resources, "
                + "Pixel icon masks and the Google hotseat search background");
    }

    private static void checkDrawerIcons(Context launcher) throws Throwable {
        ClassLoader loader = launcher.getClassLoader();
        Class<?> bubble = loader.loadClass("com.android.launcher3.BubbleTextView");
        Class<?> item = loader.loadClass("com.android.launcher3.model.data.ItemInfoWithIcon");
        Class<?> factory = loader.loadClass("com.android.launcher3.icons.BaseIconFactory");
        Class<?> options = loader.loadClass(factory.getName() + "$IconOptions");
        Class<?> shape = loader.loadClass("com.android.launcher3.icons.IconShape");
        Class<?> data = loader.loadClass("com.android.launcher3.icons.BitmapInfo");
        Method bind = bubble.getDeclaredMethod("setStandardIcon", item);
        Method newIcon = data.getMethod("newIcon", Context.class, int.class, shape);
        XposedBridge.hooks.clear();
        LauncherIconCorners.install(loader, 8);
        check(XposedBridge.hooks.containsKey(bind) && XposedBridge.hooks.containsKey(newIcon), "drawer binding hooks");
        int size = 112;
        Object iconFactory = factory.getConstructor(Context.class, int.class, int.class, boolean.class,
                loader.loadClass("com.android.launcher3.icons.IconThemeController"))
                .newInstance(launcher, 320, size, true, null);
        Drawable qq = launcher.getPackageManager().getApplicationIcon("com.tencent.mobileqq").mutate();
        Object bitmap = factory.getMethod("createBadgedIconBitmap", Drawable.class, options)
                .invoke(iconFactory, qq, options.getConstructor().newInstance());
        Object app = AppearanceAssetsDeviceTest.allocate(loader.loadClass("com.android.launcher3.model.data.AppInfo"));
        item.getField("bitmap").set(app, bitmap);
        Object view = AppearanceAssetsDeviceTest.allocate(bubble);
        Field display = bubble.getField("mDisplay");
        Method iconFlags = bubble.getMethod("getIconCreationFlagsForInfo");
        for (int mode : new int[]{1, 8, 9}) {
            display.setInt(view, mode);
            int flags = (Integer)iconFlags.invoke(view);
            check(flags == 0, "drawer requests an unthemed icon");
            XposedBridge.Param binding = XposedBridge.before(bind, view, app);
            try {
                XposedBridge.Param creation = XposedBridge.before(newIcon, bitmap, launcher, flags, null);
                check(creation.args[2] != null && (Integer)creation.args[1] == flags, "drawer explicitly supplies its mask");
                NotificationCornersDeviceTest.checkIconPixels((Drawable)newIcon.invoke(bitmap, creation.args),
                        size, "QQ All Apps icon mode " + mode);
            } finally {
                XposedBridge.after(bind, binding);
            }
        }
        check(XposedBridge.before(newIcon, bitmap, launcher, 0, null).args[2] == null, "drawer scope is restored");
    }

    private static void checkSliders(ClassLoader loader) throws Throwable {
        XposedBridge.hooks.clear();
        SliderCorners.install(loader, 8);
        Method track = null, draw = null, round = null, thumb = null, background = null;
        for (java.lang.reflect.Member member : XposedBridge.hooks.keySet()) {
            switch (member.getName()) {
                case "Track-mnvyFg4": track = (Method)member; break;
                case "invoke":
                    if (member.getDeclaringClass().getName().contains("SliderDefaults")) draw = (Method)member;
                    break;
                case "addRoundRect$default": round = (Method)member; break;
                case "Thumb-9LiSoMs": thumb = (Method)member; break;
                case "background-bw27NRU": background = (Method)member; break;
            }
        }
        check(track != null && draw != null && round != null && thumb != null && background != null, "slider hooks");
        Object state = AppearanceAssetsDeviceTest.allocate(track.getParameterTypes()[0]);
        Object drawing = AppearanceAssetsDeviceTest.allocate(draw.getDeclaringClass());
        drawing.getClass().getField("f$1").set(drawing, state);
        Class<?> scope = loader.loadClass("androidx.compose.ui.graphics.drawscope.DrawScope");
        Object density = Proxy.newProxyInstance(loader, new Class<?>[]{scope}, (proxy, method, args) -> 2f);
        Object pipe = track.getDeclaringClass().getField("trackPath").get(null);
        Path geometry = (Path)pipe.getClass().getField("internalPath").get(pipe);
        Class<?> rr = round.getParameterTypes()[1];
        for (boolean vertical : new boolean[]{false, true}) {
            float width = vertical ? 56 : 160;
            float height = vertical ? 160 : 56;
            long outer = packed(20f), inner = packed(4f);
            Object shape = rr.getConstructor(float.class, float.class, float.class, float.class,
                    long.class, long.class, long.class, long.class).newInstance(0f, 0f, width, height,
                    outer, vertical ? outer : inner, inner, vertical ? inner : outer);
            check(!XposedBridge.before(round, null, pipe, shape).returnEarly, "unrelated Compose path");
            XposedBridge.before(track, null, state);
            XposedBridge.Param scopeParam = XposedBridge.before(draw, drawing, density);
            check(XposedBridge.before(round, null, pipe, shape).returnEarly, "round track replaced");
            RectF actual = new RectF();
            geometry.computeBounds(actual, true);
            check(actual.equals(new RectF(0, 0, width, height)), "slider dimensions " + actual);
            XposedBridge.after(draw, scopeParam);
        }
        XposedBridge.Param thumbScope = XposedBridge.before(thumb, null);
        Object shape = XposedBridge.before(background, null, null, 0L, null).args[2];
        check(shape != null, "thumb shape selected");
        XposedBridge.after(thumb, thumbScope);
    }

    private static long packed(float value) {
        long bits = Float.floatToRawIntBits(value);
        return (bits << 32) | bits;
    }

    private static GradientDrawable gradient(Drawable drawable) {
        if (drawable instanceof LayerDrawable) return gradient(((LayerDrawable)drawable).getDrawable(0));
        if (drawable instanceof DrawableWrapper) return gradient(((DrawableWrapper)drawable).getDrawable());
        return (GradientDrawable)drawable;
    }

    private static Path checkPath(Method build, Field path, GradientDrawable gradient, String label) throws Throwable {
        gradient.setBounds(0, 0, 144, 84);
        Method validRect = GradientDrawable.class.getDeclaredMethod("ensureValidRect");
        validRect.setAccessible(true);
        check((Boolean)validRect.invoke(gradient), label + " drawable bounds");
        XposedBridge.Param result = XposedBridge.before(build, gradient);
        build.invoke(gradient);
        XposedBridge.after(build, result);
        Path actual = (Path)path.get(gradient);
        RectF extent = new RectF();
        actual.computeBounds(extent, true);
        check(extent.equals(new RectF(0, 0, 144, 84)), label + " native drawable bounds " + extent);
        return actual;
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
