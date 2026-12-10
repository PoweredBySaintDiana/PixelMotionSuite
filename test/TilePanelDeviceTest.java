package dev.pixelsuite.shade;

/** Shared icons-test assertions only. No panel adapter belongs to this baseline. */
public final class TilePanelDeviceTest {
    public static int checks;
    public static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static java.lang.reflect.Field field(Class<?> type,String name)throws Exception{java.lang.reflect.Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    public static Object allocate(Class<?> type)throws Exception{Class<?> u=Class.forName("sun.misc.Unsafe");Object instance=field(u,"theUnsafe").get(null);return u.getMethod("allocateInstance",Class.class).invoke(instance,type);}
    public static void icons(android.content.Context host,android.content.Context assets,String folder)throws Throwable{RTileIconsDeviceTest.run(host,assets,folder);System.out.println("PASS independent R tile artwork: "+checks+" checks");}
}
