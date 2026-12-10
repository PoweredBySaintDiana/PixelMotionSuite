package dev.pixelsuite;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public final class ScopeRestartTest {
    private static int checks;
    private static void check(boolean value) { checks++; if (!value) throw new AssertionError("check " + checks); }
    private static final class FakeProcess extends Process {
        String output; int code; boolean finished, destroyed;
        FakeProcess(String output, int code, boolean finished) { this.output=output; this.code=code; this.finished=finished; }
        public OutputStream getOutputStream() { return new ByteArrayOutputStream(); }
        public InputStream getInputStream() { return new ByteArrayInputStream(output.getBytes(StandardCharsets.UTF_8)); }
        public InputStream getErrorStream() { return new ByteArrayInputStream(new byte[0]); }
        public int waitFor() { return code; }
        public boolean waitFor(long timeout, TimeUnit unit) { check(timeout==45 && unit==TimeUnit.SECONDS); return finished; }
        public int exitValue() { return code; }
        public void destroy() { destroyed=true; }
        public boolean isAlive() { return !destroyed && !finished; }
        public Process destroyForcibly() { destroyed=true; return this; }
    }
    public static void main(String[] args) {
        if (args.length > 0) { System.out.print(ScopeRestarter.script(args[0])); return; }
        for (String target : new String[]{null, "", "android", "system", "reboot", "com.android.systemui",
                "systemui; reboot", "$(id)", "google\nreboot"}) check(ScopeRestarter.script(target)==null);
        for (String target : new String[]{"launcher","systemui","motion","google"}) {
            String script=ScopeRestarter.script(target);
            check(script!=null && script.contains("kill -TERM"));
            check(!script.contains("system_server") && !script.contains("force-stop") && !script.contains("reboot"));
            check(script.contains("PMS_HAVE_ROOT") && script.contains("PMS_WAITING"));
            check(script.contains("$old") && script.contains("$current"));
        }
        check(!ScopeRestarter.script("launcher").contains("com.android.systemui"));
        check(!ScopeRestarter.script("systemui").contains("nexuslauncher"));
        check(ScopeRestarter.script("google").contains("com.google.android.gms.persistent"));
        check(!ScopeRestarter.script("google").contains("com.google.android.gms.ui"));
        check(ScopeRestarter.result(0, "PMS_HAVE_ROOT\nPMS_RESTARTED\n").equals("restarted"));
        check(ScopeRestarter.result(0, "PMS_HAVE_ROOT\nPMS_WAITING\n").equals("waiting"));
        check(ScopeRestarter.result(0, "PMS_HAVE_ROOT\nPMS_NOT_RUNNING\n").equals("not_running"));
        check(ScopeRestarter.result(1, "PMS_HAVE_ROOT\nPMS_RESTARTED\n").equals("failed"));
        check(ScopeRestarter.result(0, "Permission denied").equals("root_required"));
        check(ScopeRestarter.result(77, "PMS_ROOT_REQUIRED").equals("root_required"));
        check(ScopeRestarter.result(0, "PMS_HAVE_ROOT\nnot_PMS_RESTARTED\n").equals("failed"));
        for (boolean finished : new boolean[]{true, false}) {
            FakeProcess process=new FakeProcess("PMS_HAVE_ROOT\nPMS_RESTARTED\n",0,finished);
            check(ScopeRestarter.execute("script", command -> process).equals(finished ? "restarted" : "timeout"));
            check(process.destroyed);
        }
        check(ScopeRestarter.execute("script", command -> {throw new IOException();}).equals("root_required"));
        check(ScopeRestarter.request("reboot", (t,r)->{throw new AssertionError();}).equals("invalid"));
        check(!ScopeRestarter.busy());
        System.out.println("PASS scope restart: " + checks + " allowlist, output, timeout and cleanup checks");
    }
}
