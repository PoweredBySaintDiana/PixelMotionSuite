package dev.pixelsuite.back;

import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import java.lang.reflect.*;
import java.util.concurrent.Executor;

/** Connects Q's existing color API to the host's compositor sampling service. */
final class BackContrast {
    private final Object helper;
    private final Method start, stop, update, arrowBounds;
    private final Rect requestedBounds;
    private final Rect bounds = new Rect();
    private boolean active;
    private Boolean lastDark;

    private BackContrast(ClassLoader loader, View panel) throws ReflectiveOperationException {
        Class<?> type = Class.forName("com.android.wm.shell.shared.handles.RegionSamplingHelper", false, loader);
        Class<?> callback = Class.forName(type.getName() + "$SamplingCallback", false, loader);
        Method color = panel.getClass().getMethod("setIsDark", boolean.class, boolean.class);
        arrowBounds = panel.getClass().getMethod("adjustRectToBoundingBox", Rect.class);
        Object listener = Proxy.newProxyInstance(loader, new Class<?>[]{callback}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getSampledRegion": return bounds;
                case "isSamplingEnabled": return active;
                case "onRegionDarknessChanged":
                    if (active && panel.isAttachedToWindow()) {
                        boolean dark = !(Boolean)args[0];
                        if (lastDark == null || lastDark != dark) {
                            color.invoke(panel, dark, lastDark != null);
                            lastDark = dark;
                        }
                    }
                    return null;
                case "toString": return "PixelClassicBackContrast";
                case "hashCode": return System.identityHashCode(proxy);
                case "equals": return proxy == args[0];
                default: throw new UnsupportedOperationException(method.getName());
            }
        });
        start = type.getMethod("start", Rect.class);
        stop = type.getMethod("stop");
        update = type.getMethod("updateSamplingListener");
        Executor main = panel.getContext().getMainExecutor();
        helper = type.getConstructor(View.class, callback, Executor.class, Executor.class)
                .newInstance(panel, listener, main, main);
        Field request = type.getDeclaredField("mSamplingRequestBounds");
        request.setAccessible(true);
        requestedBounds = (Rect)request.get(helper);
        Field visible = type.getDeclaredField("mWindowVisible");
        visible.setAccessible(true);
        visible.setBoolean(helper, true);
    }

    static BackContrast create(ClassLoader loader, View panel) {
        try { return new BackContrast(loader, panel); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            android.util.Log.w("PixelClassicBack", "Background contrast sampling unavailable; using theme color", error);
            return null;
        }
    }

    void start(View panel, WindowManager.LayoutParams params, int displayWidth) {
        lastDark = null;
        if (!bounds(panel, params, displayWidth)) return;
        try {
            active = true;
            start.invoke(helper, bounds);
        } catch (ReflectiveOperationException | RuntimeException error) { stop(); }
    }

    void update(View panel, WindowManager.LayoutParams params, int displayWidth) {
        if (!active || !bounds(panel, params, displayWidth) || requestedBounds.equals(bounds)) return;
        requestedBounds.set(bounds);
        try { update.invoke(helper); }
        catch (ReflectiveOperationException | RuntimeException error) { stop(); }
    }

    private boolean bounds(View panel, WindowManager.LayoutParams params, int displayWidth) {
        int x = (params.gravity & Gravity.HORIZONTAL_GRAVITY_MASK) == Gravity.LEFT ? 0 : displayWidth - params.width;
        bounds.set(x, params.y, x + params.width, params.y + params.height);
        try {
            // Use the original APK's arrow bounds, including its left/right asymmetry.
            arrowBounds.invoke(panel, bounds);
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            stop();
            return false;
        }
    }

    void stop() {
        active = false;
        try { stop.invoke(helper); } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

}
