package dev.pixelsuite.appearance;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.Picture;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.AttributeSet;
import android.widget.ImageView;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** Exercise the port with Android Path and the phone's native notification background layers. */
final class NotificationCornersDeviceTest {
    private static int checks;

    private static void check(boolean condition, String detail) {
        checks++;
        if (!condition) throw new AssertionError(detail);
    }

    static void run(Context context) throws Throwable {
        Path path = new Path();
        RectF bounds = new RectF();
        RectF actual = new RectF();
        bounds.set(0, 0, 1305, 112);
        CapsulePath.set(path, bounds, 76, 76, 76, 76);
        checkConvexContour(path, "landscape shelf (1305 x 112, radius 76)");
        for (int width : new int[]{18, 48, 96, 400, 900}) {
            for (int height : new int[]{18, 48, 96, 210, 400}) {
                bounds.set(12, 6, 12 + width, 6 + height);
                float limit = Math.min(width, height) * 0.5f;
                for (float value : new float[]{0, 1, 8, 20, 28, 40, limit - 0.1f, limit, limit + 0.1f, 500}) {
                    for (float bottom : new float[]{0, value / 2, value}) {
                        CapsulePath.set(path, bounds, value, value, bottom, bottom);
                        path.computeBounds(actual, true);
                        String dimensions = bounds + " / " + value + " / " + bottom;
                        check(actual.equals(bounds), "bounds " + dimensions + " " + actual);
                        checkConvexContour(path, dimensions);
                        Outline outline = new Outline();
                        outline.setPath(path);
                        check(outline.canClip(), "outline " + dimensions);
                    }
                }
            }
        }
        bounds.set(0, 0, 240, 88);
        CapsulePath.set(path, bounds, 28, 28, 28, 28);
        Path stock = new Path();
        stock.addRoundRect(bounds, 28, 28, Path.Direction.CW);
        check(different(stock, path), "same radius has a distinct, smooth outline");

        ClassLoader loader = context.getClassLoader();
        NotificationCorners.install(loader, 8);
        check(XposedBridge.hooks.size() == 12, "notification, icon and dialog hooks load on the phone");
        Class<?> type = loader.loadClass("com.android.systemui.statusbar.notification.row.NotificationBackgroundView");
        Class<?> shelf = loader.loadClass("com.android.systemui.statusbar.notification.shelf.NotificationShelfBackgroundView");
        Object view = shelf.getConstructor(Context.class).newInstance(context);
        Method setup = type.getDeclaredMethod("setCustomBackground$1");
        XposedBridge.Param setupArgs = XposedBridge.before(setup, view);
        setup.invoke(view);
        XposedBridge.after(setup, setupArgs);
        type.getDeclaredMethod("setRadius", float.class, float.class).invoke(view, 28f, 28f);
        LayerDrawable background = (LayerDrawable)type.getField("mBackground").get(view);
        background.setBounds(0, 0, 240, 88);
        Bitmap bitmap = Bitmap.createBitmap(240, 88, Bitmap.Config.ARGB_8888);
        background.draw(new Canvas(bitmap));
        Method build = GradientDrawable.class.getDeclaredMethod("buildPathIfDirty");
        build.setAccessible(true);
        java.lang.reflect.Field pathField = GradientDrawable.class.getDeclaredField("mPath");
        pathField.setAccessible(true);
        java.lang.reflect.Field dirty = GradientDrawable.class.getDeclaredField("mPathIsDirty");
        dirty.setAccessible(true);
        GradientDrawable baseLayer = (GradientDrawable) background.getDrawable(0);
        dirty.setBoolean(baseLayer, true);
        XposedBridge.Param buildArgs = XposedBridge.before(build, baseLayer);
        build.invoke(baseLayer);
        XposedBridge.after(build, buildArgs);
        Path result = (Path)pathField.get(baseLayer);
        check(!different(path, result), "actual notification background uses Capsule path");

        type.getDeclaredMethod("setRadius", float.class, float.class).invoke(view, 76f, 76f);
        background.setBounds(0, 0, 1305, 112);
        buildArgs = XposedBridge.before(build, baseLayer);
        build.invoke(baseLayer);
        XposedBridge.after(build, buildArgs);
        checkConvexContour(result, "native shelf background");

        GradientDrawable unrelated = new GradientDrawable();
        unrelated.setBounds(0, 0, 240, 88);
        unrelated.setCornerRadii(new float[]{28, 28, 28, 28, 28, 28, 28, 28});
        buildArgs = XposedBridge.before(build, unrelated);
        build.invoke(unrelated);
        XposedBridge.after(build, buildArgs);
        check(!different(stock, (Path)pathField.get(unrelated)), "unrelated drawables retain their own outline");

        Class<?> row = loader.loadClass("com.android.systemui.statusbar.notification.row.ActivatableNotificationView");
        Method clip = row.getDeclaredMethod("getClipPath", boolean.class);
        Class<?> expandable = loader.loadClass("com.android.systemui.statusbar.notification.row.ExpandableNotificationRow");
        Object nativeRow = expandable.getConstructor(Context.class, AttributeSet.class, Context.class)
                .newInstance(context, null, context);
        row.getField("mAlwaysRoundBothCorners").setBoolean(nativeRow, true);
        row.getField("mHasCustomOutline").setBoolean(nativeRow, true);
        ((Rect)row.getField("mOutlineRect").get(nativeRow)).set(0, 0, 240, 88);
        Object roundable = row.getField("mRoundableState").get(nativeRow);
        roundable.getClass().getField("maxRadius").setFloat(roundable, 28f);
        XposedBridge.Param clipArgs = XposedBridge.before(clip, nativeRow, false);
        clipArgs.setResult(clip.invoke(nativeRow, false));
        XposedBridge.after(clip, clipArgs);
        check(!different(path, (Path)clipArgs.getResult()), "row outline and clip match the background");
        checkNotificationIcon(context);
        checkOtherSurfaces(context);
        System.out.println("PASS continuous notification corners: " + checks + " checks");
    }

    private static void checkNotificationIcon(Context context) throws Throwable {
        check(CapsulePath.iconRadius(80f, 100f, 60f) == 24f, "short icon box retains a straight edge");
        Class<?> type = context.getClassLoader().loadClass("com.android.internal.widget.NotificationRowIconView");
        android.widget.ImageView view = (android.widget.ImageView)type.getConstructor(Context.class).newInstance(context);
        AdaptiveIconDrawable original = new AdaptiveIconDrawable(new ColorDrawable(Color.BLUE), new ColorDrawable(Color.RED));
        original.setBounds(0, 0, 120, 120);
        Method load = type.getDeclaredMethod("loadAppIcon");
        XposedBridge.Param loaded = XposedBridge.before(load, view);
        loaded.setResult(original);
        XposedBridge.after(load, loaded);
        AdaptiveIconDrawable copy = (AdaptiveIconDrawable)loaded.getResult();
        check(copy != original, "notification style owns a separate drawable");
        Rect bounds = new Rect(3, 4, 123, 124);
        copy.setBounds(bounds);
        Method resize = AdaptiveIconDrawable.class.getDeclaredMethod("updateMaskBoundsInternal", Rect.class);
        XposedBridge.after(resize, XposedBridge.before(resize, copy, bounds));
        Path expected = new Path();
        float radius = 8 * context.getResources().getDisplayMetrics().density;
        CapsulePath.set(expected, new RectF(bounds), radius, radius, radius, radius);
        check(!different(expected, copy.getIconMask()), "adaptive app icon uses the configured mask");
        expected.offset(-3, -4);
        check(different(expected, original.getIconMask()), "cached app icon keeps its original mask");

        int plateId = context.getResources().getIdentifier("notification_icon_circle", "drawable", "android");
        GradientDrawable plate = (GradientDrawable)context.getDrawable(plateId).mutate();
        view.setBackground(plate);
        Method style = type.getDeclaredMethod("adjustViewForIconStyle");
        XposedBridge.after(style, XposedBridge.before(style, view));
        check(plate.getShape() == GradientDrawable.RECTANGLE && plate.getCornerRadii()[0] == radius,
                "native small-icon plate takes the same radius");
        checkCachedNotificationIcon(context);
        checkNativeComplementsIcon(context, view);
    }

    private static void checkNativeComplementsIcon(Context context, ImageView row) throws Throwable {
        int size = 112;
        Context nativeComplements;
        try {
            nativeComplements = context.createPackageContext("dev.nativecomplements.module",
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
        } catch (PackageManager.NameNotFoundException absent) {
            System.out.println("SKIP NativeComplements notification drawing (module absent)");
            return;
        }
        ClassLoader loader = nativeComplements.getClassLoader();
        String prefix = "dev.local.sunwindowdemo.features.iconlayers.";
        Class<?> importedType = loader.loadClass(prefix + "ImportedIcon");
        Class<?> cards = loader.loadClass(prefix + "NotificationCardIcons");
        Class<?> draw = loader.loadClass(cards.getName() + "$Draw");
        Method drawWith = cards.getDeclaredMethod("drawWith", ImageView.class, Drawable.class, draw);
        drawWith.setAccessible(true);
        Object handler = AppearanceAssetsDeviceTest.allocate(cards);
        Field displayed = ImageView.class.getDeclaredField("mDrawable");
        displayed.setAccessible(true);
        Field drawableField = cards.getDeclaredField("drawable");
        drawableField.setAccessible(true);
        drawableField.set(handler, displayed);

        Bitmap blue = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
        blue.eraseColor(Color.BLUE);
        Bitmap red = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
        red.eraseColor(Color.RED);
        Drawable imported = (Drawable)importedType.getConstructor(android.content.res.Resources.class,
                Bitmap.class, Bitmap.class, Bitmap.class).newInstance(context.getResources(), blue, red, null);
        Drawable original = new ColorDrawable(Color.GREEN);
        original.setBounds(0, 0, size, size);
        displayed.set(row, original);
        Field mask = AdaptiveIconDrawable.class.getDeclaredField("mMaskScaleOnly");
        mask.setAccessible(true);
        Object nativeMask = mask.get(imported);
        Method viewDraw = ImageView.class.getDeclaredMethod("onDraw", Canvas.class);
        Method iconDraw = AdaptiveIconDrawable.class.getMethod("draw", Canvas.class);
        for (boolean scopeFirst : new boolean[]{false, true}) {
            Bitmap frame = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(frame);
            XposedBridge.Param outer = scopeFirst ? XposedBridge.before(viewDraw, row, canvas) : null;
            Object callback = Proxy.newProxyInstance(loader, new Class<?>[]{draw}, (proxy, method, args) -> {
                check(displayed.get(row) == imported, "NativeComplements supplied the live card icon");
                XposedBridge.Param inner = scopeFirst ? null : XposedBridge.before(viewDraw, row, canvas);
                XposedBridge.Param shape = XposedBridge.before(iconDraw, imported, canvas);
                try {
                    imported.draw(canvas);
                } finally {
                    XposedBridge.after(iconDraw, shape);
                    if (inner != null) XposedBridge.after(viewDraw, inner);
                }
                return null;
            });
            try {
                drawWith.invoke(handler, row, imported, callback);
            } finally {
                if (outer != null) XposedBridge.after(viewDraw, outer);
            }
            check(frame.getPixel(14, 14) == Color.RED && Color.alpha(frame.getPixel(0, 0)) == 0,
                    "imported artwork uses smooth corners in both hook orders");
            check(displayed.get(row) == original && mask.get(imported) == nativeMask && imported.getBounds().isEmpty(),
                    "both modules restore original draw state");
        }
        imported.setBounds(0, 0, size, size);
        Bitmap plain = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(plain);
        XposedBridge.Param outside = XposedBridge.before(iconDraw, imported, canvas);
        imported.draw(canvas);
        XposedBridge.after(iconDraw, outside);
        check(Color.alpha(plain.getPixel(14, 14)) == 0, "non-notification artwork keeps its native mask");
        System.out.println("PASS NativeComplements notification-card replacement drawing in both hook orders");
    }

    private static void checkCachedNotificationIcon(Context context) throws Throwable {
        ClassLoader loader = context.getClassLoader();
        Class<?> factoryType = loader.loadClass("com.android.launcher3.icons.BaseIconFactory");
        int size = 112;
        Object factory = factoryType.getConstructor(Context.class, int.class, int.class)
                .newInstance(context, 320, size);
        Class<?> options = loader.loadClass(factoryType.getName() + "$IconOptions");
        Method create = factoryType.getMethod("createBadgedIconBitmap", Drawable.class, options);
        java.lang.reflect.Field fullBleed = options.getField("drawFullBleed");
        Class<?> provider = loader.loadClass("com.android.systemui.statusbar.notification.row.icon.AppIconProviderImpl");
        Method fetch = provider.getDeclaredMethod("fetchAppIconBitmapInfo", factoryType, String.class,
                android.os.UserHandle.class);
        Drawable qq = context.getPackageManager().getApplicationIcon("com.tencent.mobileqq").mutate();
        Object settings = options.getConstructor().newInstance();
        XposedBridge.before(create, factory, qq, settings);
        check(fullBleed.get(settings) == null, "unrelated icon factory keeps its bitmap settings");
        XposedBridge.Param scope = XposedBridge.before(fetch, null, factory, "com.tencent.mobileqq", android.os.Process.myUserHandle());
        try {
            XposedBridge.Param generation = XposedBridge.before(create, factory, qq, settings);
            check(Boolean.TRUE.equals(fullBleed.get(settings)), "the notification factory keeps the complete source image");
            Object info = create.invoke(factory, generation.args);
            generation.setResult(info);
            XposedBridge.after(create, generation);
            Class<?> data = info.getClass();
            check((data.getField("flags").getInt(info) & 0x10) != 0, "bitmap uses the shape-aware renderer");
            Object owner = AppearanceAssetsDeviceTest.allocate(provider);
            Field uiContext = provider.getField("sysuiContext");
            uiContext.setAccessible(true);
            uiContext.set(owner, context);
            Drawable icon = (Drawable)provider.getMethod("createIconDrawable", data, boolean.class, boolean.class)
                    .invoke(owner, info, false, false);
            checkIconPixels(icon, size, "QQ notification icon");
        } finally {
            XposedBridge.after(fetch, scope);
        }
        Object later = options.getConstructor().newInstance();
        XposedBridge.before(create, factory, qq, later);
        check(fullBleed.get(later) == null, "icon factory scope is restored after generating bitmap");
    }

    static void checkIconPixels(Drawable icon, int size, String label) {
        Picture picture = new Picture();
        icon.setBounds(0, 0, size, size);
        icon.draw(picture.beginRecording(size, size));
        picture.endRecording();
        Bitmap raster = Bitmap.createBitmap(picture, size, size, Bitmap.Config.ARGB_8888);
        int corner = size / 6;
        check(Color.alpha(raster.getPixel(corner, corner)) > 200
                && Color.alpha(raster.getPixel(0, 0)) < 32, label + " renders the rounded-square corner area");
    }

    private static void checkOtherSurfaces(Context context) throws Throwable {
        ClassLoader loader = context.getClassLoader();
        int original = XposedBridge.hooks.size();
        TileCorners.install(loader, 8);
        check(XposedBridge.hooks.size() == original + 7, "QS Compose, footer and transition hooks resolve");
        Method tileContent = XposedBridge.hooks.keySet().stream().filter(m -> m.getName().equals("LargeTileContent"))
                .map(Method.class::cast).findFirst().orElseThrow();
        Object[] arguments = new Object[16];
        arguments[15] = 0x200;
        XposedBridge.Param tile = XposedBridge.before(tileContent, null, arguments);
        Object shape = tile.args[9];
        check(shape != null && (Integer)tile.args[15] == 0, "large tile gets its icon box shape at Compose entry");
        arguments[9] = new Object();
        check(XposedBridge.before(tileContent, null, arguments).args[9] == shape,
                "live tile replaces the explicit icon box shape");
        Method outline = XposedBridge.hooks.keySet().stream().filter(m -> m.getName().equals("createOutline-Pq9zytI"))
                .map(Method.class::cast).findFirst().orElseThrow();
        Class<?> densityKt = loader.loadClass("androidx.compose.ui.unit.DensityKt");
        Object density = densityKt.getDeclaredMethod("Density", float.class, float.class).invoke(null, 2f, 1f);
        Object direction = outline.getParameterTypes()[1].getEnumConstants()[0];
        long sizes = ((long)Float.floatToIntBits(120) << 32) | (Float.floatToIntBits(64) & 0xffffffffL);
        XposedBridge.Param rounded = XposedBridge.before(outline, shape, sizes, direction, density);
        rounded.setResult(outline.invoke(shape, rounded.args));
        XposedBridge.after(outline, rounded);
        check(rounded.getResult().getClass().getName().endsWith("$Generic"), "tile icon box emits a path outline");
        Method transition = loader.loadClass("com.android.compose.animation.TransitionDelegate$transitionController$1")
                .getDeclaredMethod("createAnimatorState");
        XposedBridge.Param scope = XposedBridge.before(transition, null);
        try {
            XposedBridge.Param animationOutline = XposedBridge.before(outline, shape, sizes, direction, density);
            animationOutline.setResult(outline.invoke(shape, animationOutline.args));
            XposedBridge.after(outline, animationOutline);
            check(animationOutline.getResult().getClass().getName().endsWith("$Rounded"),
                    "popup animation reads the native rounded outline");
        } finally {
            XposedBridge.after(transition, scope);
        }
        XposedBridge.Param drawingOutline = XposedBridge.before(outline, shape, sizes, direction, density);
        drawingOutline.setResult(outline.invoke(shape, drawingOutline.args));
        XposedBridge.after(outline, drawingOutline);
        check(drawingOutline.getResult().getClass().getName().endsWith("$Generic"), "drawing scope resumes after animation read");
        checkNativePopupTransition(context, transition, outline, shape, direction, density);
        Method text = XposedBridge.hooks.keySet().stream().filter(m -> m.getName().equals("AnimatedFooterTextButton"))
                .map(Method.class::cast).findFirst().orElseThrow();
        Method number = XposedBridge.hooks.keySet().stream().filter(m -> m.getName().equals("NumberButton"))
                .map(Method.class::cast).findFirst().orElseThrow();
        Method expandable = XposedBridge.hooks.keySet().stream().filter(m -> m.getName().equals("Expandable-d-u11N4"))
                .map(Method.class::cast).findFirst().orElseThrow();
        Object nativeShape = new Object();
        Object model = AppearanceAssetsDeviceTest.allocate(loader.loadClass(
                "com.android.systemui.qs.footer.ui.viewmodel.FooterActionsForegroundServicesButtonViewModel"));
        XposedBridge.Param textButton = XposedBridge.before(text, null, model);
        Object footerShape = XposedBridge.before(expandable, null, 0L, nativeShape).args[1];
        check(footerShape != nativeShape, "foreground services text button uses configured shape");
        XposedBridge.after(text, textButton);
        check(XposedBridge.before(expandable, null, 0L, nativeShape).args[1] == nativeShape,
                "other footer controls keep their own shape");
        XposedBridge.Param numberButton = XposedBridge.before(number, null);
        check(XposedBridge.before(expandable, null, 0L, nativeShape).args[1] == footerShape,
                "compact foreground services button uses the same shape");
        XposedBridge.after(number, numberButton);
        checkNativePopupTransition(context, transition, outline, footerShape, direction, density);
        ShadeCorners.install(loader);
        check(XposedBridge.hooks.size() == original + 9, "shade scrim and clipping hooks resolve");
        Context launcher = context.createPackageContext("com.google.android.apps.nexuslauncher",
                Context.CONTEXT_IGNORE_SECURITY | Context.CONTEXT_INCLUDE_CODE);
        RecentsCorners.install(launcher.getClassLoader(), 8);
        check(XposedBridge.hooks.size() == original + 15, "thumbnail, live handoff, title and menu hooks resolve");

        ClassLoader launcherLoader = launcher.getClassLoader();
        Class<?> swipe = launcherLoader.loadClass("com.android.quickstep.AbsSwipeUpHandler");
        Method handoff = swipe.getDeclaredMethod("setupLauncherUiAfterSwipeUpToRecentsAnimation");
        check(XposedBridge.hooks.containsKey(handoff), "live handoff runs on the native recents completion path");
        Class<?> thumbnail = launcherLoader.loadClass("com.android.quickstep.task.thumbnail.TaskThumbnailView");
        android.view.View view = (android.view.View)thumbnail.getConstructor(Context.class).newInstance(launcher);
        thumbnail.getDeclaredMethod("setCornerRadius", float.class).invoke(view, 40f);
        view.setScaleX(0.8f);
        view.setScaleY(0.7f);
        Rect crop = new Rect(10, 20, 410, 360);
        thumbnail.getDeclaredMethod("setOutlineBounds", Rect.class).invoke(view, crop);
        Class<?> provider = launcherLoader.loadClass(thumbnail.getName() + "$onAttachedToWindow$1");
        Object instance = provider.getConstructor(thumbnail).newInstance(view);
        Method nativeOutline = provider.getDeclaredMethod("getOutline", android.view.View.class, Outline.class);
        Outline output = new Outline();
        XposedBridge.Param args = XposedBridge.before(nativeOutline, instance, view, output);
        nativeOutline.invoke(instance, view, output);
        XposedBridge.after(nativeOutline, args);
        check(!output.isEmpty() && output.canClip(), "recents scaled thumbnail maintains a clippable outline");

        int theme = context.getResources().getIdentifier("Theme.SystemUI.Dialog", "style", "com.android.systemui");
        android.view.ContextThemeWrapper themed = new android.view.ContextThemeWrapper(context, theme);
        android.content.res.TypedArray attrs = themed.obtainStyledAttributes(new int[]{android.R.attr.windowBackground});
        try {
            Drawable backdrop = attrs.getDrawable(0);
            check(containsGradient(backdrop), "native tile dialog theme supplies a gradient background: "
                    + (backdrop == null ? "absent" : backdrop.getClass().getName()));
        } finally {
            attrs.recycle();
        }
    }

    private static void checkNativePopupTransition(Context context, Method transition, Method outline,
            Object shape, Object direction, Object density) throws Throwable {
        ClassLoader loader = context.getClassLoader();
        String systemUi = "com.android.systemui.";
        String animation = systemUi + "animation.";
        Class<?> expandableArg = loader.loadClass(animation + "Expandable");
        Class<?> cuj = loader.loadClass(animation + "DialogCuj");
        Class<?> dialogController = loader.loadClass(animation + "DialogTransitionAnimator$Controller");
        Class<?> dialogAnimator = loader.loadClass(animation + "DialogTransitionAnimator");
        Class<?> dialog = loader.loadClass(systemUi + "statusbar.phone.SystemUIDialog");
        Class<?> customTile = loader.loadClass(systemUi + "qs.external.CustomTile");
        Class<?> tile = loader.loadClass(systemUi + "qs.tileimpl.QSTileImpl");
        check(customTile.getDeclaredMethod("handleClick", expandableArg).getReturnType() == void.class
                        && tile.getDeclaredMethod("handleLongClick", expandableArg).getReturnType() == void.class,
                "custom tile receives a native animation source for tap and long press");
        check(dialogController.isAssignableFrom(expandableArg.getMethod("dialogTransitionController", cuj).getReturnType())
                        && dialog.getField("mDialogTransitionAnimator").getType() == dialogAnimator
                        && dialogAnimator.getMethod("show", android.app.Dialog.class, dialogController, boolean.class)
                                .getReturnType() == boolean.class,
                "network menu uses the native dialog animator contract");
        Class<?> controllerType = transition.getDeclaringClass();
        Class<?> delegateType = loader.loadClass("com.android.compose.animation.TransitionDelegate");
        Class<?> expandableType = loader.loadClass("com.android.compose.animation.ExpandableControllerImpl");
        Class<?> stateType = loader.loadClass(expandableType.getName() + "$mMutableTransitionState$1");
        Class<?> rectType = loader.loadClass("androidx.compose.ui.geometry.Rect");
        Object bounds = rectType.getConstructor(float.class, float.class, float.class, float.class)
                .newInstance(12f, 24f, 132f, 88f);
        Object state = loader.loadClass("androidx.compose.runtime.SnapshotStateKt")
                .getMethod("mutableStateOf$default", Object.class).invoke(null, bounds);
        Object expandable = AppearanceAssetsDeviceTest.allocate(expandableType);
        expandableType.getField("boundsInComposeViewRoot$delegate").set(expandable, state);
        Object mutableState = AppearanceAssetsDeviceTest.allocate(stateType);
        stateType.getField("this$0").set(mutableState, expandable);
        Object delegate = AppearanceAssetsDeviceTest.allocate(delegateType);
        delegateType.getField("mutableTransitionState").set(delegate, mutableState);
        delegateType.getField("composeViewRoot").set(delegate, new android.view.View(context));
        delegateType.getField("layoutDirection").set(delegate, direction);
        delegateType.getField("density").set(delegate, density);
        Class<?> shapeType = loader.loadClass("androidx.compose.ui.graphics.Shape");
        Object bridge = Proxy.newProxyInstance(loader, new Class<?>[]{shapeType}, (proxy, method, args) -> {
            XposedBridge.Param read = XposedBridge.before(outline, shape, args);
            read.setResult(outline.invoke(shape, args));
            XposedBridge.after(outline, read);
            return read.getResult();
        });
        delegateType.getField("shape").set(delegate, bridge);
        Object controller = AppearanceAssetsDeviceTest.allocate(controllerType);
        controllerType.getField("this$0").set(controller, delegate);
        controllerType.getField("rootLocationOnScreen").set(controller, new int[2]);

        try {
            transition.invoke(controller);
            throw new AssertionError("generic tile outline should reproduce the old exception");
        } catch (java.lang.reflect.InvocationTargetException error) {
            check(error.getCause() instanceof IllegalStateException
                    && error.getCause().getMessage().contains("ExpandableState only supports"),
                    "native transition reproduces the exact SystemUI crash");
        }
        XposedBridge.Param scope = XposedBridge.before(transition, controller);
        try {
            Object animator = transition.invoke(controller);
            check(animator.getClass().getField("topCornerRadius").getFloat(animator) == 16f,
                    "native popup transition accepts the configured radius");
        } finally {
            XposedBridge.after(transition, scope);
        }
    }

    private static boolean containsGradient(Drawable drawable) {
        if (drawable instanceof GradientDrawable) return true;
        if (drawable instanceof InsetDrawable) return containsGradient(((InsetDrawable)drawable).getDrawable());
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable)drawable;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                if (containsGradient(layers.getDrawable(i))) return true;
            }
        }
        return false;
    }

    private static boolean different(Path a, Path b) {
        Path delta = new Path();
        if (!delta.op(a, b, Path.Op.XOR)) throw new AssertionError("Path XOR failed");
        return !delta.isEmpty();
    }

    private static void checkConvexContour(Path path, String dimensions) {
        float[] points = path.approximate(0.01f);
        // The final point duplicates the first for our closed clockwise contour.
        int end = points.length - 3;
        for (int i = 0; i < end; i += 3) {
            int previous = (i + end - 3) % end;
            int next = (i + 3) % end;
            double dx = points[next + 1] - points[previous + 1];
            double dy = points[next + 2] - points[previous + 2];
            double cross = (points[i + 1] - points[previous + 1]) * dy
                    - (points[i + 2] - points[previous + 2]) * dx;
            if (cross < -0.01 * Math.hypot(dx, dy)) {
                throw new AssertionError("concave contour " + dimensions);
            }
        }
        checks++;
    }
}
