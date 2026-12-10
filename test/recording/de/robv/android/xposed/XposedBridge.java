package de.robv.android.xposed;

import java.lang.reflect.*;
import java.util.*;

/** Test-only callback recorder; never installs a hook in the phone's SystemUI. */
public final class XposedBridge {
    public static final Map<Member,List<XC_MethodHook>> hooks=new LinkedHashMap<>();
    public static int deoptFailures;
    public static void deoptimizeMethod(Member member){if(deoptFailures>0){deoptFailures--;throw new NoSuchMethodError("injected legacy API failure");}}
    public static XC_MethodHook.Unhook hookMethod(Member member,XC_MethodHook callback){
        List<XC_MethodHook> list=hooks.get(member);if(list==null){list=new ArrayList<>();hooks.put(member,list);}list.add(callback);
        return callback.new Unhook(){@Override public void unhook(){List<XC_MethodHook> current=hooks.get(member);if(current!=null){current.remove(callback);if(current.isEmpty())hooks.remove(member);}}};
    }
    public static Set<XC_MethodHook.Unhook> hookAllMethods(Class<?> type,String name,XC_MethodHook callback){for(Method m:type.getDeclaredMethods())if(m.getName().equals(name))hookMethod(m,callback);return Collections.emptySet();}
    public static Set<XC_MethodHook.Unhook> hookAllConstructors(Class<?> type,XC_MethodHook callback){for(Constructor<?> m:type.getDeclaredConstructors())hookMethod(m,callback);return Collections.emptySet();}
    public static Object invokeOriginalMethod(Member member,Object receiver,Object[] args)throws Throwable{return ((Method)member).invoke(receiver,args);}
    public static void log(String message){System.out.println(message);}
    public static final class Param extends XC_MethodHook.MethodHookParam {
        Object result;public boolean returnEarly;final Map<String,Object> extra=new HashMap<>();
        @Override public Object getResult(){return result;}
        @Override public void setResult(Object value){result=value;returnEarly=true;}
        @Override public void setObjectExtra(String key,Object value){extra.put(key,value);}
        @Override public Object getObjectExtra(String key){return extra.get(key);}
    }
    public static Param before(Member member,Object receiver,Object...args)throws Throwable {
        Param p=new Param();p.thisObject=receiver;p.args=args;
        List<XC_MethodHook> list=hooks.get(member);if(list!=null)for(XC_MethodHook hook:list)hook.beforeHookedMethod(p);return p;
    }
    public static void after(Member member,Param p)throws Throwable {List<XC_MethodHook> list=hooks.get(member);if(list!=null)for(int i=list.size()-1;i>=0;i--)list.get(i).afterHookedMethod(p);}
}
