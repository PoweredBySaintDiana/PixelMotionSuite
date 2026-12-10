package dev.pixelsuite.volume;

import android.app.Dialog;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Shift the vertical slider's constraint anchors as a pair before measurement. */
public final class PortraitVolumePosition {
    private PortraitVolumePosition() {}

    public static void install(ClassLoader loader, int offsetDp, int lengthDp) {
        XC_MethodHook.Unhook marginsHook = null;
        try {
            Class<?> dialog = Class.forName("com.android.systemui.volume.dialog.VolumeDialog", false, loader);
            Method create = dialog.getDeclaredMethod("onCreate", Bundle.class);
            Class<?> viewExt = Class.forName("com.android.systemui.common.ui.view.ViewExtKt", false, loader);
            Method margins = viewExt.getDeclaredMethod("updateMargin$default", View.class,
                    int.class, int.class, int.class, int.class, int.class);
            Set<View> sliders = Collections.newSetFromMap(new WeakHashMap<>());
            marginsHook = XposedBridge.hookMethod(margins, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    View slider = (View) p.args[0];
                    if ((Integer) p.args[5] != 5 || !sliders.contains(slider) || !portrait(slider)) return;
                    int top = (Integer) p.args[2];
                    int bottom = (Integer) p.args[4];
                    int offset = dpToPx(slider, offsetDp);
                    p.args[2] = safeAdd(top, offset);
                    p.args[4] = safeAdd(bottom, -offset);
                }
            });
            XposedBridge.deoptimizeMethod(margins);
            Class<?> binder = Class.forName("com.android.systemui.volume.dialog.ui.binder.VolumeDialogViewBinder$bind$6$1", false, loader);
            XposedBridge.deoptimizeMethod(binder.getDeclaredMethod("onApplyWindowInsets", View.class, android.view.WindowInsets.class));
            XposedBridge.hookMethod(create, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if (p.hasThrowable()) return;
                    Dialog volume = (Dialog) p.thisObject;
                    int id = volume.getContext().getResources().getIdentifier(
                            "volume_dialog_main_slider_container", "id", "com.android.systemui");
                    View slider = id==0 ? null : volume.findViewById(id);
                    if (slider==null || !portrait(slider)) return;
                    sliders.add(slider);
                    setLength(slider, lengthDp);
                }
            });
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            if (marginsHook!=null) marginsHook.unhook();
            Log.w("PixelSuite", "Portrait volume positioning unavailable", error);
        }
    }

    private static boolean portrait(View slider) {
        return slider.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
    }

    private static int dpToPx(View view, int dp) {
        long pixels = Math.round((double) dp * view.getResources().getDisplayMetrics().density);
        return pixels > Integer.MAX_VALUE ? Integer.MAX_VALUE
                : pixels < Integer.MIN_VALUE ? Integer.MIN_VALUE : (int) pixels;
    }

    private static int safeAdd(int first, int second) {
        long sum = (long) first + second;
        return sum > Integer.MAX_VALUE ? Integer.MAX_VALUE
                : sum < Integer.MIN_VALUE ? Integer.MIN_VALUE : (int) sum;
    }

    private static void setLength(View slider, int lengthDp) {
        try {
            int pixels = dpToPx(slider, lengthDp);
            ViewGroup.LayoutParams params = slider.getLayoutParams();
            Field maxHeight = params.getClass().getDeclaredField("matchConstraintMaxHeight");
            maxHeight.setAccessible(true);
            maxHeight.setInt(params, pixels);
            slider.setLayoutParams(params);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("PixelSuite", "Portrait volume length unavailable", error);
        }
    }
}
