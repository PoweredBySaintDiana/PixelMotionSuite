package dev.pixelsuite.appearance;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** Smooth native notification shapes without changing their bounds, paint, or animation state. */
public final class NotificationCorners {
    private static final String ROW = "com.android.systemui.statusbar.notification.row.";
    private static final String ICON_SCOPE = "pixelsuite.notificationIcon.radius";
    private static final String IMPORTED_ICON = "dev.local.sunwindowdemo.features.iconlayers.ImportedIcon";
    private static final String CARD_SCOPE = "pixelsuite.notificationIcon.card";
    private static final String IMPORTED_MASK = "pixelsuite.notificationIcon.importedMask";
    private static boolean installed;
    private static boolean warned;

    private final Set<GradientDrawable> layers =
            Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));
    private final Map<Object, Clip[]> clips = new WeakHashMap<>();
    private final Set<GradientDrawable> iconPlates =
            Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));

    public static synchronized void install(ClassLoader loader, int dp) {
        if (installed) return;
        try {
            NotificationCorners corners = new NotificationCorners();
            corners.hook(loader);
            installed = true;
            try {
                corners.hookIcons(loader, dp);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                Log.w("PixelSuite", "Notification icon corners unavailable", error);
            }
            try {
                hookNativeComplementsIcons(loader, dp);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                Log.w("PixelSuite", "NativeComplements notification icon corners unavailable", error);
            }
            corners.hookDialogs(loader, dp);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warn(error);
        }
    }

    private static void hookNativeComplementsIcons(ClassLoader loader, int dp) throws ReflectiveOperationException {
        Class<?> caching = loader.loadClass("com.android.internal.widget.CachingIconView");
        Class<?> rowIcon = loader.loadClass("com.android.internal.widget.NotificationRowIconView");
        Method drawView = ImageView.class.getDeclaredMethod("onDraw", Canvas.class);
        Method drawIcon = AdaptiveIconDrawable.class.getDeclaredMethod("draw", Canvas.class);
        Field mask = field(AdaptiveIconDrawable.class, "mMaskScaleOnly");
        ThreadLocal<ImageView> card = new ThreadLocal<>();
        ThreadLocal<ImportedMask> masks = ThreadLocal.withInitial(ImportedMask::new);

        // NativeComplements replaces ImageView.mDrawable only around its call to onDraw.
        // Read the actual drawable inside AdaptiveIconDrawable.draw regardless of hook order.
        XC_MethodHook.Unhook viewHook = XposedBridge.hookMethod(drawView, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                Class<?> type = p.thisObject.getClass();
                if (type != caching && type != rowIcon) return;
                p.setObjectExtra(CARD_SCOPE, card.get());
                card.set((ImageView)p.thisObject);
            }

            @Override protected void afterHookedMethod(MethodHookParam p) {
                Class<?> type = p.thisObject.getClass();
                if (type != caching && type != rowIcon) return;
                ImageView previous = (ImageView)p.getObjectExtra(CARD_SCOPE);
                if (previous == null) card.remove();
                else card.set(previous);
            }
        });
        try {
            XposedBridge.hookMethod(drawIcon, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws IllegalAccessException {
                    ImageView view = card.get();
                    if (view == null || view.getDrawable() != p.thisObject
                            || !IMPORTED_ICON.equals(p.thisObject.getClass().getName())) return;
                    AdaptiveIconDrawable icon = (AdaptiveIconDrawable)p.thisObject;
                    Rect bounds = icon.getBounds();
                    if (bounds.isEmpty()) return;
                    Path original = (Path)mask.get(icon);
                    if (original == null) return;
                    float pixels = dp * view.getResources().getDisplayMetrics().density;
                    Path rounded = masks.get().pathFor(bounds.width(), bounds.height(), pixels);
                    mask.set(icon, rounded);
                    p.setObjectExtra(IMPORTED_MASK, original);
                }

                @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                    Object original = p.getObjectExtra(IMPORTED_MASK);
                    if (original != null) mask.set(p.thisObject, original);
                }
            });
        } catch (RuntimeException | LinkageError error) {
            viewHook.unhook();
            throw error;
        }
    }

    private static final class ImportedMask {
        private final Path path = new Path();
        private final RectF bounds = new RectF();
        private float radius = -1;

        Path pathFor(int width, int height, float pixels) {
            float next = CapsulePath.iconRadius(pixels, width, height);
            if (bounds.right != width || bounds.bottom != height || radius != next) {
                bounds.set(0, 0, width, height);
                radius = next;
                CapsulePath.set(path, bounds, radius, radius, radius, radius);
            }
            return path;
        }
    }

    private void hookIcons(ClassLoader loader, int dp) throws ReflectiveOperationException {
        Class<?> iconView = loader.loadClass("com.android.internal.widget.NotificationRowIconView");
        Method load = iconView.getDeclaredMethod("loadAppIcon");
        Method style = iconView.getDeclaredMethod("adjustViewForIconStyle");
        Method resize = AdaptiveIconDrawable.class.getDeclaredMethod("updateMaskBoundsInternal", Rect.class);
        Field mask = field(AdaptiveIconDrawable.class, "mMask");
        Field localMask = field(AdaptiveIconDrawable.class, "mMaskScaleOnly");
        Map<AdaptiveIconDrawable, Float> icons = Collections.synchronizedMap(new WeakHashMap<>());

        XposedBridge.hookMethod(resize, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                if (p.hasThrowable()) return;
                Float radius = icons.get(p.thisObject);
                Rect bounds = (Rect)p.args[0];
                if (bounds.isEmpty() || radius == null) return;
                Path local = (Path)localMask.get(p.thisObject);
                radius = CapsulePath.iconRadius(radius, bounds.width(), bounds.height());
                CapsulePath.set(local, new RectF(0f, 0f, bounds.width(), bounds.height()),
                        radius, radius, radius, radius);
                local.offset(bounds.left, bounds.top, (Path)mask.get(p.thisObject));
            }
        });
        XposedBridge.deoptimizeMethod(
                AdaptiveIconDrawable.class.getDeclaredMethod("updateLayerBounds", Rect.class));

        XposedBridge.hookMethod(load, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (p.hasThrowable() || !(p.getResult() instanceof AdaptiveIconDrawable)) return;
                // AppIconProvider caches icons. Give this row a separate drawable and mask.
                Drawable.ConstantState state = ((AdaptiveIconDrawable)p.getResult()).getConstantState();
                if (state == null) return;
                View view = (View)p.thisObject;
                Drawable copy = state.newDrawable(view.getResources()).mutate();
                if (!(copy instanceof AdaptiveIconDrawable)) return;
                icons.put((AdaptiveIconDrawable)copy, dp * view.getResources().getDisplayMetrics().density);
                p.setResult(copy);
            }
        });
        XposedBridge.hookMethod(style, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (p.hasThrowable()) return;
                View view = (View)p.thisObject;
                Drawable background = view.getBackground();
                if (!(background instanceof GradientDrawable)) return;
                GradientDrawable plate = (GradientDrawable)background.mutate();
                if (!iconPlates.add(plate)) return;
                float radius = dp * view.getResources().getDisplayMetrics().density;
                plate.setShape(GradientDrawable.RECTANGLE);
                registerDialogBackground(plate, radius);
            }
        });
        for (String caller : new String[]{"setImageIcon", "setImageIconAsync"}) {
            XposedBridge.deoptimizeMethod(iconView.getDeclaredMethod(caller, Icon.class));
        }
        XposedBridge.deoptimizeMethod(iconView.getDeclaredMethod("lambda$setImageIconAsync$1"));
        XposedBridge.deoptimizeMethod(iconView.getDeclaredMethod("lambda$setImageIconAsync$2", Icon.class));
        hookBitmapIcons(loader, dp);
    }

    private void hookBitmapIcons(ClassLoader loader, int dp)
            throws ReflectiveOperationException {
        Class<?> provider = loader.loadClass(ROW + "icon.AppIconProviderImpl");
        Class<?> factory = loader.loadClass("com.android.launcher3.icons.BaseIconFactory");
        Class<?> bitmapInfo = loader.loadClass("com.android.launcher3.icons.BitmapInfo");
        Class<?> options = loader.loadClass(factory.getName() + "$IconOptions");
        Method fetch = provider.getDeclaredMethod("fetchAppIconBitmapInfo", factory, String.class, android.os.UserHandle.class);
        Method create = factory.getDeclaredMethod("createBadgedIconBitmap", Drawable.class, options);
        Method generate = loader.loadClass("com.android.launcher3.icons.GraphicsUtils")
                .getDeclaredMethod("generateIconShape", Path.class, int.class);
        Field context = field(factory, "context");
        Field fullBleed = field(options, "drawFullBleed");
        Field flags = field(bitmapInfo, "flags");
        Field icon = field(bitmapInfo, "icon");
        Field defaultShape = field(bitmapInfo, "defaultIconShape");
        Field uiContext = field(provider, "sysuiContext");
        ThreadLocal<Object> activeFactory = new ThreadLocal<>();
        Map<Long, Object> shapes = new ConcurrentHashMap<>();
        XposedBridge.hookMethod(fetch, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                p.setObjectExtra(ICON_SCOPE, activeFactory.get());
                activeFactory.set(p.args[0]);
            }

            @Override protected void afterHookedMethod(MethodHookParam p) {
                Object previous = p.getObjectExtra(ICON_SCOPE);
                if (previous == null) activeFactory.remove();
                else activeFactory.set(previous);
            }
        });
        XposedBridge.hookMethod(create, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws IllegalAccessException {
                if (activeFactory.get() != p.thisObject || p.args[1] == null) return;
                // The simple delegate draws the already-clipped pixels and ignores IconShape.
                fullBleed.set(p.args[1], Boolean.TRUE);
            }

            @Override protected void afterHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                Object info = p.getResult();
                if (activeFactory.get() != p.thisObject || p.hasThrowable() || info == null
                        || (flags.getInt(info) & 0x10) == 0) return;
                Bitmap bitmap = (Bitmap)icon.get(info);
                if (bitmap == null || bitmap.getWidth() != bitmap.getHeight()) return;
                int width = bitmap.getWidth();
                Resources res = ((Context)context.get(p.thisObject)).getResources();
                int id = res.getIdentifier("notification_2025_left_icon_size", "dimen", "android");
                float density = res.getDisplayMetrics().density;
                float displaySize = id == 0 ? 40 * density : res.getDimension(id);
                float radius = CapsulePath.iconRadius(dp * density / displaySize * width, width, width);
                long key = ((long)width << 32) | (Float.floatToIntBits(radius) & 0xffffffffL);
                Object shape = shapes.get(key);
                if (shape == null) {
                    Path path = new Path();
                    CapsulePath.set(path, new RectF(0, 0, width, width), radius, radius, radius, radius);
                    shape = generate.invoke(null, path, width);
                    shapes.putIfAbsent(key, shape);
                }
                defaultShape.set(info, shape);
            }
        });
        XposedBridge.hookMethod(provider.getDeclaredMethod("createIconDrawable", bitmapInfo, boolean.class, boolean.class),
                new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                        if (p.hasThrowable() || !(Boolean)p.args[2] || !(p.getResult() instanceof LayerDrawable)) return;
                        Drawable stroke = ((LayerDrawable)p.getResult()).getDrawable(0);
                        if (!(stroke instanceof GradientDrawable)) return;
                        GradientDrawable outline = (GradientDrawable)stroke;
                        outline.setShape(GradientDrawable.RECTANGLE);
                        iconPlates.add(outline);
                        float density = ((Context)uiContext.get(p.thisObject)).getResources().getDisplayMetrics().density;
                        registerDialogBackground(outline, dp * density);
                    }
                });
        for (Method method : loader.loadClass(provider.getName() + "$$ExternalSyntheticLambda1").getDeclaredMethods()) {
            if (method.getName().equals("invoke")) XposedBridge.deoptimizeMethod(method);
        }
        XposedBridge.deoptimizeMethod(fetch);
    }

    private void hookDialogs(ClassLoader loader, int dp) throws ReflectiveOperationException {
        Class<?> type = loader.loadClass("com.android.systemui.statusbar.phone.SystemUIDialog");
        Field delegate = field(type, "mDelegate");
        XposedBridge.hookMethod(type.getDeclaredMethod("onCreate", Bundle.class), new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                if (p.hasThrowable()) return;
                Object owner = delegate.get(p.thisObject);
                if (owner == null) return;
                String name = owner.getClass().getName();
                if (!name.startsWith("com.android.systemui.qs.tiles.")
                        && !name.startsWith("com.android.systemui.bluetooth.qsdialog.")) return;
                Dialog dialog = (Dialog)p.thisObject;
                if (dialog.getWindow() == null) return;
                Drawable background = dialog.getWindow().getDecorView().getBackground();
                float radius = dp * dialog.getContext().getResources().getDisplayMetrics().density;
                if (background != null) registerDialogBackground(background.mutate(), radius);
                // The connected Wi-Fi row uses its own native ripple background.
                int selected = dialog.getContext().getResources().getIdentifier(
                        "wifi_connected_layout", "id", "com.android.systemui");
                View row = selected == 0 ? null : dialog.findViewById(selected);
                if (row != null && row.getBackground() != null) {
                    registerDialogBackground(row.getBackground().mutate(), radius);
                }
            }
        });
    }

    private void registerDialogBackground(Drawable drawable, float radius) {
        if (drawable instanceof GradientDrawable) {
            GradientDrawable layer = (GradientDrawable)drawable;
            if (layer.getShape() != GradientDrawable.RECTANGLE) return;
            if (radius == 0f) {
                layer.setCornerRadii(null);
                layer.setCornerRadius(0f);
            } else {
                layers.add(layer);
                layer.setCornerRadii(new float[]{radius, radius, radius, radius, radius, radius, radius, radius});
            }
        } else if (drawable instanceof InsetDrawable) {
            registerDialogBackground(((InsetDrawable)drawable).getDrawable(), radius);
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable list = (LayerDrawable)drawable;
            for (int i = 0; i < list.getNumberOfLayers(); i++) {
                registerDialogBackground(list.getDrawable(i), radius);
            }
        }
    }

    private void hook(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> row = Class.forName(ROW + "ActivatableNotificationView", false, loader);
        Class<?> expandable = Class.forName(ROW + "ExpandableNotificationRow", false, loader);
        Class<?> background = Class.forName(ROW + "NotificationBackgroundView", false, loader);
        Method setup = background.getDeclaredMethod("setCustomBackground$1");
        Method getClip = row.getDeclaredMethod("getClipPath", boolean.class);
        Method build = GradientDrawable.class.getDeclaredMethod("buildPathIfDirty");
        Field backgroundDrawable = field(background, "mBackground");
        Field stockRadii = field(row, "mTmpCornerRadii");
        Field dirty = field(GradientDrawable.class, "mPathIsDirty");
        Field bounds = field(GradientDrawable.class, "mRect");
        Field path = field(GradientDrawable.class, "mPath");
        Field state = field(GradientDrawable.class, "mGradientState");
        Field radii = field(state.getType(), "mRadiusArray");

        ArrayList<XC_MethodHook.Unhook> hooks = new ArrayList<>();
        try {
            hooks.add(XposedBridge.hookMethod(setup, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.hasThrowable()) return;
                    try {
                        Object drawable = backgroundDrawable.get(p.thisObject);
                        if (!(drawable instanceof LayerDrawable)) return;
                        LayerDrawable background = (LayerDrawable)drawable;
                        for (int i = 0; i < background.getNumberOfLayers(); i++) {
                            if (background.getDrawable(i) instanceof GradientDrawable) {
                                GradientDrawable layer = (GradientDrawable)background.getDrawable(i);
                                layers.add(layer);
                                dirty.setBoolean(layer, true);
                            }
                        }
                    } catch (IllegalAccessException | RuntimeException error) {
                        warn(error);
                    }
                }
            }));
            hooks.add(XposedBridge.hookMethod(build, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    if (!layers.contains(p.thisObject)) return;
                    try {
                        if (dirty.getBoolean(p.thisObject)) p.setObjectExtra("pixelsuite.smoothBackground", true);
                    } catch (IllegalAccessException error) {
                        warn(error);
                    }
                }

                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.hasThrowable() || p.getObjectExtra("pixelsuite.smoothBackground") == null) return;
                    try {
                        float[] corners = (float[]) radii.get(state.get(p.thisObject));
                        if (corners == null) return;
                        Path shape = (Path)path.get(p.thisObject);
                        RectF rect = (RectF)bounds.get(p.thisObject);
                        if (iconPlates.contains(p.thisObject)) {
                            float radius = CapsulePath.iconRadius(corners[0], rect.width(), rect.height());
                            CapsulePath.set(shape, rect, radius, radius, radius, radius);
                        } else {
                            update(shape, rect, corners);
                        }
                    } catch (IllegalAccessException | RuntimeException error) {
                        warn(error);
                    }
                }
            }));
            hooks.add(XposedBridge.hookMethod(getClip, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.hasThrowable() || !(p.getResult() instanceof Path)) return;
                    Path nativePath = (Path)p.getResult();
                    if (nativePath.isEmpty()) return;
                    try {
                        float[] corners = (float[])stockRadii.get(p.thisObject);
                        if (corners[0] == 0 && corners[4] == 0) return;
                        Clip[] pair = clips.computeIfAbsent(p.thisObject, ignored -> new Clip[]{new Clip(), new Clip()});
                        Clip clip = pair[(Boolean)p.args[0] ? 1 : 0];
                        p.setResult(clip.update(nativePath, corners));
                    } catch (IllegalAccessException | RuntimeException error) {
                        warn(error);
                    }
                }
            }));

            Method deopt = XposedBridge.class.getMethod("deoptimizeMethod", Member.class);
            deopt.invoke(null, GradientDrawable.class.getMethod("draw", Canvas.class));
            deopt.invoke(null, GradientDrawable.class.getMethod("getOutline", Outline.class));
            deopt.invoke(null, row.getDeclaredMethod("drawChild", Canvas.class, View.class, long.class));
            Class<?> outline = Class.forName(ROW + "ExpandableOutlineView$1", false, loader);
            Class<?> shelf = Class.forName("com.android.systemui.statusbar.NotificationShelf", false, loader);
            deopt.invoke(null, outline.getDeclaredMethod("getOutline", View.class, Outline.class));
            deopt.invoke(null, expandable.getDeclaredMethod("getCustomClipPath", View.class));
            deopt.invoke(null, expandable.getDeclaredMethod("onDensityOrFontScaleChanged"));
            deopt.invoke(null, expandable.getDeclaredMethod("updateBackgroundColorsOfSelf"));
            deopt.invoke(null, row.getDeclaredMethod("onFinishInflate"));
            deopt.invoke(null, shelf.getDeclaredMethod("onFinishInflate"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            for (XC_MethodHook.Unhook hook : hooks) if (hook != null) hook.unhook();
            throw error;
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void update(Path path, RectF bounds, float[] corners) {
        CapsulePath.set(path, bounds, corners[0], corners[2], corners[4], corners[6]);
    }

    private static final class Clip {
        private final Path path = new Path();
        private final RectF bounds = new RectF();
        private final RectF previousBounds = new RectF();
        private float top, bottom;

        Path update(Path original, float[] corners) {
            original.computeBounds(bounds, true);
            if (!bounds.equals(previousBounds) || top != corners[0] || bottom != corners[4]) {
                CapsulePath.set(path, bounds, corners[0], corners[2], corners[4], corners[6]);
                previousBounds.set(bounds);
                top = corners[0];
                bottom = corners[4];
            }
            return path;
        }
    }

    private static void warn(Throwable error) {
        if (warned) return;
        warned = true;
        Log.w("PixelSuite", "Continuous notification corners unavailable", error);
    }

    private NotificationCorners() {}
}
