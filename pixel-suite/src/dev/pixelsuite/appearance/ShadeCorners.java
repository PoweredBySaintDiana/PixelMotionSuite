package dev.pixelsuite.appearance;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Gives the notification panel's outer scrim and matching clip the same contour. */
public final class ShadeCorners {
    private static final String ROOT = "com.android.systemui.";
    private final WeakHashMap<Drawable, ScrimPath> paths = new WeakHashMap<>();

    public static void install(ClassLoader loader) {
        ShadeCorners corners = new ShadeCorners();
        try {
            corners.installScrim(loader);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Notification panel scrim corners unavailable", error);
        }
        try {
            corners.installClip(loader);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Notification panel clipping corners unavailable", error);
        }
    }

    private void installScrim(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> type = loader.loadClass(ROOT + "scrim.ScrimDrawable");
        Class<?> view = loader.loadClass(ROOT + "scrim.ScrimView");
        Field enabled = type.getField("mCornerRadiusEnabled");
        Field topRadius = type.getField("mCornerRadius");
        Field bottomRadius = type.getField("mBottomEdgeRadius");
        Field largeScreen = type.getField("mShouldUseLargeScreenSize");
        Field color = type.getField("mMainColor");
        Field alpha = type.getField("mAlpha");
        Field paint = type.getField("mPaint");
        Method draw = type.getDeclaredMethod("draw", Canvas.class);
        XposedBridge.hookMethod(draw, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) throws IllegalAccessException {
                Drawable drawable = (Drawable)p.thisObject;
                Drawable.Callback callback = drawable.getCallback();
                if (!enabled.getBoolean(drawable) || !view.isInstance(callback)) return;
                View host = (View)callback;
                ScrimPath geometry = paths.computeIfAbsent(drawable, ignored -> {
                    int id = host.getResources().getIdentifier("scrim_notifications", "id", "com.android.systemui");
                    return new ScrimPath(id != 0 && host.getId() == id);
                });
                if (!geometry.notifications) return;
                float top = topRadius.getFloat(drawable);
                float bottom = bottomRadius.getFloat(drawable);
                // Preserve the native inset below the scrim on compact screens.
                float inset = bottom != -1f && !largeScreen.getBoolean(drawable) ? bottom : 0f;
                if (bottom == -1f) bottom = top;
                if (!(top > 0) || drawable.getBounds().height() - inset <= bottom) return;
                geometry.update(drawable.getBounds(), inset, top, bottom);
                Paint nativePaint = (Paint)paint.get(drawable);
                nativePaint.setColor(color.getInt(drawable));
                nativePaint.setAlpha(alpha.getInt(drawable));
                ((Canvas)p.args[0]).drawPath(geometry.path, nativePaint);
                p.setResult(null);
            }
        });
        XposedBridge.deoptimizeMethod(view.getDeclaredMethod("onDraw", Canvas.class));
    }

    private void installClip(ClassLoader loader) throws ReflectiveOperationException {
        String root = ROOT + "statusbar.notification.stack.";
        Class<?> stack = loader.loadClass(root + "NotificationStackScrollLayout");
        Method update = stack.getDeclaredMethod("updateRoundedClipPath");
        Field path = stack.getField("mRoundedClipPath");
        Field radii = stack.getField("mRoundedClipCornerRadii");
        Field left = stack.getField("mRoundedRectClippingLeft");
        Field top = stack.getField("mRoundedRectClippingTop");
        Field right = stack.getField("mRoundedRectClippingRight");
        Field bottom = stack.getField("mRoundedRectClippingBottom");
        Field translation = stack.getField("mRoundedRectClippingYTranslation");
        Field enabled = stack.getField("mShouldUseRoundedRectClipping");
        RectF bounds = new RectF();
        XposedBridge.hookMethod(update, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) throws IllegalAccessException {
                if (p.hasThrowable() || !enabled.getBoolean(p.thisObject)) return;
                Object view = p.thisObject;
                int y = translation.getInt(view);
                bounds.set(left.getInt(view), top.getInt(view) + y, right.getInt(view), bottom.getInt(view) + y);
                float[] corners = (float[])radii.get(view);
                CapsulePath.set((Path)path.get(view), bounds, corners[0], corners[2], corners[4], corners[6]);
            }
        });
        XposedBridge.deoptimizeMethod(loader.loadClass(ROOT + "shade.QuickSettingsControllerImpl")
                .getDeclaredMethod("applyClippingImmediately", int.class, int.class, int.class, int.class, boolean.class));
    }

    private static final class ScrimPath {
        final boolean notifications;
        final Path path = new Path();
        final RectF bounds = new RectF();
        float topRadius, bottomRadius;

        ScrimPath(boolean notifications) {
            this.notifications = notifications;
        }

        void update(Rect source, float inset, float top, float bottom) {
            if (bounds.left == source.left && bounds.top == source.top && bounds.right == source.right
                    && bounds.bottom == source.bottom - inset && top == topRadius && bottom == bottomRadius) return;
            bounds.set(source.left, source.top, source.right, source.bottom - inset);
            CapsulePath.set(path, bounds, top, top, bottom, bottom);
            topRadius = top;
            bottomRadius = bottom;
        }
    }
}
