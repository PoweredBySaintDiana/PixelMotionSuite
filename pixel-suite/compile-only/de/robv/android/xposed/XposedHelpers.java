package de.robv.android.xposed;

/** Compile-only signatures; the framework supplies the implementation. */
public final class XposedHelpers {
    public static Class<?> findClass(String name, ClassLoader loader) { return null; }
    public static Class<?> findClassIfExists(String name, ClassLoader loader) { return null; }
    public static Object callMethod(Object object, String name, Object... args) { return null; }
    public static Object callStaticMethod(Class<?> type, String name, Object... args) { return null; }
    public static Object newInstance(Class<?> type, Object... args) { return null; }
    public static Object getObjectField(Object object, String name) { return null; }
    public static void setObjectField(Object object, String name, Object value) { }
    public static Object getAdditionalInstanceField(Object object, String key) { return null; }
    public static Object setAdditionalInstanceField(Object object, String key, Object value) { return null; }
}
