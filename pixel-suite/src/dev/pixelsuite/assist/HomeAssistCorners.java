package dev.pixelsuite.assist;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.*;
import android.content.res.Configuration;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.widget.FrameLayout;
import de.robv.android.xposed.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** The original Q hints in the launcher's own window, driven only by lifecycle/state events. */
public final class HomeAssistCorners {
    private static final Map<Activity,WeakReference<Session>> SESSIONS=new WeakHashMap<>();
    private static boolean installed,warned;
    final Class<?> launcher,listenerType;
    final Field manager,current;
    final Method add,remove,inTransition;
    final Object normal;
    HomeAssistCorners(ClassLoader loader)throws ReflectiveOperationException {
        launcher=Class.forName("com.android.launcher3.Launcher",false,loader);
        manager=field(launcher,"mStateManager");current=field(manager.getType(),"mState");
        normal=field(Class.forName("com.android.launcher3.LauncherState",false,loader),"NORMAL").get(null);
        listenerType=Class.forName("com.android.launcher3.statemanager.StateManager$StateListener",false,loader);
        add=manager.getType().getDeclaredMethod("addStateListener",listenerType);
        remove=manager.getType().getDeclaredMethod("removeStateListener",listenerType);
        inTransition=manager.getType().getDeclaredMethod("isInTransition");
        listenerType.getMethod("onStateTransitionStart",Object.class);listenerType.getMethod("onStateTransitionComplete",Object.class);
    }
    public static synchronized void install(ClassLoader loader){
        if(installed)return;ArrayList<XC_MethodHook.Unhook> hooks=new ArrayList<>();
        try{
            HomeAssistCorners api=new HomeAssistCorners(loader);
            Method create=method(api.launcher,"onCreate",Bundle.class),resume=method(api.launcher,"onResume"),pause=method(api.launcher,"onPause"),destroy=method(api.launcher,"onDestroy"),focus=method(api.launcher,"onWindowFocusChanged",boolean.class);
            Class<?> ui=Class.forName("com.android.launcher3.util.SystemUiController",false,loader);
            Method colors=ui.getDeclaredMethod("updateUiState",int.class,int.class);Field uiView=field(ui,"mView");
            hooks.add(XposedBridge.hookMethod(create,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){
                if(!p.hasThrowable()&&api.launcher.isInstance(p.thisObject))api.attach((Activity)p.thisObject);
            }}));
            hooks.add(XposedBridge.hookMethod(resume,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){
                if(p.hasThrowable()||!api.launcher.isInstance(p.thisObject))return;
                Session session=api.attach((Activity)p.thisObject);if(session!=null){session.resumed=true;session.refreshState();session.update();}
            }}));
            hooks.add(XposedBridge.hookMethod(pause,new XC_MethodHook(){@Override protected void beforeHookedMethod(MethodHookParam p){
                Session session=session(p.thisObject);if(session!=null){session.resumed=false;session.update();}
            }}));
            hooks.add(XposedBridge.hookMethod(destroy,new XC_MethodHook(){@Override protected void beforeHookedMethod(MethodHookParam p){Session session=session(p.thisObject);if(session!=null)session.close();}}));
            hooks.add(XposedBridge.hookMethod(focus,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){Session session=session(p.thisObject);if(session!=null)session.update();}}));
            hooks.add(XposedBridge.hookMethod(colors,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){
                if(p.hasThrowable())return;try{
                    View source=(View)uiView.get(p.thisObject);if(source==null)return;
                    for(WeakReference<Session> ref:new ArrayList<>(SESSIONS.values())){Session session=ref.get();if(session!=null&&session.root==source.getRootView())session.update();}
                }catch(ReflectiveOperationException|RuntimeException error){warn(error);}
            }}));
            Method deopt=XposedBridge.class.getMethod("deoptimizeMethod",Member.class);
            for(Method m:new Method[]{create,resume,pause,destroy,focus,colors})deopt.invoke(null,m);
            installed=true;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError error){for(XC_MethodHook.Unhook hook:hooks)if(hook!=null)try{hook.unhook();}catch(RuntimeException ignored){}warn(error);}
    }
    static Session session(Object activity){WeakReference<Session> ref=SESSIONS.get(activity);return ref==null?null:ref.get();}
    Session attach(Activity activity){
        Session previous=session(activity);if(previous!=null&&!previous.closed)return previous;
        Session created=null;
        try{
            View view=activity.getWindow().getDecorView();if(!(view instanceof FrameLayout))return null;
            if(view.getDisplay()!=null&&view.getDisplay().getDisplayId()!=Display.DEFAULT_DISPLAY)return null;
            created=new Session(this,activity,(FrameLayout)view);created.connect();
            SESSIONS.put(activity,new WeakReference<>(created));return created;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError error){if(created!=null)created.close();warn(error);return null;}
    }
    static boolean eligible(boolean gestural,boolean interactive,int displayState,boolean resumed,
            boolean focused,boolean normal,boolean transitioning,boolean locked,boolean windowVisible){
        return gestural&&interactive&&displayState==Display.STATE_ON&&resumed&&focused&&normal&&!transitioning&&!locked&&windowVisible;
    }
    static final class Session {
        final HomeAssistCorners api;
        final WeakReference<Activity> activity;
        final FrameLayout root;
        final Object manager,listener;
        final KeyguardManager keyguard;
        final PowerManager power;
        HomeLayer layer;
        boolean resumed,normal,transitioning,closed,registered,listening;
        final BroadcastReceiver receiver=new BroadcastReceiver(){@Override public void onReceive(Context context,Intent intent){update();}};
        Session(HomeAssistCorners api,Activity activity,FrameLayout root)throws ReflectiveOperationException {
            this.api=api;this.activity=new WeakReference<>(activity);this.root=root;manager=api.manager.get(activity);
            if(manager==null)throw new IllegalStateException("Launcher state manager not ready");
            keyguard=activity.getSystemService(KeyguardManager.class);power=activity.getSystemService(PowerManager.class);
            listener=Proxy.newProxyInstance(api.listenerType.getClassLoader(),new Class<?>[]{api.listenerType},(proxy,method,args)->{
                String name=method.getName();if(name.equals("hashCode"))return System.identityHashCode(proxy);if(name.equals("equals"))return proxy==args[0];if(name.equals("toString"))return "ClassicHomeCornerListener";
                if(name.equals("onStateTransitionStart")){transitioning=true;normal=args[0]==api.normal;update();}
                else if(name.equals("onStateTransitionComplete")){normal=args[0]==api.normal;transitioning=false;update();}
                return null;
            });
            refreshState();
        }
        void connect()throws ReflectiveOperationException {
            layer=new HomeLayer(this);root.addView(layer,new FrameLayout.LayoutParams(-1,-1));
            api.add.invoke(manager,listener);listening=true;
            IntentFilter events=new IntentFilter(Intent.ACTION_SCREEN_ON);events.addAction(Intent.ACTION_SCREEN_OFF);events.addAction(Intent.ACTION_USER_PRESENT);
            root.getContext().registerReceiver(receiver,events,null,new Handler(Looper.getMainLooper()),Context.RECEIVER_NOT_EXPORTED);registered=true;
        }
        void refreshState(){try{normal=api.current.get(manager)==api.normal;transitioning=(Boolean)api.inTransition.invoke(manager);}catch(ReflectiveOperationException|RuntimeException error){normal=false;warn(error);}}
        void update(){
            if(closed||layer==null)return;
            try{
                Activity owner=activity.get();Display display=root.getDisplay();
                int id=root.getResources().getIdentifier("config_navBarInteractionMode","integer","android");
                boolean show=owner!=null&&display!=null&&display.getDisplayId()==Display.DEFAULT_DISPLAY&&root.isAttachedToWindow()
                        &&id!=0&&power!=null&&keyguard!=null&&eligible(root.getResources().getInteger(id)==2,power.isInteractive(),display.getState(),
                        resumed,owner.hasWindowFocus(),normal,transitioning,keyguard.isKeyguardLocked(),root.getWindowVisibility()==View.VISIBLE);
                if(show){
                    WindowInsetsController insets=owner.getWindow().getInsetsController();
                    boolean dark=insets==null?(root.getSystemUiVisibility()&View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR)!=0
                            :(insets.getSystemBarsAppearance()&WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS)!=0;
                    layer.corners.darkness(dark?1f:0f);
                }
                layer.corners.visible(show);layer.setVisibility(show?View.VISIBLE:View.INVISIBLE);
            }catch(ReflectiveOperationException|RuntimeException|LinkageError error){layer.setVisibility(View.INVISIBLE);layer.corners.stop();warn(error);}
        }
        void close(){
            if(closed)return;closed=true;
            if(listening){try{api.remove.invoke(manager,listener);}catch(ReflectiveOperationException|RuntimeException error){warn(error);}listening=false;}
            if(registered){root.getContext().unregisterReceiver(receiver);registered=false;}
            if(layer!=null){layer.corners.stop();root.removeView(layer);layer=null;}
            Activity owner=activity.get();if(owner!=null)SESSIONS.remove(owner);
        }
    }
    /** MATCH_PARENT is measured by DecorView from the first frame; no fitted overlay. */
    static final class HomeLayer extends FrameLayout {
        final Session session;CornerOverlay corners;
        HomeLayer(Session session)throws ReflectiveOperationException {
            super(session.root.getContext());this.session=session;
            setClipChildren(false);setClipToPadding(false);setClickable(false);setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);setVisibility(INVISIBLE);
            corners=new CornerOverlay(getContext(),session.root);addView(corners,new FrameLayout.LayoutParams(-1,-1));
        }
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();session.update();}
        @Override protected void onDetachedFromWindow(){corners.stop();super.onDetachedFromWindow();}
        @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);if(corners!=null)session.update();}
        @Override protected void onConfigurationChanged(Configuration configuration){
            super.onConfigurationChanged(configuration);
            try{CornerOverlay next=new CornerOverlay(getContext(),session.root);corners.stop();removeView(corners);corners=next;addView(next,new FrameLayout.LayoutParams(-1,-1));session.update();}
            catch(ReflectiveOperationException|RuntimeException|LinkageError error){corners.stop();setVisibility(INVISIBLE);warn(error);}
        }
    }
    private static Field field(Class<?> type,String name)throws NoSuchFieldException{Field field=type.getDeclaredField(name);field.setAccessible(true);return field;}
    private static Method method(Class<?> type,String name,Class<?>...args)throws NoSuchMethodException{for(Class<?> c=type;c!=null;c=c.getSuperclass())try{Method method=c.getDeclaredMethod(name,args);method.setAccessible(true);return method;}catch(NoSuchMethodException ignored){}throw new NoSuchMethodException(name);}
    private static void warn(Throwable error){if(!warned){warned=true;Log.w("PixelSuite","Home assistant corners unavailable",error);}}
    private HomeAssistCorners(){throw new AssertionError();}
}
