package dev.pixelsuite;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** User-triggered restarts only. No arbitrary commands, force-stop, or system_server restart. */
public final class ScopeRestarter {
    public interface Callback { void finished(String target, String result); }
    interface Starter { Process start(String script) throws IOException; }
    private static final AtomicBoolean BUSY = new AtomicBoolean();
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "PixelScopeRestart"); thread.setDaemon(true); return thread;
    });
    private static final Starter ROOT = script -> new ProcessBuilder("su", "-c", script).redirectErrorStream(true).start();

    private ScopeRestarter() { }

    public static boolean busy() { return BUSY.get(); }

    public static String request(String target, Callback callback) {
        String script = script(target);
        if (script == null) return "invalid";
        if (!BUSY.compareAndSet(false, true)) return "busy";
        WORKER.execute(() -> {
            String result;
            try { result = execute(script, ROOT); }
            finally { BUSY.set(false); }
            callback.finished(target, result);
        });
        return "started";
    }

    static String script(String target) {
        final String names;
        if ("launcher".equals(target)) names = "com.google.android.apps.nexuslauncher";
        else if ("systemui".equals(target)) names = "com.android.systemui";
        else if ("motion".equals(target)) names = "com.google.android.apps.nexuslauncher com.android.systemui";
        else if ("google".equals(target)) names = "com.google.android.gms com.google.android.gms.persistent";
        else return null;
        // Every process name is from the fixed allowlist above. Never interpolate bridge input.
        return "if [ \"$(id -u)\" != 0 ]; then echo PMS_ROOT_REQUIRED; exit 77; fi\n"
                + "echo PMS_HAVE_ROOT\n"
                + "old=\"\"\nexpected=\"\"\n"
                + "for name in " + names + "; do\n"
                + "  pids=$(pidof \"$name\" 2>/dev/null || true)\n"
                + "  if [ -n \"$pids\" ]; then old=\"$old $pids\"; expected=\"$expected $name\"; fi\n"
                + "done\n"
                + "if [ -z \"$old\" ]; then echo PMS_NOT_RUNNING; exit 0; fi\n"
                + "for pid in $old; do kill -TERM \"$pid\" 2>/dev/null || true; done\n"
                + "attempt=0\n"
                + "while [ \"$attempt\" -lt 20 ]; do\n"
                + "  pending=0\n"
                + "  for name in $expected; do\n"
                + "    current=$(pidof \"$name\" 2>/dev/null || true)\n"
                + "    if [ -z \"$current\" ]; then pending=1; fi\n"
                + "    for pid in $current; do\n"
                + "      case \" $old \" in *\" $pid \"*) pending=1;; esac\n"
                + "    done\n"
                + "  done\n"
                + "  if [ \"$pending\" = 0 ]; then echo PMS_RESTARTED; exit 0; fi\n"
                + "  sleep 0.5\n  attempt=$((attempt + 1))\n"
                + "done\n"
                + "for pid in $old; do\n"
                + "  if kill -0 \"$pid\" 2>/dev/null; then echo PMS_FAILED; exit 1; fi\n"
                + "done\n"
                + "echo PMS_WAITING\n";
    }

    static String execute(String script, Starter starter) {
        Process process = null;
        try {
            process = starter.start(script);
            // Includes time for the user to approve the root manager's initial prompt.
            if (!process.waitFor(45, TimeUnit.SECONDS)) return "timeout";
            String output;
            try (InputStream input = process.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[512]; int count;
                while (bytes.size() < 8192 && (count = input.read(buffer, 0, Math.min(buffer.length, 8192 - bytes.size()))) > 0)
                    bytes.write(buffer, 0, count);
                output = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            }
            return result(process.exitValue(), output);
        } catch (IOException unavailable) { return "root_required"; }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); return "failed"; }
        catch (RuntimeException failure) { return "failed"; }
        finally {
            if (process != null) {
                process.destroy();
                if (process.isAlive()) process.destroyForcibly();
            }
        }
    }

    static String result(int exit, String output) {
        if (!line(output, "PMS_HAVE_ROOT")) return "root_required";
        if (exit != 0) return "failed";
        if (line(output, "PMS_RESTARTED")) return "restarted";
        if (line(output, "PMS_WAITING")) return "waiting";
        if (line(output, "PMS_NOT_RUNNING")) return "not_running";
        return "failed";
    }

    private static boolean line(String output, String marker) {
        for (String line : output.split("\\r?\\n")) if (marker.equals(line.trim())) return true;
        return false;
    }
}
