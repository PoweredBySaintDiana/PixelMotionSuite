package de.robv.android.xposed;

import java.util.HashMap;

public abstract class XC_MethodHook {
    final int priority;
    public XC_MethodHook() { this(50); }
    public XC_MethodHook(int priority) { this.priority=priority; }
    protected void beforeHookedMethod(MethodHookParam p) throws Throwable { }
    protected void afterHookedMethod(MethodHookParam p) throws Throwable { }
    public static class MethodHookParam {
        public Object thisObject;
        public Object[] args;
        private Object result;
        private final HashMap<String,Object> extras=new HashMap<>();
        public Object getResult() { return result; }
        public void setResult(Object result) { this.result=result; }
        public boolean hasThrowable() { return false; }
        public void setObjectExtra(String key,Object value) { extras.put(key,value); }
        public Object getObjectExtra(String key) { return extras.get(key); }
    }
    public class Unhook { }
}
