package dev.pixelsuite.appearance;

import android.graphics.Path;
import android.graphics.RectF;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.function.Predicate;

/** Produces an outline at the existing Compose shape boundary for QS tile surfaces. */
public final class TileCorners {
    private static final String TILES = "com.android.systemui.qs.panels.ui.compose.infinitegrid.";
    private static final String FOOTER = "com.android.systemui.qs.footer.ui.";
    private static final String COMPOSE = "androidx.compose.";
    private static final String TRANSITION_SCOPE = "pixelsuite.tile.previousTransition";
    private static final String FOOTER_SCOPE = "pixelsuite.footer.previousScope";
    private static final ThreadLocal<Boolean> READING_TRANSITION_OUTLINE = new ThreadLocal<>();

    public static void install(ClassLoader loader, int dp) {
        ArrayList<XC_MethodHook.Unhook> hooks = new ArrayList<>();
        try {
            Class<?> roundedShape = loader.loadClass(COMPOSE + "foundation.shape.RoundedCornerShape");
            Class<?> corner = loader.loadClass(COMPOSE + "foundation.shape.CornerSize");
            Class<?> density = loader.loadClass(COMPOSE + "ui.unit.Density");
            Class<?> direction = loader.loadClass(COMPOSE + "ui.unit.LayoutDirection");
            Class<?> composer = loader.loadClass(COMPOSE + "runtime.Composer");
            Class<?> animatedCorner = loader.loadClass(TILES + "TileDefaults$animateShapeAsState$1$corner$1");
            Class<?> defaults = loader.loadClass(TILES + "TileDefaults");
            Class<?> common = loader.loadClass(TILES + "CommonTileKt");
            Class<?> path = loader.loadClass(COMPOSE + "ui.graphics.AndroidPath");
            Class<?> generic = loader.loadClass(COMPOSE + "ui.graphics.Outline$Generic");
            Constructor<?> pathCtor = path.getConstructor(Path.class);
            Constructor<?> outlineCtor = generic.getConstructor(path);
            Method outline = roundedShape.getDeclaredMethod("createOutline-Pq9zytI", long.class, direction, density);
            Field topStart = roundedShape.getField("topStart");
            Field topEnd = roundedShape.getField("topEnd");
            Field bottomStart = roundedShape.getField("bottomStart");
            Field bottomEnd = roundedShape.getField("bottomEnd");
            Method makeShape = loader.loadClass(roundedShape.getName() + "Kt")
                    .getDeclaredMethod("RoundedCornerShape-0680j_4", float.class);
            Object iconShape = makeShape.invoke(null, (float)dp);
            Object footerShape = makeShape.invoke(null, (float)dp);
            Object fixed = topStart.get(iconShape);
            Method transition = loader.loadClass("com.android.compose.animation.TransitionDelegate$transitionController$1")
                    .getDeclaredMethod("createAnimatorState");
            hooks.add(XposedBridge.hookMethod(transition, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    p.setObjectExtra(TRANSITION_SCOPE, READING_TRANSITION_OUTLINE.get());
                    READING_TRANSITION_OUTLINE.set(Boolean.TRUE);
                }

                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.getObjectExtra(TRANSITION_SCOPE) == null) READING_TRANSITION_OUTLINE.remove();
                }
            }));
            Method large = null;
            for (Method method : common.getDeclaredMethods()) {
                if (method.getName().equals("LargeTileContent")) large = method;
            }
            if (large == null || large.getParameterTypes()[9] != roundedShape) {
                throw new NoSuchMethodException("LargeTileContent icon shape");
            }
            hooks.add(XposedBridge.hookMethod(large, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    // Live dual-target tiles pass an explicit shape. Static tiles use the default.
                    p.args[9] = iconShape;
                    p.args[15] = (Integer)p.args[15] & ~0x200;
                }
            }));
            Method target = defaults.getDeclaredMethod("animateShapeAsState-kHDZbjc",
                    float.class, String.class, composer, int.class);
            hooks.add(XposedBridge.hookMethod(target, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    p.args[0] = (float)dp;
                }
            }));
            Method cornerPx = corner.getMethod("toPx-TmRCtEA", long.class, density);
            hooks.add(XposedBridge.hookMethod(outline, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                    // The transition controller reads radii from native Rectangle/Rounded outlines.
                    if (p.hasThrowable() || dp == 0 || READING_TRANSITION_OUTLINE.get() != null) return;
                    Object shape = p.thisObject;
                    boolean footer = shape == footerShape;
                    Object start = topStart.get(shape);
                    if (!footer && start != fixed && !animatedCorner.isInstance(start)
                            && !animatedCorner.isInstance(topEnd.get(shape))
                            && !animatedCorner.isInstance(bottomStart.get(shape))
                            && !animatedCorner.isInstance(bottomEnd.get(shape))) return;
                    long size = (Long)p.args[0];
                    float width = Float.intBitsToFloat((int)(size >>> 32));
                    float height = Float.intBitsToFloat((int)size);
                    if (!(width > 0 && height > 0 && Float.isFinite(width) && Float.isFinite(height))) return;
                    RectF bounds = new RectF(0, 0, width, height);
                    Path geometry = new Path();
                    float ts = (Float)cornerPx.invoke(start, size, p.args[2]);
                    if (footer || start == fixed) {
                        float radius = footer ? ts : CapsulePath.iconRadius(ts, width, height);
                        CapsulePath.set(geometry, bounds, radius, radius, radius, radius);
                    } else {
                        boolean rtl = "Rtl".equals(((Enum<?>)p.args[1]).name());
                        float te = (Float)cornerPx.invoke(topEnd.get(shape), size, p.args[2]);
                        float bs = (Float)cornerPx.invoke(bottomStart.get(shape), size, p.args[2]);
                        float be = (Float)cornerPx.invoke(bottomEnd.get(shape), size, p.args[2]);
                        CapsulePath.set(geometry, bounds, rtl ? te : ts, rtl ? ts : te,
                                rtl ? bs : be, rtl ? be : bs);
                    }
                    p.setResult(outlineCtor.newInstance(pathCtor.newInstance(geometry)));
                }
            }));
            XposedBridge.deoptimizeMethod(large);
            XposedBridge.deoptimizeMethod(target);
            XposedBridge.deoptimizeMethod(transition);
            for (String caller : new String[]{"TileKt$$ExternalSyntheticLambda7",
                    "CommonTileKt$$ExternalSyntheticLambda10"}) {
                for (Method method : loader.loadClass(TILES + caller).getDeclaredMethods()) {
                    if (method.getName().equals("invoke")) XposedBridge.deoptimizeMethod(method);
                }
            }
            XposedBridge.deoptimizeMethod(defaults.getDeclaredMethod("animateTileShapeAsState",
                    loader.loadClass("com.android.systemui.qs.panels.ui.viewmodel.TileUiState"), composer, int.class));
            installForegroundServicesButton(loader, footerShape);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            for (XC_MethodHook.Unhook hook : hooks) if (hook != null) hook.unhook();
            Log.w("PixelSuite", "QS tile corners unavailable", error);
        }
    }

    private static void installForegroundServicesButton(ClassLoader loader, Object shape) {
        ArrayList<XC_MethodHook.Unhook> hooks = new ArrayList<>();
        try {
            Class<?> footer = loader.loadClass(FOOTER + "compose.FooterActionsKt");
            Class<?> services = loader.loadClass(FOOTER + "viewmodel.FooterActionsForegroundServicesButtonViewModel");
            Class<?> textModel = loader.loadClass(FOOTER + "viewmodel.FooterTextButtonViewModel");
            Class<?> modifier = loader.loadClass(COMPOSE + "ui.Modifier");
            Class<?> composer = loader.loadClass(COMPOSE + "runtime.Composer");
            Class<?> callback = loader.loadClass("kotlin.jvm.functions.Function1");
            Class<?> expandable = loader.loadClass("com.android.compose.animation.ExpandableKt");
            Method text = footer.getDeclaredMethod("AnimatedFooterTextButton", textModel, modifier, composer, int.class);
            // Only ForegroundServicesNumberButton and its recomposition lambda call NumberButton.
            Method number = footer.getDeclaredMethod("NumberButton", int.class, String.class, boolean.class,
                    callback, modifier, composer, int.class);
            Method expanding = null;
            for (Method method : expandable.getDeclaredMethods()) {
                if (method.getName().equals("Expandable-d-u11N4")) expanding = method;
            }
            Class<?> nativeShape = loader.loadClass(COMPOSE + "ui.graphics.Shape");
            if (expanding == null || expanding.getParameterTypes()[1] != nativeShape) {
                throw new NoSuchMethodException("QS footer expandable shape");
            }
            ThreadLocal<Boolean> active = new ThreadLocal<>();
            hooks.add(XposedBridge.hookMethod(text, footerScope(active, p -> services.isInstance(p.args[0]))));
            hooks.add(XposedBridge.hookMethod(number, footerScope(active, p -> true)));
            hooks.add(XposedBridge.hookMethod(expanding, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    if (Boolean.TRUE.equals(active.get())) p.args[1] = shape;
                }
            }));
            for (Method method : footer.getDeclaredMethods()) {
                if (method.getName().equals("CircleExpandable-vMW4a_I")) XposedBridge.deoptimizeMethod(method);
            }
            XposedBridge.deoptimizeMethod(text);
            XposedBridge.deoptimizeMethod(number);
            XposedBridge.deoptimizeMethod(footer.getDeclaredMethod("ForegroundServicesNumberButton",
                    loader.loadClass("kotlin.jvm.functions.Function0"), composer, int.class));
            for (String suffix : new String[]{"2", "3", "27"}) {
                for (Method method : loader.loadClass(footer.getName() + "$$ExternalSyntheticLambda" + suffix).getDeclaredMethods()) {
                    if (method.getName().equals("invoke")) XposedBridge.deoptimizeMethod(method);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            for (XC_MethodHook.Unhook hook : hooks) if (hook != null) hook.unhook();
            Log.w("PixelSuite", "QS foreground-service button corners unavailable", error);
        }
    }

    private static XC_MethodHook footerScope(ThreadLocal<Boolean> active,
            Predicate<XC_MethodHook.MethodHookParam> matches) {
        return new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                p.setObjectExtra(FOOTER_SCOPE, active.get());
                active.set(matches.test(p));
            }

            @Override protected void afterHookedMethod(MethodHookParam p) {
                Boolean previous = (Boolean)p.getObjectExtra(FOOTER_SCOPE);
                if (previous == null) active.remove();
                else active.set(previous);
            }
        };
    }

    private TileCorners() {}
}
