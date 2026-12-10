package dev.pixelsuite.appearance;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Path;
import android.graphics.PathIterator;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/** Feed the Launcher icon factory and icon morphs the same normalized shape. */
public final class LauncherIconCorners {
    public static void install(ClassLoader loader, int dp) {
        try {
            Class<?> manager = loader.loadClass("com.android.launcher3.graphics.ThemeManager");
            Class<?> state = loader.loadClass(manager.getName() + "$IconState");
            Class<?> shape = loader.loadClass("com.android.launcher3.graphics.ShapeDelegate$GenericPathShape");
            Class<?> dots = loader.loadClass("com.android.launcher3.icons.DotRenderer");
            Class<?> provider = loader.loadClass("com.android.launcher3.icons.LauncherIconProviderImpl");
            Class<?> providerBase = loader.loadClass("com.android.launcher3.icons.IconProvider");
            Class<?> persisted = loader.loadClass("com.android.launcher3.icons.PersistedItemState");
            Method parse = manager.getDeclaredMethod("parseIconState", state);
            Method update = provider.getDeclaredMethod("updateSystemState");
            Method dot = dots.getDeclaredMethod("a", Path.class, float.class, float.class);
            dot.setAccessible(true);
            Constructor<?> dotInfo = loader.loadClass(dots.getName() + "$IconShapeInfo")
                    .getDeclaredConstructor(PointF.class, PointF.class);
            dotInfo.setAccessible(true);
            Method append = shape.getDeclaredMethod("addToPath", float.class, float.class, float.class, Path.class);
            Field iconMask = state.getField("iconMask");
            Field iconShape = state.getField("iconShape");
            Field iconShapeInfo = state.getField("iconShapeInfo");
            Field isCircle = state.getField("isCircle");
            Field radius = state.getField("shapeRadius");
            Field cache = providerBase.getField("mSystemState");
            Field values = persisted.getField("values");
            float normalized = CapsulePath.iconRadius(dp * 100f / 52f, 100, 100);
            Path path = new Path();
            CapsulePath.set(path, new RectF(0, 0, 100, 100), normalized, normalized, normalized, normalized);
            String data = pathData(path);
            Object nativeShape = shape.getConstructor(String.class).newInstance(data);
            // The delegate uses its polygon for morphs and the base path for icon masks.
            ((Path)shape.getField("basePath").get(nativeShape)).set(path);
            Path nativePath = new Path();
            append.invoke(nativeShape, 0f, 0f, 50f, nativePath);
            if (nativePath.isEmpty()) throw new IllegalStateException("Empty icon mask: " + data);
            Object info = dotInfo.newInstance(dot.invoke(null, nativePath, 100f, -1f),
                    dot.invoke(null, nativePath, 100f, 1f));
            XposedBridge.deoptimizeMethod(manager.getDeclaredMethod("verifyIconState"));
            XposedBridge.deoptimizeMethod(loader.loadClass(manager.getName() + "_Factory").getDeclaredMethod("get"));
            XC_MethodHook.Unhook cacheHook = XposedBridge.hookMethod(update, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                    if (p.hasThrowable()) return;
                    String[] key = (String[])values.get(cache.get(p.thisObject));
                    key[2] += ":pixelsuite-capsule-2-" + dp;
                }
            });
            try {
                XposedBridge.hookMethod(parse, new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                        Object icon = p.getResult();
                        if (p.hasThrowable() || icon == null) return;
                        iconMask.set(icon, data);
                        iconShape.set(icon, nativeShape);
                        iconShapeInfo.set(icon, info);
                        isCircle.setBoolean(icon, false);
                        radius.setFloat(icon, normalized * 0.52f);
                    }
                });
            } catch (RuntimeException | LinkageError error) {
                if (cacheHook != null) cacheHook.unhook();
                throw error;
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Launcher icon mask unavailable", error);
        }
        installDrawer(loader, dp);
    }

    private static void installDrawer(ClassLoader loader, int dp) {
        XC_MethodHook.Unhook binding = null;
        try {
            Class<?> bubble = loader.loadClass("com.android.launcher3.BubbleTextView");
            Class<?> item = loader.loadClass("com.android.launcher3.model.data.ItemInfoWithIcon");
            Class<?> bitmapInfo = loader.loadClass("com.android.launcher3.icons.BitmapInfo");
            Class<?> iconShape = loader.loadClass("com.android.launcher3.icons.IconShape");
            Method bind = bubble.getDeclaredMethod("setStandardIcon", item);
            Method apply = bubble.getDeclaredMethod("applyIconAndLabel", item);
            Method create = bitmapInfo.getDeclaredMethod("newIcon", Context.class, int.class, iconShape);
            Method generate = loader.loadClass("com.android.launcher3.icons.GraphicsUtils")
                    .getDeclaredMethod("generateIconShape", int.class, Path.class);
            Field display = bubble.getField("mDisplay");
            Field bitmap = item.getField("bitmap");
            Field pixels = bitmapInfo.getField("icon");
            Field flags = bitmapInfo.getField("flags");
            ThreadLocal<Object> activeBitmap = new ThreadLocal<>();
            Map<Integer, Object> shapes = new HashMap<>();
            String previous = "pixelsuite.drawer.previousBitmap";
            XposedBridge.deoptimizeMethod(apply);
            XposedBridge.deoptimizeMethod(bind);
            XposedBridge.deoptimizeMethod(item.getDeclaredMethod("newIcon", Context.class, int.class));
            binding = XposedBridge.hookMethod(bind, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws IllegalAccessException {
                    p.setObjectExtra(previous, activeBitmap.get());
                    int type = display.getInt(p.thisObject);
                    // App grid, all-apps predictions and app search use distinct display modes.
                    if (type == 1 || type == 8 || type == 9) activeBitmap.set(bitmap.get(p.args[0]));
                    else activeBitmap.remove();
                }

                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Object old = p.getObjectExtra(previous);
                    if (old == null) activeBitmap.remove();
                    else activeBitmap.set(old);
                }
            });
            XposedBridge.hookMethod(create, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                    // All Apps requests an unthemed icon, so ItemInfo omits the shape argument.
                    if (activeBitmap.get() != p.thisObject || p.args[2] != null
                            || (flags.getInt(p.thisObject) & 0x10) == 0) return;
                    int size = ((Bitmap)pixels.get(p.thisObject)).getWidth();
                    Object shape = shapes.get(size);
                    if (shape == null) {
                        float radius = CapsulePath.iconRadius(dp * size / 52f, size, size);
                        Path path = new Path();
                        CapsulePath.set(path, new RectF(0, 0, size, size), radius, radius, radius, radius);
                        shape = generate.invoke(null, size, path);
                        shapes.put(size, shape);
                    }
                    p.args[2] = shape;
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            if (binding != null) binding.unhook();
            Log.w("PixelSuite", "All Apps icon mask unavailable", error);
        }
    }

    static String pathData(Path path) {
        StringBuilder svg = new StringBuilder();
        PathIterator iterator = path.getPathIterator();
        float[] xy = new float[8];
        while (iterator.hasNext()) {
            switch (iterator.next(xy, 0)) {
                case PathIterator.VERB_MOVE:
                    svg.append('M');
                    point(svg, xy[0], xy[1]);
                    break;
                case PathIterator.VERB_LINE:
                    svg.append('L');
                    point(svg, xy[2], xy[3]);
                    break;
                case PathIterator.VERB_CONIC:
                    // Preserve the endpoint tangents of the short connecting arcs.
                    float factor = 2f / 3f * xy[6];
                    svg.append('C');
                    point(svg, xy[0] + factor * (xy[2] - xy[0]), xy[1] + factor * (xy[3] - xy[1]));
                    point(svg, xy[4] + factor * (xy[2] - xy[4]), xy[5] + factor * (xy[3] - xy[5]));
                    point(svg, xy[4], xy[5]);
                    break;
                case PathIterator.VERB_CUBIC:
                    svg.append('C');
                    point(svg, xy[2], xy[3]);
                    point(svg, xy[4], xy[5]);
                    point(svg, xy[6], xy[7]);
                    break;
                case PathIterator.VERB_CLOSE:
                    svg.append('Z');
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported Capsule path segment");
            }
        }
        return svg.toString();
    }

    private static void point(StringBuilder path, float x, float y) {
        decimal(path, x);
        path.append(',');
        decimal(path, y);
        path.append(' ');
    }

    private static void decimal(StringBuilder path, float value) {
        long coordinate = Math.round(value * 10000f);
        if (coordinate < 0) path.append('-');
        coordinate = Math.abs(coordinate);
        path.append(coordinate / 10000).append('.').append((coordinate % 10000 + 10000 + "").substring(1));
    }

    private LauncherIconCorners() {}
}
