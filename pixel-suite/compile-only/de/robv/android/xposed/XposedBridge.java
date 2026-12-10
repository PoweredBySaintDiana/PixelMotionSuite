package de.robv.android.xposed;

public final class XposedBridge {
    public static XC_MethodHook.Unhook hookMethod(java.lang.reflect.Member method, XC_MethodHook hook) { return null; }
    public static java.util.Set<XC_MethodHook.Unhook> hookAllMethods(Class<?> type, String name, XC_MethodHook hook) { return null; }
    public static java.util.Set<XC_MethodHook.Unhook> hookAllConstructors(Class<?> type, XC_MethodHook hook) { return null; }
    public static Object invokeOriginalMethod(java.lang.reflect.Member method, Object thisObject,
            Object[] args) throws Throwable { return null; }
    public static void deoptimizeMethod(java.lang.reflect.Member member) { }
    public static void log(String message) { }
}
