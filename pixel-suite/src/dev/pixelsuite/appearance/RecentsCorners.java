package dev.pixelsuite.appearance;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.Log;
import android.view.View;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.WeakHashMap;

/** Uses the existing thumbnail and app-menu outline lifecycle. */
public final class RecentsCorners {
    private static final String QUICKSTEP = "com.android.quickstep.";
    private static final String MENU = QUICKSTEP + "views.TaskMenuView";
    private final WeakHashMap<View, Geometry> outlines = new WeakHashMap<>();
    private final int dp;

    private RecentsCorners(int dp) {
        this.dp = dp;
    }

    public static void install(ClassLoader loader, int dp) {
        RecentsCorners corners = new RecentsCorners(dp);
        corners.installThumbnail(loader);
        if (dp > 0) installLiveThumbnail(loader);
        corners.installMenu(loader);
    }

    private void installThumbnail(ClassLoader loader) {
        try {
            Class<?> type = loader.loadClass(QUICKSTEP + "task.thumbnail.TaskThumbnailView");
            Method outline = loader.loadClass(type.getName() + "$onAttachedToWindow$1")
                    .getDeclaredMethod("getOutline", View.class, Outline.class);
            Method radius = type.getDeclaredMethod("getCornerRadius");
            Method scaleX = type.getDeclaredMethod("getParentScaleX");
            Method scaleY = type.getDeclaredMethod("getParentScaleY");
            Field nativePath = field(type, "outlinePath");
            Class<?> radiusSource = loader.loadClass(QUICKSTEP + "util.TaskCornerRadius");
            XposedBridge.hookMethod(radiusSource.getDeclaredMethod("get", Context.class), new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    p.setResult(dp * ((Context)p.args[0]).getResources().getDisplayMetrics().density);
                }
            });
            XposedBridge.hookMethod(outline, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                    if (p.hasThrowable()) return;
                    View view = (View)p.args[0];
                    Geometry geometry = geometry(view);
                    ((Path)nativePath.get(view)).computeBounds(geometry.bounds, true);
                    float rx = view.getScaleX() * (Float)scaleX.invoke(view);
                    float ry = view.getScaleY() * (Float)scaleY.invoke(view);
                    geometry.apply((Outline)p.args[1], (Float)radius.invoke(view), rx, ry);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Recents thumbnail corners unavailable", error);
        }
    }

    private static void installLiveThumbnail(ClassLoader loader) {
        try {
            Class<?> handler = loader.loadClass(QUICKSTEP + "AbsSwipeUpHandler");
            Class<?> recents = loader.loadClass(QUICKSTEP + "views.RecentsView");
            Class<?> task = loader.loadClass(QUICKSTEP + "views.TaskView");
            Class<?> controller = loader.loadClass(QUICKSTEP + "RecentsAnimationController");
            Class<?> manager = loader.loadClass(QUICKSTEP + "TaskAnimationManager");
            Field overview = field(handler, "mRecentsView");
            Field cache = field(handler, "mTaskSnapshotCache");
            Field cancelled = field(handler, "mAnimationCanceled");
            Field animationManager = field(handler, "mTaskAnimationManager");
            Field lastGesture = field(manager, "mLastGestureState");
            Field overviewEnabled = field(recents, "mOverviewStateEnabled");
            Field liveEnabled = field(recents, "mEnableDrawingLiveTile");
            Field finishRequested = field(controller, "mFinishRequested");
            Field liveClickable = field(task, "isClickableAsLiveTile");
            Method runningTask = recents.getMethod("getRunningTaskView");
            Method getController = recents.getMethod("getRecentsAnimationController");
            Method gestureActive = recents.getMethod("isGestureActive");
            Method taskIds = task.getMethod("getTaskIds");
            Method getThumbnail = loader.loadClass("com.android.systemui.shared.recents.model.ThumbnailData")
                    .getMethod("getThumbnail");
            Method showSnapshot = recents.getMethod("switchToScreenshot", HashMap.class, Runnable.class);
            Method finish = recents.getMethod("finishRecentsAnimation", boolean.class, boolean.class, Runnable.class);

            XposedBridge.hookMethod(handler.getDeclaredMethod("setupLauncherUiAfterSwipeUpToRecentsAnimation"),
                    new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                    // The native reset clears this cache, which was populated on the UI helper thread.
                    Object swipe = p.thisObject;
                    if (cancelled.getBoolean(swipe) || !(overview.get(swipe) instanceof View)) return;
                    HashMap<?, ?> snapshots = (HashMap<?, ?>)cache.get(swipe);
                    if (!snapshots.isEmpty()) p.setObjectExtra("snapshots", new HashMap<>(snapshots));
                }

                @Override protected void afterHookedMethod(MethodHookParam p) throws ReflectiveOperationException {
                    HashMap<?, ?> snapshots = (HashMap<?, ?>)p.getObjectExtra("snapshots");
                    if (p.hasThrowable() || snapshots == null) return;
                    View view = (View)overview.get(p.thisObject);
                    if (view == null) return;
                    Object animation = getController.invoke(view);
                    Object tile = runningTask.invoke(view);
                    if (!canHandoff(view, animation, tile)) return;
                    Object gestures = animationManager.get(p.thisObject);
                    Object gesture = lastGesture.get(gestures);
                    if (gesture == null) return;
                    int[] ids = (int[])taskIds.invoke(tile);
                    HashMap<Integer, Object> thumbnails = new HashMap<>();
                    for (int id : ids) {
                        Object thumbnail = snapshots.get(id);
                        if (thumbnail == null || getThumbnail.invoke(thumbnail) == null) return;
                        thumbnails.put(id, thumbnail);
                    }
                    if (thumbnails.isEmpty()) return;

                    // Keep the live surface until Quickstep has drawn the replacement thumbnail.
                    showSnapshot.invoke(view, thumbnails, (Runnable)() -> {
                        try {
                            if (lastGesture.get(gestures) == gesture && canHandoff(view, animation, tile)
                                    && getController.invoke(view) == animation && runningTask.invoke(view) == tile) {
                                finish.invoke(view, true, false, null);
                            }
                        } catch (ReflectiveOperationException | RuntimeException error) {
                            Log.w("PixelSuite", "Recents snapshot finish unavailable", error);
                        }
                    });
                }

                private boolean canHandoff(View view, Object animation, Object tile)
                        throws ReflectiveOperationException {
                    return animation != null && tile != null && view.isAttachedToWindow()
                            && overviewEnabled.getBoolean(view) && liveEnabled.getBoolean(view)
                            && !(Boolean)gestureActive.invoke(view) && !finishRequested.getBoolean(animation)
                            && liveClickable.getBoolean(tile);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Recents live thumbnail handoff unavailable", error);
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private void installMenu(ClassLoader loader) {
        try {
            Class<?> menu = loader.loadClass(MENU);
            Class<?> chip = loader.loadClass(QUICKSTEP + "views.IconAppChipView");
            for (Class<?> provider : new Class<?>[]{
                    loader.loadClass(chip.getName() + "$setIconOrientation$1"),
                    loader.loadClass(MENU + "$getOutlineProvider$1"),
                    loader.loadClass("com.android.launcher3.anim.RoundedRectRevealOutlineProvider")}) {
                XposedBridge.hookMethod(provider.getDeclaredMethod("getOutline", View.class, Outline.class),
                        new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        if (p.hasThrowable()) return;
                        View view = (View)p.args[0];
                        if (!menu.isInstance(view) && !chip.isInstance(view)) return;
                        Outline outline = (Outline)p.args[1];
                        Geometry geometry = geometry(view);
                        if (!outline.getRect(geometry.rect)) return;
                        geometry.bounds.set(geometry.rect);
                        geometry.apply(outline, dp * view.getResources().getDisplayMetrics().density, 1f, 1f);
                    }
                });
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w("PixelSuite", "Recents app menu corners unavailable", error);
        }
    }

    private Geometry geometry(View view) {
        return outlines.computeIfAbsent(view, ignored -> new Geometry());
    }

    private static final class Geometry {
        final Rect rect = new Rect();
        final RectF bounds = new RectF();
        final RectF previous = new RectF();
        final RectF scaled = new RectF();
        final Path path = new Path();
        final Matrix matrix = new Matrix();
        float radius, scaleX, scaleY;

        void apply(Outline outline, float r, float sx, float sy) {
            if (bounds.isEmpty() || !(sx > 0 && sy > 0) || !Float.isFinite(r)) return;
            if (r == 0) {
                outline.setRect(Math.round(bounds.left), Math.round(bounds.top),
                        Math.round(bounds.right), Math.round(bounds.bottom));
                return;
            }
            if (!bounds.equals(previous) || r != radius || sx != scaleX || sy != scaleY) {
                scaled.set(0f, 0f, bounds.width() * sx, bounds.height() * sy);
                CapsulePath.set(path, scaled, r, r, r, r);
                matrix.setScale(1f / sx, 1f / sy);
                matrix.postTranslate(bounds.left, bounds.top);
                path.transform(matrix);
                previous.set(bounds);
                radius = r;
                scaleX = sx;
                scaleY = sy;
            }
            outline.setPath(path);
        }
    }
}
