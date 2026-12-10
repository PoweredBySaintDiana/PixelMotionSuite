"""Local hook/lifecycle probes for the main Android 17 Compose battery entry.

Usage: python test/classic_battery_compose.py <ecj / jre tools directory>
Runs the bindable battery checks first, then compiles both production adapters
against a small observable Compose boundary. Does not install or contact a device.
"""
from pathlib import Path
import runpy
import subprocess
import tempfile

base = runpy.run_path(str(Path(__file__).with_name('classic_battery.py')))
fixtures = dict(base['fixtures'])
fixtures.pop('dev.pixelsuite.status.ClassicBatteryCompose')
java, tools, project = (base[name] for name in ('java', 'tools', 'project'))

fixtures['android.util.Log'] = '''public class Log {public static int warnings,infos;
    public static int w(String t,String m,Throwable e){warnings++;return 0;}
    public static int i(String t,String m){infos++;return 0;}}'''
fixtures['android.graphics.Canvas'] = 'public class Canvas {}'
fixtures['android.graphics.Rect'] = '''public class Rect {public int left,top,right,bottom;
    public void set(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}}'''
fixtures['android.view.View'] = fixtures['android.view.View'].replace(
    'public View(android.content.Context c)', '''public int x=120,y=10,width=32,height=40;
    public static class MeasureSpec {public static final int UNSPECIFIED=0,EXACTLY=1073741824;
        public static int getMode(int s){return s&0xc0000000;}public static int getSize(int s){return s&0x3fffffff;}}
    public void getLocationOnScreen(int[] out){out[0]=x;out[1]=y;}
    public int getWidth(){return width;}public int getHeight(){return height;}
    protected void onAttachedToWindow(){}protected void onDetachedFromWindow(){}
    protected void onMeasure(int w,int h){}protected void dispatchDraw(android.graphics.Canvas c){}
    public void measure(int w,int h){onMeasure(w,h);}public void draw(){dispatchDraw(new android.graphics.Canvas());}
    public View(android.content.Context c)''').replace(
    'public void attach(){attached=true;', 'public void attach(){attached=true;onAttachedToWindow();').replace(
    'public void detach(){attached=false;', 'public void detach(){attached=false;onDetachedFromWindow();')
fixtures['android.widget.ImageView'] = fixtures['android.widget.ImageView'].replace(
    'public void setScaleType', 'public android.graphics.drawable.Drawable getDrawable(){return drawable;}public void setScaleType')
fixtures['de.robv.android.xposed.XC_MethodHook'] = '''public abstract class XC_MethodHook {
    public static class MethodHookParam {public Object thisObject;public Object[] args;public Object result;
        public boolean early;public Throwable error;final java.util.Map<String,Object> extra=new java.util.HashMap<>();
        public void setObjectExtra(String k,Object v){extra.put(k,v);}public Object getObjectExtra(String k){return extra.get(k);}
        public boolean hasThrowable(){return error!=null;}public void setResult(Object v){early=true;result=v;}}
    protected void beforeHookedMethod(MethodHookParam p)throws Throwable{}
    protected void afterHookedMethod(MethodHookParam p)throws Throwable{}}'''
fixtures['de.robv.android.xposed.XposedBridge'] = '''public class XposedBridge {
    public static final java.util.Map<java.lang.reflect.Member,XC_MethodHook> hooks=new java.util.HashMap<>();
    public static final java.util.Set<java.lang.reflect.Member> deoptimized=new java.util.HashSet<>();
    public static void hookMethod(java.lang.reflect.Member m,XC_MethodHook h){hooks.put(m,h);}
    public static boolean deoptimizeMethod(java.lang.reflect.Member m){deoptimized.add(m);return true;}
    public static Object invokeOriginalMethod(java.lang.reflect.Member m,Object owner,Object[] args)throws Throwable {
        try {return ((java.lang.reflect.Method)m).invoke(owner,args);}catch(java.lang.reflect.InvocationTargetException e){throw e.getCause();}}
    public static Object call(java.lang.reflect.Method m,Object owner,Object...args)throws Throwable{
        XC_MethodHook h=hooks.get(m);XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=owner;p.args=args;
        try {if(h!=null)h.beforeHookedMethod(p);if(!p.early)p.result=invokeOriginalMethod(m,owner,args);}
        catch(Throwable e){p.error=e;}finally{if(h!=null)h.afterHookedMethod(p);}
        if(p.error!=null)throw p.error;return p.result;}
    public static Object call(Class<?> type,String name,Object owner,Object...args)throws Throwable{
        for(java.lang.reflect.Method m:type.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length)return call(m,owner,args);
        throw new NoSuchMethodException(name);}
    public static void after(java.lang.reflect.Member m,Object owner,Object...args)throws Throwable{
        XC_MethodHook h=hooks.get(m);if(h!=null){XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();p.thisObject=owner;p.args=args;h.afterHookedMethod(p);}}}'''
fixtures.update({
    'kotlin.jvm.functions.Function1': 'public interface Function1 {Object invoke(Object arg);}',
    'kotlin.Unit': 'public final class Unit {public static final Unit INSTANCE=new Unit();}',
    'androidx.compose.ui.Modifier': 'public class Modifier {}',
    'androidx.compose.runtime.CompositionLocal': 'public class CompositionLocal {}',
    'androidx.compose.runtime.State': 'public interface State {Object getValue();}',
    'androidx.compose.runtime.MutableState': 'public interface MutableState extends State {void setValue(Object value);}',
    'androidx.compose.runtime.SnapshotStateKt': '''public class SnapshotStateKt {
        public static final class Cell implements MutableState {Object value;public int reads,writes;
            Cell(Object value){this.value=value;}public Object getValue(){reads++;return value;}public void setValue(Object v){value=v;writes++;}}
        public static Cell mutableStateOf$default(Object value){return new Cell(value);}}''',
    'androidx.compose.runtime.Composer': '''public interface Composer {void startReplaceGroup(int key);void endReplaceGroup();
        Object rememberedValue();void updateRememberedValue(Object value);Object consume(CompositionLocal local);}''',
    'androidx.compose.runtime.ProbeComposer': '''public class ProbeComposer implements Composer {
        public final android.content.Context context=new android.content.Context();public Object memory;
        public android.view.View localView=new android.view.View(context);
        public android.view.View view;public Object factory,update,modifier;public int depth,starts,ends,interop,updates,nativeLayouts;
        public boolean throwInterop,skipStableUpdate;public int estimates;
        public void startReplaceGroup(int key){depth++;starts++;}public void endReplaceGroup(){depth--;ends++;}
        public Object rememberedValue(){return memory;}public void updateRememberedValue(Object v){memory=v;}
        public Object consume(CompositionLocal l){return l==androidx.compose.ui.platform.AndroidCompositionLocals_androidKt.LocalView?localView:context;}}''',
    'androidx.compose.ui.platform.AndroidCompositionLocals_androidKt': '''public class AndroidCompositionLocals_androidKt {
        public static final androidx.compose.runtime.CompositionLocal LocalContext=new androidx.compose.runtime.CompositionLocal();
        public static final androidx.compose.runtime.CompositionLocal LocalView=new androidx.compose.runtime.CompositionLocal();}''',
    'androidx.compose.ui.viewinterop.AndroidView_androidKt': '''public class AndroidView_androidKt {
        public static void AndroidView(kotlin.jvm.functions.Function1 factory,androidx.compose.ui.Modifier modifier,
            kotlin.jvm.functions.Function1 update,androidx.compose.runtime.Composer composer,int flags,int defaults){
            androidx.compose.runtime.ProbeComposer p=(androidx.compose.runtime.ProbeComposer)composer;
            if(p.throwInterop)throw new IllegalStateException("interop probe");
            p.interop++;p.modifier=modifier;
            if(p.view==null){p.view=(android.view.View)factory.invoke(p.context);p.view.attach();}
            if(!p.skipStableUpdate||p.update!=update){update.invoke(p.view);p.updates++;}
            p.factory=factory;p.update=update;}}''',
    'com.android.systemui.statusbar.phone.domain.interactor.IsAreaDark': '''public interface IsAreaDark {
        boolean isDarkTheme(android.graphics.Rect bounds);}''',
    'com.android.systemui.statusbar.pipeline.battery.shared.ui.BatteryGlyph': 'public interface BatteryGlyph {}',
    'com.android.systemui.statusbar.pipeline.battery.shared.ui.Bolt': 'public class Bolt implements BatteryGlyph {}',
    'com.android.systemui.statusbar.pipeline.battery.shared.ui.Plus': 'public class Plus implements BatteryGlyph {}',
    'com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel': '''public class BatteryViewModel {
        public interface Factory {BatteryViewModel create();}
        public Object level=50;public boolean percent=true,throwLevel;public String description="Battery 50 percent";
        public int colorsReads,levelReads,glyphReads;public kotlin.jvm.functions.Function0 nested;
        public com.android.systemui.statusbar.pipeline.battery.shared.ui.BatteryGlyph attribution;
        public final kotlin.jvm.functions.Function0 levelFn=()->{levelReads++;if(throwLevel)throw new IllegalStateException("snapshot probe");return level;};
        public final kotlin.jvm.functions.Function0 fullFn=()->false;
        public final kotlin.jvm.functions.Function0 glyphFn=()->{glyphReads++;return percent?java.util.Arrays.asList(5,0):java.util.Collections.emptyList();};
        public final kotlin.jvm.functions.Function0 colorsFn=()->{colorsReads++;return new Object();};}''',
    'com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt': '''public class UnifiedBatteryKt {
        public static void UnifiedBattery(com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel model,
            kotlin.jvm.functions.Function0 dark,androidx.compose.ui.Modifier modifier,androidx.compose.runtime.Composer composer,int flags)throws Throwable {
            if(model.nested!=null)model.nested.invoke();
            de.robv.android.xposed.XposedBridge.call(UnifiedBatteryKt.class,"BatteryLayout",null,model.attribution,
                model.levelFn,model.fullFn,model.glyphFn,model.colorsFn,modifier,model.description,composer,0);}
        public static void BatteryLayout(com.android.systemui.statusbar.pipeline.battery.shared.ui.BatteryGlyph glyph,
            kotlin.jvm.functions.Function0 level,kotlin.jvm.functions.Function0 full,kotlin.jvm.functions.Function0 glyphs,kotlin.jvm.functions.Function0 colors,
            androidx.compose.ui.Modifier modifier,String desc,androidx.compose.runtime.Composer composer,int flags){
            ((androidx.compose.runtime.ProbeComposer)composer).nativeLayouts++;}}
''',
    'com.android.systemui.statusbar.pipeline.shared.ui.composable.StatusBarRootKt$$ExternalSyntheticLambda6': '''public class StatusBarRootKt$$ExternalSyntheticLambda6 {
        public com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel model;
        public kotlin.jvm.functions.Function0 dark;public androidx.compose.ui.Modifier modifier;
        public Object invoke(Object composer,Object flags)throws Throwable{
            return de.robv.android.xposed.XposedBridge.call(com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt.class,
                "UnifiedBattery",null,model,dark,modifier,composer,flags);}}''',
    'com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt$$ExternalSyntheticLambda5': '''public class UnifiedBatteryKt$$ExternalSyntheticLambda5 {
        public Object invoke(Object a,Object b){return null;}}''',
    'com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt$$ExternalSyntheticLambda7': '''public class UnifiedBatteryKt$$ExternalSyntheticLambda7 {
        public Object invoke(Object a,Object b){return null;}}''',
    'com.android.systemui.statusbar.pipeline.battery.data.repository.BatteryRepositoryImpl$batteryState$1': '''public class BatteryRepositoryImpl$batteryState$1 {
        public Object invokeSuspend(Object a){return null;}}''',
    'androidx.compose.ui.graphics.ColorKt': '''public class ColorKt {
        public static int toArgb_8_81llA(long value){return (int)(value>>>32);}}''',
    'com.android.systemui.shade.ShadeHeaderController$$ExternalSyntheticLambda2': '''public class ShadeHeaderController$$ExternalSyntheticLambda2 implements kotlin.jvm.functions.Function0 {
        public boolean dark;public Object invoke(){return (com.android.systemui.statusbar.phone.domain.interactor.IsAreaDark)(bounds->dark);}}''',
    'com.android.systemui.shade.ShadeHeaderController$$ExternalSyntheticLambda0': '''public class ShadeHeaderController$$ExternalSyntheticLambda0 {
        public Object invoke(Object a,Object b){return null;}}''',
    'com.android.systemui.statusbar.pipeline.battery.ui.composable.BatteryWithEstimateKt': '''public class BatteryWithEstimateKt {
        public static void BatteryWithEstimate_FU0evQE(com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel.Factory factory,
                kotlin.jvm.functions.Function0 dark,long color,boolean estimate,androidx.compose.ui.Modifier modifier,boolean ignored,
                androidx.compose.runtime.Composer composer,int flags)throws Throwable {
            de.robv.android.xposed.XposedBridge.call(UnifiedBatteryKt.class,"UnifiedBattery",null,factory.create(),dark,modifier,composer,0);
            if(estimate)((androidx.compose.runtime.ProbeComposer)composer).estimates++;
        }}''',
    'com.android.systemui.statusbar.pipeline.battery.ui.composable.BatteryWithEstimateKt$$ExternalSyntheticLambda1': '''public class BatteryWithEstimateKt$$ExternalSyntheticLambda1 {
        public Object invoke(Object a,Object b){return null;}}''',
    'com.android.systemui.statusbar.pipeline.battery.ui.binder.UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0': '''public class UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0 {
        public final int $r8$classId;
        public com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel model;
        public kotlin.jvm.functions.Function0 dark;public androidx.compose.ui.Modifier modifier;
        public UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0(int id){$r8$classId=id;}
        public Object invoke(Object composer,Object flags)throws Throwable {
            if($r8$classId==0){
                UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0 child=new UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0(1);
                child.model=model;child.dark=dark;child.modifier=modifier;
                return de.robv.android.xposed.XposedBridge.call(child.getClass(),"invoke",child,composer,flags);
            }
            return de.robv.android.xposed.XposedBridge.call(com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt.class,
                "UnifiedBattery",null,model,dark,modifier,composer,flags);
        }}''',
})

harness = r'''
package dev.pixelsuite.status;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.Drawable;
import androidx.compose.runtime.*;
import androidx.compose.ui.Modifier;
import com.android.systemui.statusbar.pipeline.shared.ui.composable.StatusBarRootKt$$ExternalSyntheticLambda6;
import com.android.systemui.statusbar.pipeline.battery.ui.composable.UnifiedBatteryKt;
import com.android.systemui.statusbar.pipeline.battery.ui.composable.BatteryWithEstimateKt;
import com.android.systemui.statusbar.pipeline.battery.ui.binder.UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0;
import com.android.systemui.statusbar.pipeline.battery.ui.viewmodel.BatteryViewModel;
import com.android.systemui.statusbar.pipeline.battery.shared.ui.*;
import com.android.systemui.statusbar.phone.domain.interactor.IsAreaDark;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.*;
import java.util.*;

public class ClassicBatteryComposeTest {
    static int checks;
    static void check(boolean ok,String reason){checks++;if(!ok)throw new AssertionError(reason);}
    public static class Dark implements IsAreaDark {public boolean dark=true,fail;public int left,right;
        public boolean isDarkTheme(android.graphics.Rect r){left=r.left;right=r.right;if(fail)throw new IllegalStateException("dark provider probe");return dark;}}
    static class Fixture {
        final ProbeComposer composer=new ProbeComposer();final BatteryViewModel model=new BatteryViewModel();
        final Dark area=new Dark();final Modifier modifier=new Modifier();
        final kotlin.jvm.functions.Function0 dark=()->area;
        final StatusBarRootKt$$ExternalSyntheticLambda6 root=new StatusBarRootKt$$ExternalSyntheticLambda6();
        Fixture(){root.model=model;root.dark=dark;root.modifier=modifier;}
        void home()throws Throwable{XposedBridge.call(root.getClass(),"invoke",root,composer,0);}
        void recompose()throws Throwable{XposedBridge.call(UnifiedBatteryKt.class,"UnifiedBattery",null,model,dark,modifier,composer,0);}
        LinearLayout row(){return (LinearLayout)composer.view;}
        ImageView image(){return (ImageView)row().children.get(0);}
        TextView percent(){return (TextView)row().children.get(1);}
        void close(){if(composer.view!=null)composer.view.detach();}
    }
    static class Header extends Fixture {
        final com.android.systemui.shade.ShadeHeaderController$$ExternalSyntheticLambda2 headerDark=
            new com.android.systemui.shade.ShadeHeaderController$$ExternalSyntheticLambda2();
        final BatteryViewModel.Factory factory=()->model;
        void header(int color,boolean estimate)throws Throwable {
            XposedBridge.call(BatteryWithEstimateKt.class,"BatteryWithEstimate-FU0evQE",null,
                factory,headerDark,((long)color)<<32,estimate,modifier,false,composer,0);
        }
        void unrelatedEstimate()throws Throwable {
            XposedBridge.call(BatteryWithEstimateKt.class,"BatteryWithEstimate-FU0evQE",null,
                factory,dark,((long)0xff112233)<<32,true,modifier,false,composer,0);
        }
    }
    static class LockScreen extends Fixture {
        void bind(int id)throws Throwable {
            UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0 callback=new UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0(id);
            callback.model=model;callback.dark=dark;callback.modifier=modifier;
            XposedBridge.call(callback.getClass(),"invoke",callback,composer,0);
        }
        void keyguardParent(){
            FrameLayout icons=new FrameLayout(composer.context);
            new com.android.systemui.statusbar.phone.KeyguardStatusBarView(composer.context).addView(icons,new FrameLayout.LayoutParams(-2,-2));
            icons.addView(composer.localView,new FrameLayout.LayoutParams(-2,-2));
        }
    }
    static Object hidden(String name)throws Exception{Field f=ClassicBatteryCompose.class.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
    static void balanced(Fixture f){check(f.composer.depth==0&&f.composer.starts==f.composer.ends,"replace groups remain balanced");}
    public static void main(String[] args)throws Throwable{
        Locale.setDefault(Locale.US);ClassicBattery.install(ClassicBatteryComposeTest.class.getClassLoader());
        int hooks=XposedBridge.hooks.size();ClassicBattery.install(ClassicBatteryComposeTest.class.getClassLoader());
        check(XposedBridge.hooks.size()==hooks,"both entry paths install once");
        Set<String> deopts=new HashSet<>();for(Member m:XposedBridge.deoptimized)deopts.add(m.getDeclaringClass().getName()+"."+m.getName());
        check(deopts.contains("com.android.systemui.statusbar.pipeline.shared.ui.composable.StatusBarRootKt$$ExternalSyntheticLambda6.invoke"),"deoptimize actual home root lambda");
        check(deopts.contains(UnifiedBatteryKt.class.getName()+".UnifiedBattery"),"deoptimize inner layout caller");
        check(deopts.contains("com.android.systemui.statusbar.pipeline.battery.data.repository.BatteryRepositoryImpl$batteryState$1.invokeSuspend"),"deoptimize actual repository addCallback caller");
        Fixture qs=new Fixture();qs.recompose();check(qs.composer.nativeLayouts==1&&qs.composer.interop==0,"unseen QS or keyguard model remains native");
        Fixture home=new Fixture();home.home();balanced(home);
        check(home.composer.nativeLayouts==0&&home.composer.interop==1,"home root replaces only BatteryLayout");
        check(home.composer.modifier==home.modifier,"native layout modifier is passed through by identity");
        check(home.image().drawable.level==50&&home.image().drawable.foreground==0xffffffff,"Q asset receives model level and IsAreaDark tint");
        check(home.percent().visibility==View.VISIBLE&&home.percent().text.toString().equals("50%"),"native percent policy maps to external text");
        check(home.row().description.equals(home.model.description),"native accessibility description retained");
        check(home.model.colorsReads>0&&home.model.levelReads>0&&home.model.glyphReads>0,"native snapshot callbacks are read in composition");
        check(home.area.left==120&&home.area.right==152,"IsAreaDark receives row screen bounds");
        Object factory=home.composer.factory,update=home.composer.update,row=home.composer.view;
        home.model.level=75;home.model.percent=false;home.area.dark=false;home.recompose();balanced(home);
        check(home.composer.factory==factory&&home.composer.update!=update&&home.composer.view==row,"stable factory preserves row while fresh update avoids skipped state");
        check(home.image().drawable.level==75&&home.image().drawable.foreground==0xff000000,"independent recomposition follows remembered home model");
        check(home.percent().visibility==View.GONE,"percentage toggle follows native model");
        home.model.attribution=new Bolt();home.recompose();check(home.image().drawable.charging,"native bolt attribution supplies charging before controller capture");
        home.model.attribution=new Plus();home.recompose();check(home.image().drawable.powerSave&&!home.image().drawable.charging,"native plus attribution supplies power saver");
        home.row().measure(0,View.MeasureSpec.EXACTLY|32);
        check(home.image().params.height==32&&home.image().params.width==19,"Q aspect ratio scales inside native statusbar height");
        home.area.dark=true;home.row().x=200;home.row().draw();
        check(home.image().drawable.foreground==0xffffffff&&home.area.left==200,"draw refreshes dark region at moved bounds");
        check(((ThreadLocal<?>)hidden("ROOT_CALL")).get()==null&&((ThreadLocal<?>)hidden("BATTERY_CALL")).get()==null,"hook scopes leave no thread-local model references");
        Fixture nested=new Fixture();nested.home();
        nested.model.nested=()->{try{qs.recompose();}catch(Throwable e){throw new RuntimeException(e);}return null;};
        nested.recompose();check(qs.composer.nativeLayouts==2&&nested.composer.interop==2,"unrelated nested battery clears outer recomposition scope");nested.close();
        Drawable old=home.image().drawable;home.close();check(home.image().drawable==null,"detach clears imported drawable callback");
        home.composer.view.attach();check(home.image().drawable==old,"reattach restores row drawable");home.close();
        Fixture unknown=new Fixture();unknown.model.level=null;unknown.home();balanced(unknown);
        check(unknown.composer.nativeLayouts==1&&unknown.composer.interop==0,"unknown level delegates original BatteryLayout");
        unknown.model.level=20;unknown.recompose();check(unknown.composer.interop==1,"known level can return to Q layout");unknown.close();
        Fixture asset=new Fixture();StatusIconAssets.failBattery=true;asset.home();Handler.drain();balanced(asset);
        check(asset.composer.nativeLayouts==1&&asset.composer.interop==0,"asset failure uses native layout in same composition");
        StatusIconAssets.failBattery=false;asset.recompose();check(asset.composer.nativeLayouts==2,"failed remembered bridge stays native after retry");
        Fixture later=new Fixture();later.home();later.area.fail=true;later.row().draw();
        check(later.row().visibility==View.INVISIBLE&&Handler.pending()==1,"later row failure schedules one fallback invalidation");
        later.row().draw();check(Handler.pending()==1,"repeated failed draw does not queue more work");Handler.drain();later.recompose();balanced(later);
        check(later.composer.nativeLayouts==1,"failed row switches to native layout on next composition");later.close();
        Fixture throwing=new Fixture();throwing.model.throwLevel=true;throwing.home();Handler.drain();balanced(throwing);
        check(throwing.composer.nativeLayouts==1,"throwing native state reader falls back safely");
        check(((ThreadLocal<?>)hidden("ROOT_CALL")).get()==null&&((ThreadLocal<?>)hidden("BATTERY_CALL")).get()==null,"fallback also clears scopes");
        Fixture skipped=new Fixture();skipped.composer.skipStableUpdate=true;skipped.home();
        skipped.model.percent=false;skipped.recompose();
        check(skipped.percent().visibility==View.GONE&&skipped.composer.updates==2,"percentage updates immediately even with stable-update skipping enabled");skipped.close();
        Header header=new Header();header.composer.skipStableUpdate=true;header.header(0xff234567,true);balanced(header);
        check(header.composer.interop==1&&header.composer.nativeLayouts==0,"dedicated shade header estimate caller uses Q battery");
        check(header.composer.estimates==1,"native estimate wrapper continues after battery replacement");
        check(header.image().drawable.foreground==0xff234567&&header.percent().color==0xff234567,"header packed text tint colors Q icon and percent");
        check(header.composer.modifier==header.modifier,"header keeps native battery modifier");
        header.model.percent=false;header.header(0xff345678,false);balanced(header);
        check(header.percent().visibility==View.GONE&&header.image().drawable.foreground==0xff345678,"header percentage and tint update immediately");
        check(header.composer.estimates==1,"native estimate display flag is unchanged");
        header.recompose();check(header.composer.interop==3&&header.image().drawable.foreground==0xff345678,"independent header model recomposition retains shade scope and tint");
        check(((ThreadLocal<?>)hidden("HEADER_COLOR")).get()==null,"header color scope is cleared after calls");header.close();
        Header tile=new Header();tile.unrelatedEstimate();check(tile.composer.interop==0&&tile.composer.nativeLayouts==1,"unrelated BatteryWithEstimate callback stays native");
        Header nestedHeader=new Header();Fixture nestedTile=new Fixture();
        nestedHeader.model.nested=()->{try{nestedTile.recompose();}catch(Throwable error){throw new RuntimeException(error);}return null;};
        nestedHeader.header(0xff000000,true);
        check(nestedHeader.composer.interop==1&&nestedTile.composer.nativeLayouts==1&&nestedTile.composer.interop==0,
            "header entry scope is consumed by direct battery and cannot tag nested unrelated models");nestedHeader.close();
        Fixture eventChip=new Fixture();eventChip.recompose();check(eventChip.composer.interop==0&&eventChip.composer.nativeLayouts==1,"unregistered event models remain native");
        Header badHeader=new Header();badHeader.model.throwLevel=true;badHeader.header(0xff000000,true);Handler.drain();balanced(badHeader);
        check(badHeader.composer.nativeLayouts==1&&badHeader.composer.estimates==1,"header state failure retains native battery and estimate");
        check(((ThreadLocal<?>)hidden("HEADER_COLOR")).get()==null,"header scope also clears after fallback");
        check(deopts.contains("com.android.systemui.shade.ShadeHeaderController$$ExternalSyntheticLambda0.invoke")
            &&deopts.contains(BatteryWithEstimateKt.class.getName()+".BatteryWithEstimate-FU0evQE"),"narrow shade root and estimate caller deoptimization installed");
        LockScreen lock=new LockScreen();lock.keyguardParent();lock.model.level=91;lock.bind(0);balanced(lock);
        check(lock.composer.interop==1&&lock.composer.nativeLayouts==0,"keyguard theme wrapper reaches ID 1 Q battery content");
        check(lock.image().drawable.level==91&&lock.image().drawable.foreground==0xffffffff,"keyguard retains level and IsAreaDark white tint");
        check(lock.composer.modifier==lock.modifier&&lock.row().description.equals(lock.model.description),"keyguard retains modifier and accessibility");
        lock.composer.skipStableUpdate=true;lock.area.dark=false;lock.model.percent=false;lock.bind(1);balanced(lock);
        check(lock.image().drawable.foreground==0xff000000&&lock.percent().visibility==View.GONE,"keyguard tint and percentage update immediately");
        lock.model.level=92;lock.recompose();check(lock.image().drawable.level==92&&lock.composer.interop==3,"keyguard model keeps scope across independent recomposition");
        check(((ThreadLocal<?>)hidden("KEYGUARD_CALL")).get()==null,"keyguard binder and UnifiedBattery scopes clear");
        lock.close();check(lock.image().drawable==null,"keyguard row releases drawable on detach");
        lock.composer.view.attach();check(lock.image().drawable!=null,"keyguard row restores on reattach");lock.close();
        LockScreen tileBinder=new LockScreen();tileBinder.bind(1);
        check(tileBinder.composer.nativeLayouts==1&&tileBinder.composer.interop==0,"shared binder outside keyguard remains native");
        LockScreen wrongId=new LockScreen();wrongId.keyguardParent();wrongId.bind(2);
        check(wrongId.composer.nativeLayouts==1&&wrongId.composer.interop==0,"other synthetic class IDs do not enter keyguard scope");
        LockScreen nestedLock=new LockScreen();nestedLock.keyguardParent();Fixture nestedEvent=new Fixture();
        nestedLock.model.nested=()->{try{nestedEvent.recompose();}catch(Throwable error){throw new RuntimeException(error);}return null;};nestedLock.bind(1);
        check(nestedLock.composer.interop==1&&nestedEvent.composer.nativeLayouts==1&&nestedEvent.composer.interop==0,
            "keyguard scope is consumed only by its direct model");nestedLock.close();
        LockScreen badLock=new LockScreen();badLock.keyguardParent();badLock.model.throwLevel=true;badLock.bind(1);Handler.drain();balanced(badLock);
        check(badLock.composer.nativeLayouts==1&&badLock.composer.interop==0,"keyguard snapshot failure retains native battery");
        check(((ThreadLocal<?>)hidden("KEYGUARD_CALL")).get()==null,"keyguard fallback clears scope too");
        check(deopts.contains(UnifiedBatteryViewBinder$bind$1$1$$ExternalSyntheticLambda0.class.getName()+".invoke"),"actual binder content caller is deoptimized");
        Fixture callback=new Fixture();callback.home();
        com.android.systemui.statusbar.policy.BatteryControllerImpl controller=new com.android.systemui.statusbar.policy.BatteryControllerImpl();
        controller.mHasReceivedBattery=true;controller.mLevel=17;controller.mCharging=true;controller.mPowerSave=true;
        XposedBridge.call(controller.getClass(),"fireBatteryLevelChanged",controller);Handler.drain();
        check(callback.image().drawable.level==17&&callback.image().drawable.charging&&callback.image().drawable.powerSave,
            "real adapter controller hook dispatches latest state to attached Compose row");callback.close();
        Map<?,?> models=(Map<?,?>)hidden("MODELS");for(Object v:models.values())check(Boolean.TRUE.equals(v),"weak model map values never refer back to model keys");
        for(Object v:((Map<?,?>)hidden("HEADERS")).values())check(v instanceof Integer,"header map values retain only tint, never model keys");
        for(Object ref:(List<?>)hidden("ROWS"))check(ref instanceof java.lang.ref.WeakReference,"row registry uses weak references");
        check(((List<?>)hidden("ROWS")).isEmpty(),"detached rows leave no registry entries");
        check(Handler.pending()==0,"no timer or background polling remains");
        System.out.println("PASS "+checks+" Compose battery checks: entry scope, native fallback, snapshots, tint, sizing, recomposition and cleanup");
    }
}
'''

with tempfile.TemporaryDirectory(prefix='classic-battery-compose-') as temp:
    root = Path(temp)
    sources = []
    for name, body in fixtures.items():
        path = root / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package ' + name.rsplit('.', 1)[0] + ';\n' + body, encoding='utf-8')
        sources.append(path)
    probe = root / 'dev/pixelsuite/status/ClassicBatteryComposeTest.java'
    probe.write_text(harness, encoding='utf-8')
    production = project / 'src/dev/pixelsuite/status'
    subprocess.run([java, '-jar', tools / 'ecj.jar', '-8', '-proc:none', '-nowarn', '-d', root,
                    *sources, production / 'ClassicBattery.java', production / 'ClassicBatteryCompose.java', probe], check=True)
    # JVM and DEX allow Kotlin's mangled names; Java source does not. Equal-length
    # UTF-8 substitutions retain the class file structure and exercise the real ABI.
    for path in root.rglob('*.class'):
        data = path.read_bytes().replace(b'BatteryWithEstimate_FU0evQE', b'BatteryWithEstimate-FU0evQE')
        data = data.replace(b'toArgb_8_81llA', b'toArgb-8_81llA')
        path.write_bytes(data)
    subprocess.run([java, '-cp', root, 'dev.pixelsuite.status.ClassicBatteryComposeTest'], check=True)
