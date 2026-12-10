"""Exercise the real Android 17 battery adapter with local lifecycle and hook probes.

Usage: python test/classic_battery.py <tools directory containing ecj.jar and jre/>
All fixtures and compiled output live in a temporary directory; no device is used.
"""
from pathlib import Path
import argparse
import subprocess
import tempfile

parser = argparse.ArgumentParser()
parser.add_argument('tools', type=Path)
args = parser.parse_args()
tools = args.tools.resolve()
project = Path(__file__).resolve().parent.parent / 'pixel-suite'
java = next((tools / 'jre').rglob('java.exe'))
view_package = 'com.android.systemui.statusbar.pipeline.shared.ui.view.'
collector = 'SingleBindableStatusBarComposeIconView$Companion$withDefaultBinding$1$1$1$1'

fixtures = {
    'dev.pixelsuite.status.StatusIconSizing': 'final class StatusIconSizing {static int pixels(android.view.View v){return 40;}}',
    'dev.pixelsuite.status.ClassicBatteryCompose': 'final class ClassicBatteryCompose {static void install(ClassLoader l){}static void batteryChanged(){}}',
    'android.util.Log': 'public class Log {public static int warnings;public static int w(String t,String m,Throwable e){warnings++;return 0;}}',
    'android.util.TypedValue': 'public class TypedValue {public static final int COMPLEX_UNIT_SP=2;}',
    'android.util.DisplayMetrics': 'public class DisplayMetrics {public float density=2;}',
    'android.net.Uri': 'public class Uri {}',
    'android.os.Bundle': 'public class Bundle {}',
    'android.os.Looper': '''public class Looper {static final Looper MAIN=new Looper();public static boolean worker;
        public static Looper getMainLooper(){return MAIN;}public static Looper myLooper(){return worker?null:MAIN;}}''',
    'android.os.Handler': '''public class Handler {static final java.util.ArrayDeque<Runnable> tasks=new java.util.ArrayDeque<>();
        public Handler(Looper l){}public boolean post(Runnable r){tasks.add(r);return true;}
        public void removeCallbacks(Runnable r){tasks.removeIf(item->item==r);}
        public static void drain(){int n=0;while(!tasks.isEmpty()){if(++n>500)throw new AssertionError("unbounded work");tasks.remove().run();}}
        public static int pending(){return tasks.size();}}''',
    'android.database.ContentObserver': '''public abstract class ContentObserver {
        public ContentObserver(android.os.Handler h){}public void onChange(boolean self){}}''',
    'android.content.BroadcastReceiver': 'public abstract class BroadcastReceiver {public abstract void onReceive(Context c,Intent i);}',
    'android.content.Intent': '''public class Intent {final String action;public Intent(String a){action=a;}
        public String getAction(){return action;}}''',
    'android.content.IntentFilter': 'public class IntentFilter {public IntentFilter(String a){}}',
    'android.content.ContentResolver': '''public class ContentResolver {public int percent,observedUser,requestedUser;
        public final java.util.List<android.database.ContentObserver> observers=new java.util.ArrayList<>();
        public void registerContentObserver(android.net.Uri u,boolean d,android.database.ContentObserver o){observers.add(o);}
        public void registerContentObserver(android.net.Uri u,boolean d,android.database.ContentObserver o,int user){observedUser=user;observers.add(o);}
        public void unregisterContentObserver(android.database.ContentObserver o){observers.remove(o);}
        public void change(){for(android.database.ContentObserver o:new java.util.ArrayList<>(observers))o.onChange(false);}}''',
    'android.content.Context': '''public class Context {public static final int RECEIVER_NOT_EXPORTED=4;
        public final ContentResolver resolver=new ContentResolver();public boolean failRegister;
        public final java.util.List<BroadcastReceiver> receivers=new java.util.ArrayList<>();
        public final android.content.res.Resources resources=new android.content.res.Resources();
        public android.content.res.Resources getResources(){return resources;}public ContentResolver getContentResolver(){return resolver;}
        public Intent registerReceiver(BroadcastReceiver r,IntentFilter f,int flags){if(failRegister)throw new IllegalStateException("receiver probe");receivers.add(r);return null;}
        public void unregisterReceiver(BroadcastReceiver r){receivers.remove(r);}
        public void userSwitch(){for(BroadcastReceiver r:new java.util.ArrayList<>(receivers))r.onReceive(this,new Intent("android.intent.action.USER_SWITCHED"));}}''',
    'android.content.res.Resources': '''public class Resources {public static class NotFoundException extends RuntimeException {}
        public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}
        public String getResourceEntryName(int id){if(id==1)return "statusIcons";if(id==2)return "keyguard_status_bar";throw new NotFoundException();}
        public int getIdentifier(String n,String t,String p){return 0;}public String getString(int id,Object...args){return "battery";}}''',
    'android.provider.Settings': '''public class Settings {public static class System {
        public static int getInt(android.content.ContentResolver c,String n,int d){return c.percent;}
        public static int getIntForUser(android.content.ContentResolver c,String n,int d,int user){c.requestedUser=user;return c.percent;}
        public static android.net.Uri getUriFor(String name){return new android.net.Uri();}}}''',
    'android.graphics.drawable.Drawable': '''public class Drawable {
        public int level,foreground,background,updates;public boolean charging,powerSave;}''',
    'android.view.Gravity': 'public class Gravity {public static final int START=0x800003,CENTER_VERTICAL=16;}',
    'android.view.ViewParent': 'public interface ViewParent {ViewParent getParent();}',
    'android.view.View': '''public class View implements ViewParent {
        public static final int NO_ID=-1,VISIBLE=0,INVISIBLE=4,GONE=8;
        public static final int IMPORTANT_FOR_ACCESSIBILITY_YES=1,IMPORTANT_FOR_ACCESSIBILITY_NO=2,IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS=4;
        public interface OnAttachStateChangeListener {void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
        public interface OnLayoutChangeListener {void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob);}
        public ViewParent parent;public boolean attached,focusable=true,touchFocusable=true,failAccessibility;
        public int id=-1,visibility=0,accessibility=1;public float alpha=1;public CharSequence description;
        public ViewGroup.LayoutParams params;public final android.content.Context context;
        public final java.util.List<OnAttachStateChangeListener> attachListeners=new java.util.ArrayList<>();
        public final java.util.List<OnLayoutChangeListener> layoutListeners=new java.util.ArrayList<>();
        public View(android.content.Context c){context=c;}public ViewParent getParent(){return parent;}
        public android.content.Context getContext(){return context;}public android.content.res.Resources getResources(){return context.getResources();}
        public int getId(){return id;}public boolean isAttachedToWindow(){return attached;}
        public void setLayoutParams(ViewGroup.LayoutParams p){params=p;}public ViewGroup.LayoutParams getLayoutParams(){return params;}
        public void setVisibility(int v){visibility=v;}public int getVisibility(){return visibility;}
        public void setImportantForAccessibility(int v){if(failAccessibility&&v==4){failAccessibility=false;throw new IllegalStateException("collapse probe");}accessibility=v;}
        public int getImportantForAccessibility(){return accessibility;}public boolean isFocusable(){return focusable;}
        public boolean isFocusableInTouchMode(){return touchFocusable;}public void setFocusable(boolean v){focusable=v;}
        public void setFocusableInTouchMode(boolean v){touchFocusable=v;}public void setAlpha(float a){alpha=a;}public float getAlpha(){return alpha;}
        public void setContentDescription(CharSequence s){description=s;}
        public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){attachListeners.add(l);}
        public void addOnLayoutChangeListener(OnLayoutChangeListener l){layoutListeners.add(l);}
        public void removeOnLayoutChangeListener(OnLayoutChangeListener l){layoutListeners.remove(l);}
        public boolean post(Runnable r){return new android.os.Handler(android.os.Looper.getMainLooper()).post(r);}
        public boolean removeCallbacks(Runnable r){new android.os.Handler(android.os.Looper.getMainLooper()).removeCallbacks(r);return true;}
        public void attach(){attached=true;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(attachListeners))l.onViewAttachedToWindow(this);}
        public void detach(){attached=false;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(attachListeners))l.onViewDetachedFromWindow(this);}
        public void layoutEvent(){for(OnLayoutChangeListener l:new java.util.ArrayList<>(layoutListeners))l.onLayoutChange(this,0,0,40,40,0,0,0,0);}}''',
    'android.view.ViewGroup': '''public class ViewGroup extends View {
        public static class LayoutParams {public static final int WRAP_CONTENT=-2;public int width,height;
            public LayoutParams(int w,int h){width=w;height=h;}}
        public final java.util.List<View> children=new java.util.ArrayList<>();public boolean failAdd;
        public ViewGroup(android.content.Context c){super(c);}public void addView(View v,LayoutParams p){
            if(failAdd)throw new IllegalStateException("addView probe");children.add(v);v.parent=this;v.params=p;}
        public void removeView(View v){children.remove(v);v.parent=null;}}''',
    'android.widget.FrameLayout': '''public class FrameLayout extends android.view.ViewGroup {
        public static class LayoutParams extends android.view.ViewGroup.LayoutParams {public int gravity,leftMargin,rightMargin,start,end;
            public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,int g){super(w,h);gravity=g;}
            public LayoutParams(LayoutParams p){super(p.width,p.height);gravity=p.gravity;leftMargin=p.leftMargin;rightMargin=p.rightMargin;start=p.start;end=p.end;}
            public void setMargins(int l,int t,int r,int b){leftMargin=l;rightMargin=r;}
            public void setMarginStart(int m){start=m;}public void setMarginEnd(int m){end=m;}}
        public FrameLayout(android.content.Context c){super(c);}}''',
    'android.widget.LinearLayout': '''public class LinearLayout extends android.view.ViewGroup {
        public static final int HORIZONTAL=0;public static class LayoutParams extends android.view.ViewGroup.LayoutParams {
            public int start;public LayoutParams(int w,int h){super(w,h);}public void setMarginStart(int v){start=v;}}
        public LinearLayout(android.content.Context c){super(c);}public void setOrientation(int v){}
        public void setGravity(int v){}public void setBaselineAligned(boolean v){}}''',
    'android.widget.ImageView': '''public class ImageView extends android.view.View {public enum ScaleType {FIT_XY}
        public android.graphics.drawable.Drawable drawable;public ImageView(android.content.Context c){super(c);}
        public void setScaleType(ScaleType t){}public void setImageDrawable(android.graphics.drawable.Drawable d){drawable=d;}}''',
    'android.widget.TextView': '''public class TextView extends android.view.View {public int color;public CharSequence text="";
        public TextView(android.content.Context c){super(c);}public void setSingleLine(boolean v){}public void setIncludeFontPadding(boolean v){}
        public void setTextSize(int u,float v){}public void setTextColor(int c){color=c;}public CharSequence getText(){return text;}
        public void setText(CharSequence s){text=s;}}''',
    'de.robv.android.xposed.XC_MethodHook': '''public abstract class XC_MethodHook {
        public static class MethodHookParam {public Object thisObject;public Object[] args;public boolean hasThrowable(){return false;}}
        protected void afterHookedMethod(MethodHookParam p)throws Throwable{}}''',
    'de.robv.android.xposed.XposedBridge': '''public class XposedBridge {
        public static final java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
        public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}
        public static void after(java.lang.reflect.Member m,Object owner,Object...args)throws Throwable{
            XC_MethodHook h=hooks.get(m);if(h==null)return;XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();
            p.thisObject=owner;p.args=args;h.afterHookedMethod(p);}}''',
    'kotlin.jvm.functions.Function0': 'public interface Function0 {Object invoke();}',
    'kotlin.coroutines.Continuation': 'public interface Continuation {}',
    'com.android.systemui.plugins.DarkIconDispatcher': '''public class DarkIconDispatcher {public static boolean inside=true;
        public static int getTint(java.util.Collection<?> a,android.view.View v,int color){return inside?color:0xffffffff;}}''',
    'com.android.systemui.statusbar.phone.PhoneStatusBarView': '''public class PhoneStatusBarView extends android.widget.FrameLayout {
        public PhoneStatusBarView(android.content.Context c){super(c);}}''',
    'com.android.systemui.statusbar.phone.KeyguardStatusBarView': '''public class KeyguardStatusBarView extends android.widget.FrameLayout {
        public KeyguardStatusBarView(android.content.Context c){super(c);}}''',
    'com.android.systemui.qs.Header': '''public class Header extends android.widget.FrameLayout {
        public Header(android.content.Context c){super(c);}}''',
    view_package + 'ModernStatusBarView': '''public class ModernStatusBarView extends android.widget.FrameLayout {
        public String slot;public int iconVisibleState=2,visibilityCalls,colorCalls,darkCalls;
        public ModernStatusBarView(android.content.Context c){super(c);}public int getVisibleState(){return iconVisibleState;}
        public void setVisibleState(int s,boolean a){iconVisibleState=s;visibilityCalls++;}
        public void setStaticDrawableColor(int f,int b){colorCalls++;}
        public void onDarkChangedWithContrast(java.util.ArrayList<?> a,int f,int b){darkCalls++;}}''',
    view_package + 'SingleBindableStatusBarComposeIconView': '''public class SingleBindableStatusBarComposeIconView extends ModernStatusBarView {
        public android.view.View composeView,dotView;public int inits;
        public SingleBindableStatusBarComposeIconView(android.content.Context c){super(c);composeView=new android.view.View(c);
            android.widget.FrameLayout.LayoutParams p=new android.widget.FrameLayout.LayoutParams(64,40);p.start=3;p.end=5;
            addView(composeView,p);}
        public final void initView(String s,kotlin.jvm.functions.Function0 f){slot=s;inits++;dotView=new android.view.View(context);
            addView(dotView,new android.widget.FrameLayout.LayoutParams(48,48));}}''',
    view_package + collector: '''public class COLLECTOR {
        public Object $shouldBeVisibleLatestVal;public Object emit(Object value,kotlin.coroutines.Continuation c){
            SingleBindableStatusBarComposeIconView view=(SingleBindableStatusBarComposeIconView)$shouldBeVisibleLatestVal;
            int state=(Integer)value;view.composeView.setVisibility(state==0?0:4);view.dotView.setVisibility(state==0?8:state==1?0:4);return null;}}'''.replace('COLLECTOR', collector),
    'com.android.systemui.statusbar.policy.BatteryControllerImpl': '''public class BatteryControllerImpl {
        public int mLevel,receives;public boolean mCharging,mPowerSave,mStateUnknown,mHasReceivedBattery;
        public BatteryControllerImpl(){}public void onReceive(android.content.Context c,android.content.Intent i){receives++;}
        public void fireBatteryLevelChanged(){}public void firePowerSaveChanged(){}public void fireBatteryUnknownStateChanged(){}
        public void dispatchDemoCommand(android.os.Bundle b,String s){}public void addCallback(Object o){}
        public void updatePowerSave(){}public void onDemoModeFinished(){}}''',
    'dev.pixelsuite.status.StatusIconAssets': '''public final class StatusIconAssets {
        public static boolean failBattery,failUpdate;
        public static android.graphics.drawable.Drawable battery(android.content.Context c,int color){return failBattery?null:new android.graphics.drawable.Drawable();}
        public static void setBattery(android.graphics.drawable.Drawable d,int l,boolean c,boolean p,int f,int b){
            if(failUpdate)throw new IllegalStateException("asset update probe");
            d.level=l;d.charging=c;d.powerSave=p;d.foreground=f;d.background=b;d.updates++;}}''',
}

fixtures['dev.pixelsuite.status.StatusPercentText'] = 'final class StatusPercentText {static android.widget.TextView create(android.content.Context c){return new android.widget.TextView(c);}static void apply(android.widget.TextView t){t.setTextSize(0,18);}}'

harness = r'''
package dev.pixelsuite.status;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.android.systemui.statusbar.pipeline.shared.ui.view.*;
import com.android.systemui.statusbar.phone.*;
import com.android.systemui.statusbar.policy.BatteryControllerImpl;
import com.android.systemui.plugins.DarkIconDispatcher;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.*;
import java.util.*;

public final class ClassicBatteryTest {
    static int checks;
    static final Class<?>[] NONE=new Class<?>[0];
    static void check(boolean ok,String reason){checks++;if(!ok)throw new AssertionError(reason);}
    static void call(Object owner,Class<?> type,String name,Class<?>[] types,Object...args)throws Throwable{
        Method method=type.getDeclaredMethod(name,types);method.setAccessible(true);method.invoke(owner,args);
        XposedBridge.after(method,owner,args);
    }
    static void event(BatteryControllerImpl b,String name)throws Throwable{call(b,BatteryControllerImpl.class,name,NONE);Handler.drain();}
    static SingleBindableStatusBarComposeIconView make(Context c,String slot)throws Throwable{
        SingleBindableStatusBarComposeIconView v=new SingleBindableStatusBarComposeIconView(c);
        call(v,v.getClass(),"initView",new Class<?>[]{String.class,kotlin.jvm.functions.Function0.class},slot,null);return v;
    }
    static void attach(FrameLayout parent,SingleBindableStatusBarComposeIconView v){
        parent.addView(v,new FrameLayout.LayoutParams(-2,-2));v.attach();Handler.drain();
    }
    static void state(SingleBindableStatusBarComposeIconView v,int state,boolean emit)throws Throwable{
        call(v,ModernStatusBarView.class,"setVisibleState",new Class<?>[]{int.class,boolean.class},state,false);
        if(emit)emit(v,state);
    }
    static void emit(SingleBindableStatusBarComposeIconView v,int state)throws Throwable{
        SingleBindableStatusBarComposeIconView$Companion$withDefaultBinding$1$1$1$1 emitter=
            new SingleBindableStatusBarComposeIconView$Companion$withDefaultBinding$1$1$1$1();
        emitter.$shouldBeVisibleLatestVal=v;
        call(emitter,emitter.getClass(),"emit",new Class<?>[]{Object.class,kotlin.coroutines.Continuation.class},state,null);
    }
    static LinearLayout row(SingleBindableStatusBarComposeIconView v){
        for(View child:v.children)if(child instanceof LinearLayout)return (LinearLayout)child;return null;
    }
    static ImageView image(SingleBindableStatusBarComposeIconView v){return (ImageView)row(v).children.get(0);}
    static TextView percent(SingleBindableStatusBarComposeIconView v){return (TextView)row(v).children.get(1);}
    public static void main(String[] args)throws Throwable{
        Locale.setDefault(Locale.US);
        ClassicBattery.install(ClassicBatteryTest.class.getClassLoader());
        int hooks=XposedBridge.hooks.size();ClassicBattery.install(ClassicBatteryTest.class.getClassLoader());
        check(hooks>=14&&XposedBridge.hooks.size()==hooks,"install is idempotent and resolves actual event hooks");
        BatteryControllerImpl b=new BatteryControllerImpl();
        XposedBridge.after(BatteryControllerImpl.class.getConstructor(),b);Handler.drain();
        Context c=new Context();SingleBindableStatusBarComposeIconView v=make(c,"battery");
        ViewGroup.LayoutParams original=v.composeView.getLayoutParams();
        check(v.inits==1&&row(v)==null&&v.composeView.params==original,"detached init leaves native hierarchy intact");
        state(v,0,true);attach(new PhoneStatusBarView(c),v);
        check(v.composeView.params==original&&row(v).visibility==View.GONE,"no fake empty battery before first broadcast");
        b.mLevel=57;b.mHasReceivedBattery=true;
        call(b,b.getClass(),"onReceive",new Class<?>[]{Context.class,Intent.class},c,new Intent("android.intent.action.BATTERY_CHANGED"));Handler.drain();
        check(b.receives==1&&image(v).drawable.level==57,"existing broadcast executes and supplies controller state");
        check(row(v).visibility==View.VISIBLE&&v.composeView.params.width==0&&v.composeView.params.height==0,"classic icon replaces native pixels");
        check(v.composeView.parent==v&&v.dotView.parent==v&&v.children.size()==3,"Compose and native dot remain attached");
        check(v.composeView.accessibility==4&&!v.composeView.focusable&&!v.composeView.touchFocusable,"native zero-size content is inaccessible");
        FrameLayout.LayoutParams zero=(FrameLayout.LayoutParams)v.composeView.params;
        check(zero.start==0&&zero.end==0&&image(v).params.width==24&&image(v).params.height==40,"12x20dp icon and no residual Compose margins");
        check(percent(v).visibility==View.GONE,"percentage follows disabled setting");
        c.resolver.percent=1;c.resolver.change();
        check(percent(v).visibility==View.VISIBLE&&percent(v).getText().toString().equals("57%"),"external percentage updates without battery event");
        check(c.resolver.observedUser==-1&&c.resolver.requestedUser==-2,"observe all users and read current user setting");
        c.resolver.percent=0;c.userSwitch();check(percent(v).visibility==View.GONE,"user switch refreshes setting");
        b.mCharging=true;event(b,"fireBatteryLevelChanged");
        check(image(v).drawable.charging,"charging dispatch updates extracted drawable");
        b.mPowerSave=true;event(b,"firePowerSaveChanged");check(image(v).drawable.powerSave,"power saver dispatch updates drawable");
        b.mLevel=150;event(b,"fireBatteryLevelChanged");check(image(v).drawable.level==100,"level is clamped");
        b.mLevel=58;Looper.worker=true;
        call(b,b.getClass(),"fireBatteryLevelChanged",NONE);
        check(image(v).drawable.level==100&&Handler.pending()==1,"background callback queues one main update");
        b.mLevel=59;call(b,b.getClass(),"fireBatteryLevelChanged",NONE);
        check(Handler.pending()==1,"callback burst is coalesced");Looper.worker=false;Handler.drain();
        check(image(v).drawable.level==59&&Handler.pending()==0,"latest state is delivered with no recurring work");
        state(v,1,false);check(row(v).visibility==View.INVISIBLE,"hide immediately for native dot request");
        emit(v,1);check(v.dotView.visibility==View.VISIBLE&&row(v).visibility==View.INVISIBLE,"original dot remains visible");
        state(v,0,false);check(row(v).visibility==View.INVISIBLE,"wait for async native Compose transition");
        emit(v,0);check(row(v).visibility==View.VISIBLE&&v.dotView.visibility==View.GONE,"collector event restores icon");
        state(v,2,true);check(row(v).visibility==View.INVISIBLE&&v.dotView.visibility==View.INVISIBLE,"native hidden state is retained");
        state(v,0,true);
        call(v,ModernStatusBarView.class,"setStaticDrawableColor",new Class<?>[]{int.class,int.class},0xff123456,0xffabcdef);
        check(v.colorCalls==1&&image(v).drawable.foreground==0xff123456&&image(v).drawable.background==0x4d123456,"native tint runs; Q frame uses translucent foreground");
        call(v,ModernStatusBarView.class,"onDarkChangedWithContrast",new Class<?>[]{ArrayList.class,int.class,int.class},new ArrayList<>(),0xff101010,0xffffffff);
        check(v.darkCalls==1&&image(v).drawable.foreground==0xff101010,"dark tint uses dispatcher region result");
        DarkIconDispatcher.inside=false;v.layoutEvent();
        check(image(v).drawable.foreground==0xffffffff,"region tint is recomputed after attached layout");
        b.mStateUnknown=true;event(b,"fireBatteryUnknownStateChanged");
        check(v.composeView.params==original&&v.composeView.accessibility==1&&v.composeView.focusable&&v.composeView.touchFocusable,"unknown state restores original params and accessibility");
        check(row(v).visibility==View.GONE&&v.composeView.visibility==View.VISIBLE,"unknown state delegates pixels to native Compose");
        b.mStateUnknown=false;event(b,"fireBatteryUnknownStateChanged");check(row(v).visibility==View.VISIBLE,"known state resumes original Q asset");
        LinearLayout oldRow=row(v);ImageView oldImage=image(v);v.detach();
        check(row(v)==null&&oldImage.drawable==null&&oldRow.parent==null&&v.composeView.params==original,"detach removes row, drawable callback and restores Compose");
        check(c.resolver.observers.isEmpty()&&c.receivers.isEmpty()&&v.layoutListeners.isEmpty(),"detach releases settings and layout observers");
        v.attach();Handler.drain();check(row(v)!=null&&row(v)!=oldRow&&c.resolver.observers.size()==1,"reattach creates exactly one clean row and observer");
        v.detach();((FrameLayout)v.parent).removeView(v);attach(new KeyguardStatusBarView(c),v);
        check(row(v)==null&&v.composeView.params==original,"reattach rechecks scope and leaves keyguard native");v.detach();
        for(int scope=0;scope<4;scope++){
            Context other=new Context();FrameLayout root=scope==0?new KeyguardStatusBarView(other):scope==1?new com.android.systemui.qs.Header(other):new FrameLayout(other);
            FrameLayout icons=new FrameLayout(other);icons.id=1;root.addView(icons,new FrameLayout.LayoutParams(-2,-2));
            SingleBindableStatusBarComposeIconView candidate=make(other,scope==3?"wifi":"battery");
            attach(icons,candidate);state(candidate,0,true);
            check((row(candidate)!=null)==(scope==2),"full ancestry excludes QS/keyguard and non-battery slots, allows statusIcons");candidate.detach();
        }
        Context outside=new Context();SingleBindableStatusBarComposeIconView chip=make(outside,"battery");
        attach(new FrameLayout(outside),chip);check(row(chip)==null,"unrelated battery event chip parent is excluded");chip.detach();
        for(int failure=0;failure<5;failure++){
            Context badContext=new Context();SingleBindableStatusBarComposeIconView bad=make(badContext,"battery");
            ViewGroup.LayoutParams prior=bad.composeView.params;state(bad,0,true);
            StatusIconAssets.failBattery=failure==0;StatusIconAssets.failUpdate=failure==1;
            badContext.failRegister=failure==2;bad.composeView.failAccessibility=failure==3;bad.failAdd=failure==4;
            attach(new PhoneStatusBarView(badContext),bad);
            check(row(bad)==null&&bad.composeView.params==prior&&bad.composeView.accessibility==1,"partial attachment restores native battery for failure "+failure);
            check(badContext.receivers.isEmpty()&&badContext.resolver.observers.isEmpty(),"partial attachment releases observers");
            StatusIconAssets.failBattery=false;StatusIconAssets.failUpdate=false;bad.failAdd=false;badContext.failRegister=false;
            event(b,"fireBatteryLevelChanged");check(row(bad)==null,"failed attachment does not repeatedly retry");
            bad.detach();bad.attach();Handler.drain();check(row(bad)!=null,"reattach can recover after transient failure");bad.detach();
        }
        Context runtimeContext=new Context();SingleBindableStatusBarComposeIconView runtime=make(runtimeContext,"battery");
        ViewGroup.LayoutParams runtimeOriginal=runtime.composeView.params;state(runtime,0,true);attach(new PhoneStatusBarView(runtimeContext),runtime);
        StatusIconAssets.failUpdate=true;b.mLevel=60;event(b,"fireBatteryLevelChanged");
        check(row(runtime)==null&&runtime.composeView.params==runtimeOriginal&&runtime.composeView.visibility==View.VISIBLE,"later asset failure also restores native rendering");
        check(runtimeContext.resolver.observers.isEmpty()&&runtimeContext.receivers.isEmpty(),"later failure releases attachment observers");
        StatusIconAssets.failUpdate=false;runtime.detach();
        check(android.util.Log.warnings==1,"adapter failures log once");
        Field mapField=ClassicBattery.class.getDeclaredField("SESSIONS");mapField.setAccessible(true);
        for(Object value:((Map<?,?>)mapField.get(null)).values())check(value instanceof java.lang.ref.WeakReference,"weak-map values cannot retain view keys through child rows");
        Handler.drain();check(Handler.pending()==0,"no poll, timer, or outstanding refresh after cleanup");
        System.out.println("PASS "+checks+" battery checks: hook dispatch, state, tint, scope, percentage, failures, lifecycle and weak ownership");
    }
}
'''

with tempfile.TemporaryDirectory(prefix='classic-battery-') as temp:
    root = Path(temp)
    sources = []
    for name, body in fixtures.items():
        path = root / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package ' + name.rsplit('.', 1)[0] + ';\n' + body, encoding='utf-8')
        sources.append(path)
    harness_path = root / 'dev/pixelsuite/status/ClassicBatteryTest.java'
    harness_path.write_text(harness, encoding='utf-8')
    production = project / 'src/dev/pixelsuite/status/ClassicBattery.java'
    subprocess.run([java, '-jar', tools / 'ecj.jar', '-8', '-proc:none', '-nowarn', '-d', root,
                    *sources, production, harness_path], check=True)
    subprocess.run([java, '-cp', root, 'dev.pixelsuite.status.ClassicBatteryTest'], check=True)
    # Also compile against the real public Android SDK and repository Xposed signatures.
    sdk = tools / 'platform-35/android.jar'
    if sdk.exists():
        sdk_output = root / 'sdk-check'
        sdk_output.mkdir()
        helper = sdk_output / 'StatusIconAssets.java'
        helper.write_text('''package dev.pixelsuite.status;
final class StatusIconAssets {
    static android.graphics.drawable.Drawable battery(android.content.Context c,int color){return null;}
    static void setBattery(android.graphics.drawable.Drawable d,int level,boolean charging,boolean save,int fg,int bg){}
}
''', encoding='utf-8')
        xposed = project / 'compile-only/de/robv/android/xposed'
        subprocess.run([java, '-jar', tools / 'ecj.jar', '-8', '-proc:none', '-nowarn', '-cp', sdk,
                        '-d', sdk_output, production, project / 'src/dev/pixelsuite/status/ClassicBatteryCompose.java',
                        project / 'src/dev/pixelsuite/status/StatusIconSizing.java',
                        project / 'src/dev/pixelsuite/status/StatusPercentText.java',
                        helper, xposed / 'XC_MethodHook.java',
                        xposed / 'XposedBridge.java'], check=True)
        print('PASS real Android SDK / Xposed compile with the agreed asset helper signatures')
