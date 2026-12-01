package de.robv.android.xposed;

import java.lang.reflect.Member;
import java.util.*;

/** Test-only ordered hook executor; no production dependency on this implementation. */
public final class XposedBridge {
    private static final Map<Member,List<XC_MethodHook>> hooks=new HashMap<>();
    public interface Body { Object run() throws Throwable; }
    public static XC_MethodHook.Unhook hookMethod(Member method,XC_MethodHook hook) {
        List<XC_MethodHook> list=hooks.get(method);
        if(list==null){list=new ArrayList<>();hooks.put(method,list);}
        list.add(hook); list.sort((a,b)->Integer.compare(b.priority,a.priority)); return null;
    }
    public static Object run(Member method,Object owner,Object[] args,Body body) throws Throwable {
        XC_MethodHook.MethodHookParam call=new XC_MethodHook.MethodHookParam();call.thisObject=owner;call.args=args;
        List<XC_MethodHook> list=hooks.get(method);if(list==null)return body.run();
        for(XC_MethodHook hook:list)hook.beforeHookedMethod(call);
        call.setResult(body.run());
        for(int n=list.size()-1;n>=0;n--)list.get(n).afterHookedMethod(call);
        return call.getResult();
    }
    public static void log(String message) { }
}
