package dev.pixelsuite.location;

import android.app.Application;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/** GoogleLocationGuard 1.1 cellular policy, hosted by the suite's existing Xposed entry. */
public final class LocationGuard {
    private static final String GMS = "com.google.android.gms", TAG = "PixelLocationGuard";
    private static boolean installed;
    private final boolean enabled;
    private volatile String aggregateName;
    private Context context;
    private long gmsVersion;
    private final Set<Class<?>> bound = Collections.newSetFromMap(new IdentityHashMap<Class<?>, Boolean>());
    private final AtomicReference<XC_MethodHook.Unhook> watcher = new AtomicReference<>();
    private final AtomicBoolean ready = new AtomicBoolean(), reporting = new AtomicBoolean();
    private final AtomicLong checked = new AtomicLong(), rejected = new AtomicLong(), cellSelected = new AtomicLong();
    private long lastReport = -30000, lastLog = -30000;
    private String lastReason = "none";

    private LocationGuard(boolean enabled) { this.enabled = enabled; }

    public static synchronized void install(ClassLoader loader, boolean enabled) {
        if (installed) return;
        installed = true;
        LocationGuard guard = new LocationGuard(enabled);
        try {
            Method attach = Application.class.getDeclaredMethod("attach", Context.class);
            AtomicReference<XC_MethodHook.Unhook> once = new AtomicReference<>();
            once.set(XposedBridge.hookMethod(attach, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        if (!p.hasThrowable()) guard.connect((Context) p.thisObject, loader);
                    } catch (Throwable error) {
                        note("DISABLED " + error.getClass().getSimpleName()); guard.report("ERROR", true);
                    } finally {
                        XC_MethodHook.Unhook hook = once.getAndSet(null);
                        if (hook != null) hook.unhook();
                    }
                }
            }));
        } catch (Throwable error) { note("ATTACH_UNAVAILABLE " + error.getClass().getSimpleName()); }
    }

    private void connect(Context app, ClassLoader initial) throws Exception {
        context = app;
        gmsVersion = app.getPackageManager().getPackageInfo(GMS, 0).getLongVersionCode();
        if (!enabled) { report("DISABLED", true); return; }
        aggregateName = gmsVersion == 264632035L ? "hvrv" : gmsVersion == 264831035L ? "hzdz" : null;
        if (aggregateName == null) {
            note("UNSUPPORTED_GMS version=" + gmsVersion); report("UNSUPPORTED_GMS", true); return;
        }
        Method load = ClassLoader.class.getDeclaredMethod("loadClass", String.class, boolean.class);
        watcher.set(XposedBridge.hookMethod(load, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                if (!p.hasThrowable() && aggregateName.equals(p.args[0]) && p.getResult() instanceof Class<?>) {
                    try { bind((Class<?>) p.getResult()); }
                    catch (Throwable error) { note("BIND_UNAVAILABLE " + error.getClass().getSimpleName()); }
                }
            }
        }));
        try { bind(Class.forName(aggregateName, false, initial)); }
        catch (ClassNotFoundException ignored) { }
        note("WAITING_FOR_NLP version=" + gmsVersion); report("WAITING_FOR_NLP", true);
    }

    private synchronized void bind(Class<?> target) throws Exception {
        if (bound.contains(target)) return;
        GmsBinding binding = new GmsBinding(target);
        XposedBridge.hookMethod(binding.aggregate, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                try {
                    if (ready.compareAndSet(false, true)) {
                        XC_MethodHook.Unhook hook = watcher.getAndSet(null);
                        if (hook != null) hook.unhook();
                        note("READY constructor_guard; temporary_class_watcher_removed");
                    }
                    Object[] replacement = guard(binding, p.args[0], p.args[1], p.args[2]);
                    if (replacement != null) p.args = replacement;
                } catch (Throwable error) { note("DECISION_FAILED_OPEN " + error.getClass().getSimpleName()); }
            }
        });
        bound.add(target); note("ABI_BOUND " + target.getName());
    }

    private synchronized Object[] guard(GmsBinding binding, Object chosen, Object wifi, Object cell) throws Exception {
        checked.incrementAndGet();
        long now = SystemClock.elapsedRealtime();
        GuardPolicy.Point wifiPoint = binding.point(wifi, now), cellPoint = binding.point(cell, now);
        GuardPolicy.Decision decision = GuardPolicy.cellularOnly(cellPoint);
        // Validate before modifying anything. Never create a city, a coordinate or a GPS request.
        if (chosen != null && chosen != wifi && chosen != cell) throw new IllegalArgumentException("Unexpected chosen source");
        Object correctedWifi = wifiPoint == null ? wifi : binding.withoutPosition(wifi);
        Object correctedChosen = decision.action == GuardPolicy.USE_CELL ? cell : null;
        if (wifiPoint != null) rejected.incrementAndGet();
        if (correctedChosen == cell && cell != null) cellSelected.incrementAndGet();
        boolean changed = !lastReason.equals(decision.reason);
        lastReason = decision.reason;
        if (changed || now - lastLog >= 30000) {
            lastLog = now; note("CELLULAR_ONLY replacement=" + (correctedChosen == cell && cell != null ? "CELL" : "NONE"));
        }
        report("READY", changed);
        return correctedChosen == chosen && correctedWifi == wifi ? null : new Object[]{correctedChosen, correctedWifi, cell};
    }

    private synchronized void report(String state, boolean force) {
        Context app = context; if (app == null) return;
        long now = SystemClock.elapsedRealtime();
        if (!force && now - lastReport < 30000) return;
        if (!reporting.compareAndSet(false, true)) return;
        lastReport = now;
        Bundle value = new Bundle(); value.putString("state", state); value.putString("reason", lastReason);
        value.putLong("checked", checked.get()); value.putLong("rejected", rejected.get());
        value.putLong("cell_selected", cellSelected.get()); value.putLong("gms_version", gmsVersion);
        value.putInt("pid", Process.myPid());
        value.putInt("boot", Settings.Global.getInt(app.getContentResolver(), Settings.Global.BOOT_COUNT, -1));
        Thread worker = new Thread(() -> {
            try { app.getContentResolver().call(Uri.parse(LocationStatusProvider.URI), "report", null, value); }
            catch (RuntimeException error) { note("STATUS_UNAVAILABLE " + error.getClass().getSimpleName()); }
            finally { reporting.set(false); }
        }, "PixelLocationStatus");
        worker.setDaemon(true); worker.start();
    }

    private static void note(String value) { Log.i(TAG, value); }
}
