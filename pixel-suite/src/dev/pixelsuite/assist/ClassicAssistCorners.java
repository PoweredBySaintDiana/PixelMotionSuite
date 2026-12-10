package dev.pixelsuite.assist;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/** Android 17 lifecycle adapter for Q's original assistant corner drawing/animation. */
public final class ClassicAssistCorners {
    private static final String KEYGUARD="com.android.systemui.statusbar.policy.KeyguardStateControllerImpl";
    private static final String STATUS="com.android.systemui.statusbar.StatusBarStateControllerImpl";
    private static final String ROOT="com.android.systemui.shade.NotificationShadeWindowView";
    private static final String DOZE="com.android.systemui.statusbar.phone.DozeServiceHost";
    private static final Map<ViewGroup,WeakReference<Session>> SESSIONS=new WeakHashMap<>();
    private static Handler main;
    private static Object keyguard,status;
    private static Field showing,occluded,goingAway,dozeAmount,isDozing;
    private static boolean installed,warned,queued,dozeHidden;

    public static synchronized void install(ClassLoader loader) {
        if(installed)return;
        NativeAssistGesture.install(loader);
        try {
            Class<?> k=Class.forName(KEYGUARD,false,loader),s=Class.forName(STATUS,false,loader);
            Class<?> r=Class.forName(ROOT,false,loader),d=Class.forName(DOZE,false,loader);
            showing=field(k,"mShowing");occluded=field(k,"mOccluded");goingAway=field(k,"mKeyguardGoingAway");
            dozeAmount=field(s,"mDozeAmount");isDozing=field(s,"mIsDozing");
            Method state=k.getDeclaredMethod("notifyKeyguardState",boolean.class,boolean.class);
            Method away=k.getDeclaredMethod("notifyKeyguardGoingAway",boolean.class);
            Method amount=s.getDeclaredMethod("setDozeAmountInternal",float.class);
            Method dozing=d.getDeclaredMethod("updateDozing");
            Method attach=r.getDeclaredMethod("onAttachedToWindow");
            Method configuration=r.getDeclaredMethod("onConfigurationChanged",android.content.res.Configuration.class);
            main=new Handler(Looper.getMainLooper());
            XposedBridge.hookAllConstructors(k,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if(!p.hasThrowable()){keyguard=p.thisObject;request();}
                }
            });
            XposedBridge.hookAllConstructors(s,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if(!p.hasThrowable()){status=p.thisObject;request();}
                }
            });
            XC_MethodHook changed=new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) { request(); }
            };
            XposedBridge.hookMethod(state,changed);XposedBridge.hookMethod(away,changed);
            XposedBridge.hookMethod(dozing,changed);
            XposedBridge.hookMethod(amount,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    // Only crossing the doze boundary matters, not every doze frame.
                    boolean hidden=((Number)p.args[0]).floatValue()>0f;
                    if(hidden!=dozeHidden){dozeHidden=hidden;request();}
                }
            });
            XposedBridge.hookMethod(attach,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    if(p.hasThrowable())return;
                    ViewGroup root=(ViewGroup)p.thisObject;
                    if(root.getDisplay()==null || root.getDisplay().getDisplayId()!=Display.DEFAULT_DISPLAY)return;
                    try {
                        WeakReference<Session> previous=SESSIONS.get(root);
                        if(previous!=null && previous.get()!=null)return;
                        Session session=new Session(root);
                        SESSIONS.put(root,new WeakReference<>(session));
                        session.update();
                    } catch(Throwable error){warn(error);}
                }
            });
            XposedBridge.hookMethod(configuration,new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    WeakReference<Session> ref=SESSIONS.get(p.thisObject);
                    Session session=ref==null?null:ref.get();
                    if(session!=null){session.removeLayer();request();}
                }
            });
            installed=true;
        } catch(Throwable error){warn(error);}
    }

    private static synchronized void request() {
        if(main==null || queued)return;
        queued=true;
        main.post(()->{
            synchronized(ClassicAssistCorners.class){queued=false;}
            for(WeakReference<Session> ref:new ArrayList<>(SESSIONS.values())) {
                Session session=ref.get();if(session!=null)session.update();
            }
        });
    }

    // Fail closed until both native controllers are ready. Never draw in AOD or apps.
    static boolean eligible(boolean gestural,boolean interactive,int displayState,
            boolean locked,boolean covered,boolean leaving,boolean dozing,float amount) {
        return gestural && interactive && displayState==Display.STATE_ON && locked
                && !covered && !leaving && !dozing && amount==0f;
    }

    private static final class Session implements View.OnAttachStateChangeListener,
            View.OnLayoutChangeListener,DisplayManager.DisplayListener {
        final WeakReference<ViewGroup> root;
        final Context context;
        final DisplayManager displays;
        final PowerManager power;
        CornerOverlay layer;
        boolean closed,registered;
        final BroadcastReceiver receiver=new BroadcastReceiver() {
            @Override public void onReceive(Context c,Intent i){request();}
        };
        Session(ViewGroup view) {
            root=new WeakReference<>(view);context=view.getContext();
            displays=context.getSystemService(DisplayManager.class);power=context.getSystemService(PowerManager.class);
            try {
                IntentFilter filter=new IntentFilter(Intent.ACTION_SCREEN_ON);
                filter.addAction(Intent.ACTION_SCREEN_OFF);filter.addAction(Intent.ACTION_USER_PRESENT);
                context.registerReceiver(receiver,filter,null,main,Context.RECEIVER_NOT_EXPORTED);registered=true;
                displays.registerDisplayListener(this,main);
                view.addOnAttachStateChangeListener(this);view.addOnLayoutChangeListener(this);
            } catch(RuntimeException error){close();throw error;}
        }
        void update() {
            if(closed)return;
            ViewGroup view=root.get();
            if(view==null || !view.isAttachedToWindow()){close();return;}
            try {
                int mode=context.getResources().getIdentifier("config_navBarInteractionMode","integer","android");
                Display display=view.getDisplay();
                boolean visible=keyguard!=null && status!=null && mode!=0 && display!=null
                        && eligible(context.getResources().getInteger(mode)==2,power.isInteractive(),display.getState(),
                        showing.getBoolean(keyguard),occluded.getBoolean(keyguard),goingAway.getBoolean(keyguard),
                        isDozing.getBoolean(status),dozeAmount.getFloat(status));
                if(visible && view.getWidth()>0 && view.getHeight()>0) {
                    if(layer==null){
                        layer=new CornerOverlay(context,view);
                        view.getOverlay().add(layer);
                    }
                    layer.fit(view.getWidth(),view.getHeight());
                    layer.visible(true);
                } else if(layer!=null)layer.visible(false);
            } catch(Throwable error){removeLayer();warn(error);}
        }
        void removeLayer() {
            if(layer==null)return;
            layer.stop();
            ViewGroup view=root.get();if(view!=null)view.getOverlay().remove(layer);
            layer=null;
        }
        void close() {
            if(closed)return;closed=true;
            removeLayer();
            displays.unregisterDisplayListener(this);
            if(registered){context.unregisterReceiver(receiver);registered=false;}
            ViewGroup view=root.get();
            if(view!=null){view.removeOnAttachStateChangeListener(this);view.removeOnLayoutChangeListener(this);SESSIONS.remove(view);}
        }
        @Override public void onViewAttachedToWindow(View v){update();}
        @Override public void onViewDetachedFromWindow(View v){close();}
        @Override public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){update();}
        @Override public void onDisplayChanged(int id){if(id==Display.DEFAULT_DISPLAY)request();}
        @Override public void onDisplayAdded(int id){ }
        @Override public void onDisplayRemoved(int id){if(id==Display.DEFAULT_DISPLAY)request();}
    }

    private static Field field(Class<?> type,String name) throws NoSuchFieldException {
        Field f=type.getDeclaredField(name);f.setAccessible(true);return f;
    }
    private static void warn(Throwable error) {
        if(!warned){warned=true;Log.w("PixelSuite","Classic assistant corners unavailable; native lockscreen retained",error);}
    }
    private ClassicAssistCorners() { }
}
