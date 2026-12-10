package dev.pixelsuite.network;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.view.Window;
import android.view.WindowManager;
import android.util.DisplayMetrics;

import java.lang.ref.WeakReference;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Hooks only our standard Android CustomTile; every other tile runs untouched. */
public final class SystemUiHook implements IXposedHookLoadPackage {
    static final String PACKAGE = "dev.pixelmotion.a10.recents";
    private static final String TAG = PACKAGE + ".controller.v1";
    private static final String CUSTOM = "com.android.systemui.qs.external.CustomTile";
    private static final String TILE = "com.android.systemui.qs.tileimpl.QSTileImpl";
    private static volatile ClassLoader loader;
    private static volatile WeakReference<Object> dialogFactory = new WeakReference<>(null);

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam param) {
        if (!"com.android.systemui".equals(param.packageName)
                || !"com.android.systemui".equals(param.processName)) return;
        loader = param.classLoader;
        try {
            Class<?> custom = XposedHelpers.findClass(CUSTOM, loader);
            Class<?> tile = XposedHelpers.findClass(TILE, loader);
            // Check the essential entry points before installing the interception.
            if (!hasMethod(custom, "handleClick") || !hasMethod(custom, "handleUpdateState")
                    || !hasMethod(tile, "handleLongClick")) {
                log("Unsupported CustomTile interface; using the module's fallback tile.");
                return;
            }
            captureDialogFactory();
            hook(custom, "handleClick", Action.OPEN);
            hook(tile, "handleLongClick", Action.OPEN);
            hook(custom, "handleLongClick", Action.OPEN); // For ROMs that override it.
            hook(custom, "handleUpdateState", Action.STATE);
            hook(custom, "getTileLabel", Action.LABEL);
            hook(custom, "getLongClickIntent", Action.INTENT);
            hook(custom, "isAvailable", Action.AVAILABLE);
            XposedBridge.hookAllMethods(custom, "handleSetListening", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    TileController controller = controller(p.thisObject);
                    if (controller != null && p.args.length > 0) {
                        controller.setListening(Boolean.TRUE.equals(p.args[0]));
                    }
                }
            });
            XposedBridge.hookAllMethods(custom, "handleDestroy", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    Object current = XposedHelpers.getAdditionalInstanceField(p.thisObject, TAG);
                    if (current instanceof TileController) ((TileController) current).destroy();
                }
            });
            Class<?> factory = XposedHelpers.findClassIfExists(
                    "com.android.systemui.qs.tileimpl.QSFactoryImpl", loader);
            if (factory != null) {
                XposedBridge.hookAllMethods(factory, "createTile", new XC_MethodHook() {
                    @Override protected void afterHookedMethod(MethodHookParam p) {
                        if (!p.hasThrowable() && p.getResult() != null) controller(p.getResult());
                    }
                });
            }
            log("Hooks installed for the network mode CustomTile.");
        } catch (Throwable error) {
            log(error);
        }
    }

    private enum Action { OPEN, STATE, LABEL, INTENT, AVAILABLE }

    private static void hook(Class<?> type, String name, Action action) {
        XposedBridge.hookAllMethods(type, name, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                TileController controller = controller(p.thisObject);
                if (controller == null) return;
                // Once recognized, never fall through to CustomTile's service-launch path.
                try {
                    switch (action) {
                        case OPEN:
                            controller.openMenu(p.args.length == 0 ? null : p.args[0]);
                            p.setResult(null);
                            break;
                        case STATE: controller.renderState(p.args[0]); p.setResult(null); break;
                        case LABEL: p.setResult(controller.tileLabel()); break;
                        case INTENT: p.setResult(null); break;
                        case AVAILABLE: p.setResult(true); break;
                    }
                } catch (Throwable error) {
                    log(error);
                    if (action == Action.OPEN) p.setResult(null);
                }
            }
        });
    }

    private static synchronized TileController controller(Object tile) {
        if (tile == null) return null;
        Object old = XposedHelpers.getAdditionalInstanceField(tile, TAG);
        if (old instanceof TileController) return (TileController) old;
        Object component = field(tile, "mComponent");
        if (!(component instanceof ComponentName)) return null;
        ComponentName name = (ComponentName) component;
        if (!PACKAGE.equals(name.getPackageName())
                || !NetworkTileService.class.getName().equals(name.getClassName())) return null;
        try {
            Context context = (Context) field(tile, "mContext");
            if (context == null) context = (Context) field(tile, "mUserContext");
            if (context == null) return null;
            Drawable drawable = Icon.createWithResource(PACKAGE, iconResource(context)).loadDrawable(context);
            if (drawable == null) drawable = context.getDrawable(android.R.drawable.ic_menu_sort_by_size);
            Object icon = XposedHelpers.newInstance(
                    XposedHelpers.findClass(TILE + "$DrawableIcon", loader), drawable);
            Object user = field(tile, "mUser");
            TileController result = new TileController(tile, context, icon,
                    !(user instanceof Integer) || ((Integer) user) == 0);
            XposedHelpers.setAdditionalInstanceField(tile, TAG, result);
            result.start();
            return result;
        } catch (Throwable error) {
            log(error);
            return null;
        }
    }

    private static void captureDialogFactory() {
        Class<?> type = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.phone.SystemUIDialog$Factory", loader);
        if (type == null) return;
        XposedBridge.hookAllConstructors(type, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (!p.hasThrowable()) dialogFactory = new WeakReference<>(p.thisObject);
            }
        });
    }

    static AlertDialog newDialog(Context context) {
        Object factory = dialogFactory.get();
        if (factory != null) {
            try {
                Object result = XposedHelpers.callMethod(factory, "create", context);
                if (result instanceof AlertDialog) return (AlertDialog) result;
            } catch (Throwable error) { log(error); }
        }
        // Older SystemUI releases have a public Context constructor.
        try {
            return (AlertDialog) XposedHelpers.newInstance(XposedHelpers.findClass(
                    "com.android.systemui.statusbar.phone.SystemUIDialog", loader), context);
        } catch (Throwable ignored) {
            AlertDialog dialog = new AlertDialog.Builder(context).create();
            try {
                XposedHelpers.callStaticMethod(XposedHelpers.findClass(
                        "com.android.systemui.statusbar.phone.SystemUIDialog", loader),
                        "applyFlags", dialog, false);
                return dialog;
            } catch (Throwable ignoredFlags) { /* AOSP versions before this helper. */ }
            Window window = dialog.getWindow();
            if (window != null) {
                window.setType(2017); // Hidden TYPE_STATUS_BAR_SUB_PANEL, owned by SystemUI.
                window.addFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            }
            return dialog;
        }
    }

    static void showMenu(AlertDialog dialog, Object source) {
        Object animator = field(dialog, "mDialogTransitionAnimator");
        if (source != null && animator != null) {
            try {
                Class<?> expandable = loader.loadClass("com.android.systemui.animation.Expandable");
                if (expandable.isInstance(source)) {
                    Class<?> cujType = loader.loadClass("com.android.systemui.animation.DialogCuj");
                    // CUJ_SHADE_DIALOG_OPEN, shared with the built-in Internet tile.
                    Object cuj = cujType.getConstructor(int.class, String.class)
                            .newInstance(58, "pixel_network_mode");
                    Object controller = expandable.getMethod("dialogTransitionController", cujType)
                            .invoke(source, cuj);
                    if (controller != null && Boolean.TRUE.equals(
                            XposedHelpers.callMethod(animator, "show", dialog, controller, true))) return;
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                log(error);
            }
        }
        if (!dialog.isShowing()) dialog.show();
    }

    /** A native tintable bitmap keeps the indication visible in icon-only compact tiles. */
    static Object networkIcon(Context context, String label) {
        Bitmap bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(DisplayMetrics.DENSITY_DEFAULT);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);
        boolean plus = label.endsWith("+");
        String base = plus ? label.substring(0, label.length() - 1) : label;
        paint.setTextSize(84);
        paint.setTextSize(84 * Math.min(1f, (plus ? 78f : 90f) / paint.measureText(base)));
        Rect bounds = new Rect();
        paint.getTextBounds(base, 0, base.length(), bounds);
        canvas.drawText(base, plus ? 41 : 48, 48 - (bounds.top + bounds.bottom) / 2f, paint);
        if (plus) {
            paint.setTextSize(28);
            canvas.drawText("+", 85, 31, paint);
        }
        Drawable drawable = new BitmapDrawable(context.getResources(), bitmap);
        return XposedHelpers.newInstance(XposedHelpers.findClass(TILE + "$DrawableIcon", loader), drawable);
    }

    static int iconResource(Context context) throws android.content.pm.PackageManager.NameNotFoundException {
        return context.getPackageManager().getResourcesForApplication(PACKAGE)
                .getIdentifier("pixel_network", "drawable", PACKAGE);
    }

    static Object field(Object object, String name) {
        try { return XposedHelpers.getObjectField(object, name); }
        catch (Throwable missing) { return null; }
    }

    static void setField(Object object, String name, Object value) {
        try { XposedHelpers.setObjectField(object, name, value); }
        catch (Throwable ignored) { /* Optional State fields differ across releases. */ }
    }

    private static boolean hasMethod(Class<?> type, String name) {
        for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)) return true;
        }
        return false;
    }

    static void log(Throwable error) { XposedBridge.log("[PixelNetworkTile] " + error); }
    static void log(String message) { XposedBridge.log("[PixelNetworkTile] " + message); }
}
