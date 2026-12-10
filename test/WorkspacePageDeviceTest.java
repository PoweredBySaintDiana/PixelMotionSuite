package dev.pixelmotion.a11.motion;

import android.animation.*;
import android.content.Context;
import android.os.*;
import android.view.View;
import android.widget.FrameLayout;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.*;
import java.util.*;

/** Real launcher ABI and module-offset cancellation with Android animator clocks. */
public final class WorkspacePageDeviceTest {
    static int checks;
    static void check(boolean v,String reason){checks++;if(!v)throw new AssertionError(reason);}
    static Field field(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    static Object allocate(Class<?> type)throws Exception{Class<?> u=Class.forName("sun.misc.Unsafe");Object instance=field(u,"theUnsafe").get(null);return u.getMethod("allocateInstance",Class.class).invoke(instance,type);}
    public static void main(String[] args)throws Throwable {
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{error.printStackTrace(System.out);System.exit(1);});
        Looper.prepareMainLooper();Class<?> thread=Class.forName("android.app.ActivityThread");Object main=thread.getMethod("systemMain").invoke(null);
        Context system=(Context)thread.getMethod("getSystemContext").invoke(main),context=system.createPackageContext("com.google.android.apps.nexuslauncher",3);ClassLoader loader=context.getClassLoader();
        Class<?> memory=Class.forName("com.android.internal.os.ApplicationSharedMemory");memory.getMethod("setInstance",memory).invoke(null,memory.getMethod("create").invoke(null));
        Class<?> workspaceType=loader.loadClass("com.android.launcher3.Workspace"),launcherType=loader.loadClass("com.android.launcher3.Launcher"),paged=workspaceType.getSuperclass(),stateType=loader.loadClass("com.android.launcher3.LauncherState");
        Object owner=allocate(loader.loadClass("com.google.android.apps.nexuslauncher.NexusLauncherActivity")),workspace=allocate(workspaceType);field(workspaceType,"mLauncher").set(workspace,owner);
        Field managerField=field(launcherType,"mStateManager");Object manager=allocate(managerField.getType());managerField.set(owner,manager);Field state=field(manager.getClass(),"mState");Object normal=field(stateType,"NORMAL").get(null);state.set(manager,normal);
        Field attach=field(View.class,"mAttachInfo");Object info=allocate(attach.getType());field(info.getClass(),"mHasWindowFocus").setBoolean(info,true);attach.set(workspace,info);check(((View)workspace).hasWindowFocus(),"native focus predicate accepts attached workspace model");
        Field dragging=field(paged,"mIsBeingDragged"),pageInTransition=field(paged,"mIsPageInTransition");Method begin=paged.getDeclaredMethod("pageBeginTransition");
        View dock=new FrameLayout(context);
        WorkspaceMotion.install();HomeInterruption.install(loader);
        WorkspacePageInterruption.install(loader,activity -> Motion.interruptWorkspaceForPage(activity,dock));
        check(XposedBridge.hooks.containsKey(begin),"real launcher paging entry is hooked");
        Map<Object,WorkspaceMotion> motions=(Map<Object,WorkspaceMotion>)field(Motion.class,"WORKSPACE_MOTIONS").get(null);
        View page=new FrameLayout(context),row=new FrameLayout(context);page.setTranslationY(13);dock.setTranslationY(29);row.setTranslationY(7);
        WorkspaceMotion motion=new WorkspaceMotion(loader);motions.put(owner,motion);int[] clips={0};
        // The real SpringAnimationBuilder depends on the running launcher's
        // Dagger component. Use Android animator clocks against the actual module
        // offset objects here; analytical spring behavior has its own unit test.
        Class<?> offsetType=Class.forName(WorkspaceMotion.class.getName()+"$Offset");Constructor<?> offsetConstructor=offsetType.getDeclaredConstructor(View.class);offsetConstructor.setAccessible(true);
        android.util.FloatProperty property=(android.util.FloatProperty)field(WorkspaceMotion.class,"OFFSET").get(null);
        Map<View,Object> owned=(Map<View,Object>)field(WorkspaceMotion.class,"owned").get(motion),offsets=(Map<View,Object>)field(WorkspaceMotion.class,"OFFSETS").get(null);
        Field runningField=field(WorkspaceMotion.class,"running"),cleanupField=field(WorkspaceMotion.class,"cleanup");
        for(boolean existingTransition:new boolean[]{false,true})for(int millis:new int[]{0,50,160,300}){
            state.set(manager,normal);dragging.setBoolean(workspace,false);pageInTransition.setBoolean(workspace,existingTransition);
            AnimatorSet running=new AnimatorSet();int i=0;
            for(View view:Arrays.asList(page,dock,row)){
                Object offset=offsetConstructor.newInstance(view);owned.put(view,offset);offsets.put(view,offset);
                ObjectAnimator animator=ObjectAnimator.ofFloat(offset,property,-70f-20*i,0f);animator.setDuration(600);animator.setStartDelay(i*15);animator.setInterpolator(new android.view.animation.LinearInterpolator());field(offsetType,"animator").set(offset,animator);running.play(animator);i++;
            }
            clips[0]++;cleanupField.set(motion,(Runnable)()->clips[0]--);runningField.set(motion,running);running.start();for(Animator a:running.getChildAnimations())((ValueAnimator)a).setCurrentPlayTime(millis);
            XposedBridge.Param ignored=XposedBridge.before(begin,workspace);check(motion.active()&&clips[0]==1,"no accepted page drag leaves return rebound running");
            dragging.setBoolean(workspace,true);state.set(manager,field(stateType,"BACKGROUND_APP").get(null));XposedBridge.before(begin,workspace);check(motion.active(),"background/proxy workspace cannot consume a return");
            state.set(manager,normal);XposedBridge.Param call=XposedBridge.before(begin,workspace);
            check(!call.returnEarly&&!ignored.returnEarly,"native paging callback is not blocked or replaced");
            check(motion.active()&&running.isStarted()&&clips[0]==1,"dock spring retains its clock and clipping lease");
            check(owned.size()==1&&owned.containsKey(dock)&&page.getTranslationY()==13&&row.getTranslationY()==7,
                    "workspace offsets are released before native scroll");
            check(pageInTransition.getBoolean(workspace)==existingTransition,"existing native page transition state is unchanged");
            XposedBridge.before(begin,workspace);check(clips[0]==1,"repeat drag leaves the dock spring running");
            for(Animator a:running.getChildAnimations())((ValueAnimator)a).setCurrentPlayTime(500);
            check(page.getTranslationY()==13&&row.getTranslationY()==7&&Math.abs(dock.getTranslationY()-14)<.01f,
                    "late samples move only the dock, using its original uninterrupted curve");
            running.end();
            motion.clear(); // The fixture supplies its own AnimationSet.
            check(dock.getTranslationY()==29&&clips[0]==0,"dock reaches rest and releases its lease");
        }
        motions.remove(owner);System.out.println("PASS workspace page device probe: "+checks+" real launcher callback, module-offset and Android animator handoff checks; no display/window, install or restart.");System.exit(0);
    }
}
