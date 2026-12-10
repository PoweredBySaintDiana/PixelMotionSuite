package dev.pixelsuite.location;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/** Exercise the real GMS binding and argument replacement using public city fixtures. */
public final class LocationMergeTest {
    public enum State { OK, NO_LOCATION; public static final State a = OK, b = NO_LOCATION; }
    public static class Position {
        public int a, b, c;
        Position(double lat, double lon, int accuracy) { a=(int)(lat*1e7); b=(int)(lon*1e7); c=accuracy*1000; }
    }
    public static class Result { public Position d; public State e; public long f; public boolean g; }
    public static class Scan {}
    public static class Radio { public int d; public long f; }
    public static class Wifi extends Result {
        public int a; public Scan b; public List<?> c;
        public Wifi(int kind, Position p, State state, long time, Scan scan, boolean models, List<?> details) {
            a=kind; d=p; e=state; f=time; b=scan; g=models; c=details;
        }
    }
    public static class Cell extends Result {
        public Radio b;
        Cell(Position p, long time) { d=p; e=State.OK; f=time; }
    }
    public static class Aggregate {
        public Wifi a; public Cell b; public Result c;
        public Aggregate(Result chosen, Wifi wifi, Cell cell) { c=chosen; a=wifi; b=cell; }
        @Override public String toString() { return "NetworkLocation [bestResult=" + c + "]"; }
    }
    private static int checks;
    private static void check(boolean value) { checks++; if (!value) throw new AssertionError("check " + checks); }
    public static void main(String[] args) throws Exception {
        Constructor<LocationGuard> constructor = LocationGuard.class.getDeclaredConstructor(boolean.class);
        constructor.setAccessible(true); LocationGuard module = constructor.newInstance(true);
        GmsBinding binding = new GmsBinding(Aggregate.class);
        Method method = LocationGuard.class.getDeclaredMethod("guard", GmsBinding.class, Object.class, Object.class, Object.class);
        method.setAccessible(true);
        long now = android.os.SystemClock.elapsedRealtime();
        Wifi wifi = new Wifi(7, new Position(19.4326, -99.1332, 20), State.OK, now-100,
                new Scan(), true, Arrays.asList("private-detail"));
        Cell cell = new Cell(new Position(23.0207, 113.7518, 100), now-500);
        Object[] updated = (Object[]) method.invoke(module, binding, wifi, wifi, cell);
        check(updated[0] == cell && updated[2] == cell);
        Wifi stripped = (Wifi) updated[1];
        check(stripped != wifi && stripped.d == null && stripped.e == State.NO_LOCATION);
        check(stripped.c.isEmpty() && stripped.b == wifi.b && stripped.f == wifi.f && stripped.g == wifi.g);
        check(wifi.d != null && !wifi.c.isEmpty()); // native input is untouched
        Object[] again = (Object[]) method.invoke(module, binding, cell, stripped, cell);
        check(again == null); // idempotent alongside the old guard during migration
        for (Cell invalid : new Cell[]{null, new Cell(cell.d, now-120001),
                new Cell(new Position(23, 113, 30001), now), new Cell(cell.d, now+1)}) {
            updated = (Object[]) method.invoke(module, binding, wifi, wifi, invalid);
            check(updated[0] == null && updated[2] == invalid && ((Wifi) updated[1]).d == null);
        }
        try {
            method.invoke(module, binding, new Result(), wifi, cell);
            throw new AssertionError("unexpected best-result identity must fail open");
        } catch (InvocationTargetException expected) { check(expected.getCause() instanceof IllegalArgumentException); }
        check(GuardPolicy.cellularOnly(new GuardPolicy.Point(48.4392, 22.7199, 30, 1000)).action == GuardPolicy.USE_CELL);
        check(GuardPolicy.cellularOnly(new GuardPolicy.Point(Double.NaN, 1, 30, 1000)).action == GuardPolicy.DROP_WIFI);
        System.out.println("PASS merged location binding/arguments: " + checks);
    }
}
