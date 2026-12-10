package dev.pixelsuite.status;

import java.lang.ref.Reference;
import java.lang.reflect.Field;
import java.util.List;

public final class WeakIdentityRegistryTest {
    private static int count;
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); count++; }
    static final class Signal {
        int level;
        Signal(int level) { this.level = level; }
        @Override public boolean equals(Object o) { return o instanceof Signal && ((Signal)o).level == level; }
        @Override public int hashCode() { return level; }
    }
    public static void main(String[] args) throws Exception {
        WeakIdentityRegistry<Signal,Object> registry = new WeakIdentityRegistry<>();
        Signal home = new Signal(4), shade = new Signal(4), lock = new Signal(4);
        Object black = new Object(), blackShade = new Object(), white = new Object();
        registry.put(home, black); registry.put(shade, blackShade); registry.put(lock, white);
        check(registry.get(home) == black);
        check(registry.get(shade) == blackShade);
        check(registry.get(lock) == white);
        check(registry.get(new Signal(4)) == null);
        home.level = 1; shade.level = 2;
        check(registry.get(home) == black);
        check(registry.get(shade) == blackShade);
        Object replacement = new Object(); registry.put(home, replacement);
        check(registry.get(home) == replacement);
        check(registry.get(lock) == white);
        // Clear actual weak references deterministically, without relying on GC timing.
        Field entries = WeakIdentityRegistry.class.getDeclaredField("entries"); entries.setAccessible(true);
        List<?> list = (List<?>)entries.get(registry);
        Object entry = list.get(0);
        Field key = entry.getClass().getDeclaredField("key"); key.setAccessible(true);
        ((Reference<?>)key.get(entry)).clear();
        check(registry.get(shade) == null);
        check(list.size() == 2);
        entry = list.get(0);
        Field value = entry.getClass().getDeclaredField("value"); value.setAccessible(true);
        ((Reference<?>)value.get(entry)).clear();
        check(registry.get(lock) == null);
        check(list.size() == 1);
        check(registry.get(home) == replacement);
        System.out.println("PASS " + count + " signal identity, mutable level, replacement and weak cleanup checks");
    }
}
