package dev.pixelsuite.appearance;

import android.graphics.Path;
import android.graphics.RectF;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Replace the geometry at the native Compose slider drawing boundaries. */
public final class SliderCorners {
    private static final String COMPOSE = "androidx.compose.";
    private static final String MATERIAL = COMPOSE + "material3.";
    private static final String BRIGHTNESS = "com.android.systemui.brightness.ui.compose.BrightnessSliderKt";
    private static final String PREVIOUS = "pixelsuite.slider.previous";

    public static void install(ClassLoader loader, int dp) {
        ArrayList<XC_MethodHook.Unhook> hooks = new ArrayList<>();
        try {
            installTrack(loader, dp, hooks);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            for (XC_MethodHook.Unhook hook : hooks) if (hook != null) hook.unhook();
            Log.w("PixelSuite", "Slider track corners unavailable", error);
        }
        hooks.clear();
        try {
            installThumb(loader, dp, hooks);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            for (XC_MethodHook.Unhook hook : hooks) if (hook != null) hook.unhook();
            Log.w("PixelSuite", "Volume thumb corners unavailable", error);
        }
        try {
            installBrightnessFrame(loader, dp);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Brightness frame corners unavailable", error);
        }
    }

    private static void installTrack(ClassLoader loader, int dp, ArrayList<XC_MethodHook.Unhook> hooks)
            throws ReflectiveOperationException {
        Class<?> defaults = loader.loadClass(MATERIAL + "SliderDefaults");
        Class<?> drawing = loader.loadClass(defaults.getName() + "$$ExternalSyntheticLambda7");
        Class<?> shape = loader.loadClass(COMPOSE + "ui.geometry.RoundRect");
        Class<?> androidPath = loader.loadClass(COMPOSE + "ui.graphics.AndroidPath");
        Class<?> scope = loader.loadClass(COMPOSE + "ui.graphics.drawscope.DrawScope");
        Class<?> orientation = loader.loadClass(COMPOSE + "foundation.gestures.Orientation");
        Method density = loader.loadClass(COMPOSE + "ui.unit.Density").getMethod("getDensity");
        Method track = method(defaults, "Track-mnvyFg4");
        Method draw = method(drawing, "invoke");
        Method drawTrack = defaults.getDeclaredMethod("drawTrackPath-zXTsYAs",
                scope, orientation, long.class, long.class, long.class, float.class, float.class);
        Method round = androidPath.getDeclaredMethod("addRoundRect$default", androidPath, shape);
        Field state = drawing.getField("f$1");
        Field nativePath = androidPath.getField("internalPath");
        Field trackPath = defaults.getField("trackPath");
        Field left = shape.getField("left"), top = shape.getField("top");
        Field right = shape.getField("right"), bottom = shape.getField("bottom");
        Field tl = shape.getField("topLeftCornerRadius"), tr = shape.getField("topRightCornerRadius");
        Field br = shape.getField("bottomRightCornerRadius"), bl = shape.getField("bottomLeftCornerRadius");
        Set<Object> states = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));
        ThreadLocal<Object> drawScope = new ThreadLocal<>();
        ThreadLocal<RectF> bounds = ThreadLocal.withInitial(RectF::new);

        // The two native Track overload callers are QS brightness and the volume dialog.
        hooks.add(XposedBridge.hookMethod(track, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                states.add(p.args[0]);
            }
        }));
        hooks.add(XposedBridge.hookMethod(draw, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                p.setObjectExtra(PREVIOUS, drawScope.get());
                if (states.contains(state.get(p.thisObject))) drawScope.set(p.args[0]);
                else drawScope.remove();
            }

            @Override protected void afterHookedMethod(MethodHookParam p) {
                restore(drawScope, p.getObjectExtra(PREVIOUS));
            }
        }));
        hooks.add(XposedBridge.hookMethod(round, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                Object owner = drawScope.get();
                if (owner == null || p.args[0] != trackPath.get(null)) return;
                Object corners = p.args[1];
                RectF rect = bounds.get();
                rect.set(left.getFloat(corners), top.getFloat(corners),
                        right.getFloat(corners), bottom.getFloat(corners));
                float base = dp * (Float)density.invoke(owner);
                float a = unpackX(tl.getLong(corners)), b = unpackX(tr.getLong(corners));
                float c = unpackX(br.getLong(corners)), d = unpackX(bl.getLong(corners));
                float largest = Math.max(Math.max(a, b), Math.max(c, d));
                if (!(largest > 0)) return;
                float scale = base / largest;
                CapsulePath.set((Path)nativePath.get(p.args[0]), rect, a * scale, b * scale, c * scale, d * scale);
                p.setResult(null);
            }
        }));
        XposedBridge.deoptimizeMethod(draw);
        XposedBridge.deoptimizeMethod(drawTrack);
        XposedBridge.deoptimizeMethod(method(loader.loadClass(defaults.getName() + "$$ExternalSyntheticLambda5"), "invoke"));
        XposedBridge.deoptimizeMethod(method(loader.loadClass(BRIGHTNESS + "$$ExternalSyntheticLambda15"), "invoke"));
        XposedBridge.deoptimizeMethod(method(loader.loadClass(
                "com.android.systemui.volume.dialog.sliders.ui.compose.VolumeDialogSliderTrackKt"), "SliderTrack-q58E_xs"));
    }

    private static void installBrightnessFrame(ClassLoader loader, int dp) throws ReflectiveOperationException {
        Class<?> frame = loader.loadClass(BRIGHTNESS + "$$ExternalSyntheticLambda20");
        Class<?> scope = loader.loadClass(COMPOSE + "ui.graphics.drawscope.DrawScope");
        Class<?> androidPath = loader.loadClass(COMPOSE + "ui.graphics.AndroidPath");
        Class<?> style = loader.loadClass(COMPOSE + "ui.graphics.drawscope.DrawStyle");
        Method draw = scope.getMethod("drawPath-LG529CI$default", scope, androidPath, long.class, style, int.class);
        Method density = loader.loadClass(COMPOSE + "ui.unit.Density").getMethod("getDensity");
        Constructor<?> path = androidPath.getConstructor(Path.class);
        Field color = frame.getField("f$0"), offset = frame.getField("f$1"), size = frame.getField("f$2");
        Object unit = loader.loadClass("kotlin.Unit").getField("INSTANCE").get(null);
        Map<Object, Object> shapes = Collections.synchronizedMap(new WeakHashMap<>());
        XposedBridge.hookMethod(frame.getDeclaredMethod("invoke", Object.class), new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                Object outline = shapes.get(p.thisObject);
                if (outline == null) {
                    long start = offset.getLong(p.thisObject), dimensions = size.getLong(p.thisObject);
                    float left = unpackX(start), top = Float.intBitsToFloat((int)start);
                    RectF rect = new RectF(left, top, left + unpackX(dimensions),
                            top + Float.intBitsToFloat((int)dimensions));
                    Path geometry = new Path();
                    float radius = dp * (Float)density.invoke(p.args[0]);
                    CapsulePath.set(geometry, rect, radius, radius, radius, radius);
                    outline = path.newInstance(geometry);
                    shapes.put(p.thisObject, outline);
                }
                draw.invoke(null, p.args[0], outline, color.getLong(p.thisObject), null, 0x3c);
                p.setResult(unit);
            }
        });
    }

    private static void installThumb(ClassLoader loader, int dp, ArrayList<XC_MethodHook.Unhook> hooks)
            throws ReflectiveOperationException {
        Class<?> shape = loader.loadClass(COMPOSE + "ui.graphics.Shape");
        Class<?> densityClass = loader.loadClass(COMPOSE + "ui.unit.Density");
        Class<?> androidPath = loader.loadClass(COMPOSE + "ui.graphics.AndroidPath");
        Constructor<?> path = androidPath.getConstructor(Path.class);
        Constructor<?> generic = loader.loadClass(COMPOSE + "ui.graphics.Outline$Generic").getConstructor(androidPath);
        Method density = densityClass.getMethod("getDensity");
        Method background = method(loader.loadClass(COMPOSE + "foundation.BackgroundKt"), "background-bw27NRU");
        Method thumb = method(loader.loadClass(MATERIAL + "SliderKt"), "Thumb-9LiSoMs");
        ThreadLocal<Object> scope = new ThreadLocal<>();
        Object smooth = Proxy.newProxyInstance(loader, new Class<?>[]{shape}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "Pixel Suite slider thumb";
                default:
                    long size = (Long)args[0];
                    Path geometry = new Path();
                    RectF rect = new RectF(0, 0, unpackX(size), Float.intBitsToFloat((int)size));
                    float radius = dp * (Float)density.invoke(args[2]);
                    CapsulePath.set(geometry, rect, radius, radius, radius, radius);
                    return generic.newInstance(path.newInstance(geometry));
            }
        });
        hooks.add(XposedBridge.hookMethod(thumb, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                p.setObjectExtra(PREVIOUS, scope.get());
                scope.set(smooth);
            }

            @Override protected void afterHookedMethod(MethodHookParam p) {
                restore(scope, p.getObjectExtra(PREVIOUS));
            }
        }));
        hooks.add(XposedBridge.hookMethod(background, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                if (scope.get() != null) p.args[2] = smooth;
            }
        }));
        XposedBridge.deoptimizeMethod(thumb);
        Class<?> defaults = loader.loadClass(MATERIAL + "SliderDefaults");
        XposedBridge.deoptimizeMethod(method(defaults, "Thumb-HwbPF3A"));
        XposedBridge.deoptimizeMethod(method(defaults, "Thumb-9LiSoMs"));
    }

    private static Method method(Class<?> type, String name) throws NoSuchMethodException {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)) return method;
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static float unpackX(long packed) {
        return Float.intBitsToFloat((int)(packed >>> 32));
    }

    private static void restore(ThreadLocal<Object> scope, Object previous) {
        if (previous == null) scope.remove();
        else scope.set(previous);
    }

    private SliderCorners() {}
}
