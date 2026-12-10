package dev.pixelsuite.clock;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.LinearLayout;
import java.io.FileOutputStream;
import java.lang.reflect.*;
import java.util.Collections;
import java.util.List;

/** Off-screen Android test: uninstalled suite APK, real Q classes and real host clock APIs. */
public final class ClockAssetsDeviceTest {
    private static final String API="com.android.systemui.plugins.keyguard.ui.clocks.";
    private static int checks;
    private static void check(boolean value) { checks++; if(!value)throw new AssertionError("check "+checks); }
    private static Object call(Object target,String method) throws Exception { return target.getClass().getMethod(method).invoke(target); }
    private static void field(Object target,String name,Object value) throws Exception {
        Field field=target.getClass().getDeclaredField(name);field.setAccessible(true);field.set(target,value);
    }
    private static Object allocate(Class<?> type) throws Exception {
        Class<?> unsafe=Class.forName("sun.misc.Unsafe");Field f=unsafe.getDeclaredField("theUnsafe");f.setAccessible(true);
        return unsafe.getMethod("allocateInstance",Class.class).invoke(f.get(null),type);
    }
    private static Object proxy(ClassLoader loader,String name,InvocationHandler handler) throws Exception {
        return Proxy.newProxyInstance(loader,new Class<?>[]{Class.forName(API+name,false,loader)},handler);
    }
    private static Object neutral(Object p,Method m,Object[] a) {
        if(m.getName().equals("hashCode"))return System.identityHashCode(p);
        if(m.getName().equals("equals"))return p==a[0];
        if(m.getName().equals("toString"))return "ClockAssetFixture";
        return null;
    }
    private static Object nativeFace(ClassLoader loader,Context context,boolean small) throws Exception {
        Class<?> type=Class.forName("com.android.systemui.customization.clocks.view.DefaultClockFaceLayout",false,loader);
        Object layout=allocate(type);
        View original=new FrameLayout(context);
        Class<?> ids=Class.forName(API+"ClockViewIds",false,loader);
        original.setId(((Number)ids.getMethod(small?"getLOCKSCREEN_CLOCK_VIEW_SMALL":"getLOCKSCREEN_CLOCK_VIEW_LARGE")
                .invoke(ids.getField("INSTANCE").get(null))).intValue());
        field(layout,"view",original);field(layout,"views",Collections.singletonList(original));
        Class<?> modifier=Class.forName(type.getName()+"$$ExternalSyntheticLambda0",false,loader);
        field(layout,"smallClockModifier",modifier.getConstructor(int.class).newInstance(0));
        field(layout,"largeClockModifier",modifier.getConstructor(int.class).newInstance(1));
        Object initializer=allocate(Class.forName(type.getName()+"$$ExternalSyntheticLambda2",false,loader));
        field(initializer,"f$0",layout);
        Method lazy=Class.forName("kotlin.LazyKt__LazyJVMKt",false,loader).getDeclaredMethod("lazy",Class.forName("kotlin.jvm.functions.Function0",false,loader));
        lazy.setAccessible(true);field(layout,"elements$delegate",lazy.invoke(null,initializer));
        Object theme=Class.forName(API+"ThemeConfig",false,loader).getConstructor(boolean.class,Integer.class).newInstance(true,null);
        Object config=Class.forName(API+"ClockFaceConfig",false,loader).getConstructor().newInstance();
        Object events=proxy(loader,"ClockFaceEvents",ClockAssetsDeviceTest::neutral);
        Object animations=proxy(loader,"ClockAnimations",ClockAssetsDeviceTest::neutral);
        return proxy(loader,"ClockFaceController",(p,m,a)->{
            switch(m.getName()) {
                case "getView":return original;
                case "getLayout":return layout;
                case "getTheme":return theme;
                case "getConfig":return config;
                case "getEvents":return events;
                case "getAnimations":return animations;
                default:return neutral(p,m,a);
            }
        });
    }
    public static void main(String[] args) throws Exception {
        if(android.os.Looper.myLooper()==null)android.os.Looper.prepareMainLooper();
        Class<?> thread=Class.forName("android.app.ActivityThread");Object main=thread.getMethod("systemMain").invoke(null);
        Context system=(Context)thread.getMethod("getSystemContext").invoke(main);
        // app_process does not receive the normal application bind-data shared-memory
        // initialization on Android 17. Supply it for this isolated rendering process.
        Class<?> memory=Class.forName("com.android.internal.os.ApplicationSharedMemory");
        memory.getMethod("setInstance",memory).invoke(null,memory.getMethod("create").invoke(null));
        android.graphics.Typeface.class.getMethod("setSystemFontMap",android.os.SharedMemory.class).invoke(null,(Object)null);
        // A shell app_process has no AMS application record. Read settings through
        // the external-provider API used by Android's own content shell command.
        Object manager=Class.forName("android.app.ActivityManager").getMethod("getService").invoke(null);
        android.os.Binder providerToken=new android.os.Binder();
        Method external=manager.getClass().getMethod("getContentProviderExternal",String.class,int.class,android.os.IBinder.class,String.class);
        Object holder=external.invoke(manager,"settings",0,providerToken,"clock-offscreen-probe");
        Field providerField=holder.getClass().getField("provider");
        Field cacheField=android.provider.Settings.System.class.getDeclaredField("sNameValueCache");cacheField.setAccessible(true);
        Object cache=cacheField.get(null);Field holderField=cache.getClass().getDeclaredField("mProviderHolder");holderField.setAccessible(true);
        Object providerHolder=holderField.get(cache);Field cachedProvider=providerHolder.getClass().getDeclaredField("mContentProvider");cachedProvider.setAccessible(true);
        cachedProvider.set(providerHolder,providerField.get(holder));
        Context host=system.createPackageContext("com.android.systemui",Context.CONTEXT_IGNORE_SECURITY|Context.CONTEXT_INCLUDE_CODE);
        ApplicationInfo info=new ApplicationInfo();info.packageName="dev.pixelmotion.a10.recents";info.sourceDir=args[0];info.publicSourceDir=args[0];
        Resources assets=host.getPackageManager().getResourcesForApplication(info);
        Context module=new ContextWrapper(host) {
            @Override public Resources getResources(){return assets;}
            @Override public Context createConfigurationContext(Configuration c){return this;}
        };
        Context context=new ContextWrapper(host) {
            @Override public Context createPackageContext(String name,int flags) throws android.content.pm.PackageManager.NameNotFoundException {
                return name.equals("dev.pixelmotion.a10.recents")?module:super.createPackageContext(name,flags);
            }
        };
        try {
            InlineSmartspaceDeviceTest.run(host);
            dev.pixelsuite.shade.TilePanelDeviceTest.icons(host,module,new java.io.File(args[1]).getParent());
            render(context,host.getClassLoader(),args[1]);
        }
        catch(Throwable error){error.printStackTrace(System.err);System.exit(1);}
        finally {
            manager.getClass().getMethod("removeContentProviderExternal",String.class,android.os.IBinder.class)
                    .invoke(manager,"settings",providerToken);
        }
        System.exit(0);
    }
    static void render(Context context,ClassLoader loader,String output) throws Exception {
        Object small=nativeFace(loader,context,true),large=nativeFace(loader,context,false);
        Object nativeEvents=proxy(loader,"ClockEvents",ClockAssetsDeviceTest::neutral);
        Object clockConfig=Class.forName(API+"ClockConfig",false,loader)
                .getConstructor(String.class,String.class,String.class,boolean.class,boolean.class).newInstance("DEFAULT","Default","Default",true,true);
        Object nativeClock=proxy(loader,"ClockController",(p,m,a)->{
            switch(m.getName()) {
                case "getSmallClock":return small;
                case "getLargeClock":return large;
                case "getEvents":return nativeEvents;
                case "getConfig":return clockConfig;
                default:return neutral(p,m,a);
            }
        });
        Object wrapped=ClassicClock.wrap(loader,context,nativeClock);
        check(wrapped!=nativeClock);
        check(ClassicClock.wrap(loader,context,wrapped)==wrapped);
        Object fallbackSmall=nativeFace(loader,context,true),fallbackLarge=nativeFace(loader,context,false);
        View untouched=(View)call(fallbackSmall,"getView");
        new FrameLayout(context).addView((View)call(fallbackLarge,"getView"));
        Object incompatible=proxy(loader,"ClockController",(p,m,a)->{
            if(m.getName().equals("getSmallClock"))return fallbackSmall;
            if(m.getName().equals("getLargeClock"))return fallbackLarge;
            if(m.getName().equals("getConfig"))return clockConfig;
            if(m.getName().equals("getEvents"))return nativeEvents;
            return neutral(p,m,a);
        });
        try { ClassicClock.wrap(loader,context,incompatible);throw new AssertionError("Attached face must not be replaced"); }
        catch(IllegalStateException expected){check(((List<?>)call(call(fallbackSmall,"getLayout"),"getViews")).get(0)==untouched);}
        Object zone=android.icu.util.TimeZone.getTimeZone("Asia/Shanghai");
        Class.forName(API+"ClockEvents",false,loader).getMethod("onTimeZoneChanged",android.icu.util.TimeZone.class)
                .invoke(call(wrapped,"getEvents"),zone);
        Bitmap result=Bitmap.createBitmap(1200,720,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(result);canvas.drawColor(0xff222222);
        int y=0;
        int largeHeight=0;
        for(String name:new String[]{"getLargeClock","getSmallClock"}) {
            Object face=call(wrapped,name),original=name.equals("getSmallClock")?small:large;
            ViewGroup view=(ViewGroup)call(face,"getView");
            check(view instanceof FrameLayout && view.getChildAt(0).getClass().getName().equals("dev.pixelsuite.clock.ported.KeyguardClockSwitch"));
            int nativeDim=context.getResources().getIdentifier("keyguard_smartspace_top_offset","dimen","com.android.systemui");
            check(view.getContext().getResources().getDimensionPixelSize(nativeDim)>=0);
            check(view.getId()==((View)call(original,"getView")).getId());
            check(call(face,"getLayout")==call(original,"getLayout"));
            check(((List<?>)call(call(face,"getLayout"),"getViews")).get(0)==view);
            List<?> elements=(List<?>)call(call(face,"getLayout"),"getElements");
            check(elements.size()==1);
            check(elements.get(0).getClass().getName().endsWith(name.equals("getSmallClock")?"$SmallClockElement":"$LargeClockElement"));
            TextClock regular=(TextClock)view.findViewById(ClockServices.Ids.default_clock_view);
            TextClock bold=(TextClock)view.findViewById(ClockServices.Ids.default_clock_view_bold);
            check(regular.isSingleLine() && bold.isSingleLine());
            check("Asia/Shanghai".equals(regular.getTimeZone()) && "Asia/Shanghai".equals(bold.getTimeZone()));
            check(Math.abs(regular.getLetterSpacing()-.02f)<.001 && Math.abs(bold.getLetterSpacing()-.03f)<.001);
            boolean isSmall=name.equals("getSmallClock");
            check(regular.getVisibility()==View.VISIBLE && bold.getVisibility()==View.GONE);
            Method tick=Class.forName(API+"ClockFaceEvents",false,loader).getMethod("onTimeTick");
            tick.invoke(call(face,"getEvents"));
            check(regular.getText().length()>0 && bold.getText().length()>0);
            Object animation=call(face,"getAnimations");
            Class.forName(API+"ClockAnimations",false,loader).getMethod("doze",float.class).invoke(animation,0f);
            Class<?> themeType=Class.forName(API+"ThemeConfig",false,loader);
            Object theme=themeType.getConstructor(boolean.class,Integer.class).newInstance(false,Integer.valueOf(0xffaaccee));
            Class.forName(API+"ClockFaceEvents",false,loader).getMethod("onThemeChanged",themeType).invoke(call(face,"getEvents"),theme);
            check(regular.getCurrentTextColor()==Color.WHITE && bold.getCurrentTextColor()==Color.WHITE);
            Class.forName(API+"ClockAnimations",false,loader).getMethod("doze",float.class).invoke(animation,1f);
            check(regular.getCurrentTextColor()==Color.WHITE && bold.getCurrentTextColor()==Color.WHITE);
            view.setTranslationX(7);view.setTranslationY(11);view.setAlpha(.6f);
            tick.invoke(call(face,"getEvents"));
            check(view.getTranslationX()==7 && view.getTranslationY()==11 && view.getAlpha()==.6f);
            view.setTranslationX(0);view.setTranslationY(0);view.setAlpha(1);
            int width=View.MeasureSpec.makeMeasureSpec(1200,View.MeasureSpec.AT_MOST);
            int height=View.MeasureSpec.makeMeasureSpec(350,View.MeasureSpec.AT_MOST);
            view.measure(width,height);view.layout(0,0,view.getMeasuredWidth(),view.getMeasuredHeight());
            check(view.getMeasuredHeight()>0);
            check(view.getMeasuredWidth()>0);
            check(view.getMeasuredWidth()<600); // Intrinsic width, never the display width.
            check(regular.getShadowRadius()==0 && (regular.getShadowColor()>>>24)==0);
            Class.forName(API+"ClockAnimations",false,loader).getMethod("doze",float.class).invoke(animation,0f);
            check(regular.getShadowRadius()==5 && regular.getShadowColor()==0xb2000000);
            check(regular.getShadowDx()==0 && regular.getShadowDy()==0);
            check(regular.getPaint().getStyle()==android.graphics.Paint.Style.FILL && regular.getPaint().getColorFilter()==null);
            Bitmap shadow=Bitmap.createBitmap(regular.getWidth()+32,regular.getHeight()+32,Bitmap.Config.ARGB_8888);
            Canvas glyphs=new Canvas(shadow);glyphs.drawColor(0xffeeeeee);
            regular.getPaint().setColor(Color.WHITE);
            glyphs.drawText(regular.getText().toString(),16,regular.getBaseline()+16,regular.getPaint());
            int faded=0,white=0;
            for(int py=0;py<shadow.getHeight();py++)for(int px=0;px<shadow.getWidth();px++) {
                int color=shadow.getPixel(px,py)&0xffffff;
                if(color>0x555555 && color<0xeeeeee)faded++;
                if(color==0xffffff)white++;
            }
            check(faded>100 && white>10);
            check(regular.getCurrentTextColor()==Color.WHITE);
            shadow.recycle();
            if(isSmall)check(view.getMeasuredHeight()==largeHeight);else largeHeight=view.getMeasuredHeight();
            // Detached shell TextViews do not perform a complete window draw.
            // Raster their real glyph paint separately; actual scene placement
            // is validated after the user installs the combined build.
            canvas.save();canvas.translate(0,y);
            TextClock active=regular;
            active.getPaint().setColor(active.getCurrentTextColor());
            float textWidth=active.getPaint().measureText(active.getText().toString());
            canvas.drawText(active.getText().toString(),(1200-textWidth)/2,200,active.getPaint());
            canvas.restore();
            y+=360;
            // Regression for the real SystemUI crash: previews dereference the
            // outer face's resources using native SystemUI dimension IDs.
            Class<?> preview=Class.forName(API+"ClockPreviewConfig",false,loader);
            Object config=preview.getConstructor(boolean.class,boolean.class,int.class,int.class,int.class,int.class,Integer.class,Float.class)
                    .newInstance(true,false,100,0,199,50,null,null);
            Class<?> set=Class.forName("androidx.constraintlayout.widget.ConstraintSet",false,loader);
            Object constraints=set.getConstructor().newInstance();
            check(call(face,"getLayout").getClass().getMethod("applyPreviewConstraints",preview,set)
                    .invoke(call(face,"getLayout"),config,constraints)==constraints);
        }
        int pixels=0;
        for(int y1=0;y1<result.getHeight();y1++)for(int x=0;x<result.getWidth();x++)if(result.getPixel(x,y1)!=0xff222222)pixels++;
        check(pixels>100);
        geometry(context,loader,wrapped);
        try(FileOutputStream file=new FileOutputStream(output)){result.compress(Bitmap.CompressFormat.PNG,100,file);}
        System.out.println("PASS actual Q clock and Android 17 layout bridge: "+checks+" construction, time, theme, size, native elements, transform, glyph and real ConstraintLayout geometry checks; actual window rendering remains separate");
    }

    private static void op(Object target,String name,int... args) throws Exception {
        Class<?>[] types=new Class<?>[args.length];Object[] values=new Object[args.length];
        for(int i=0;i<args.length;i++){types[i]=int.class;values[i]=args[i];}
        target.getClass().getMethod(name,types).invoke(target,values);
    }
    private static void geometry(Context context,ClassLoader loader,Object clock) throws Exception {
        ViewGroup root=(ViewGroup)Class.forName("androidx.constraintlayout.widget.ConstraintLayout",false,loader)
                .getConstructor(Context.class).newInstance(context);
        View small=(View)call(call(clock,"getSmallClock"),"getView");
        View large=(View)call(call(clock,"getLargeClock"),"getView");
        root.addView(small);root.addView(large);
        View[] dates=new View[2];
        for(int i=0;i<2;i++) {
            LinearLayout row=new LinearLayout(context);row.setOrientation(LinearLayout.VERTICAL);
            row.setId(context.getResources().getIdentifier(i==0?"date_smartspace_view":"date_smartspace_view_large","id","com.android.systemui"));
            TextView date=new TextView(context);date.setText("12月4日周五");date.setTextSize(14);row.addView(date);
            TextView weather=new TextView(context);weather.setText("  8°C");weather.setTextSize(14);
            LinearLayout.LayoutParams weatherParams=new LinearLayout.LayoutParams(-2,-2);weatherParams.setMarginEnd(26);row.addView(weather,weatherParams);
            if(i==1)row.setOrientation(LinearLayout.HORIZONTAL);
            root.addView(row);dates[i]=row;
        }
        View cards=new View(context);cards.setId(context.getResources().getIdentifier("bc_smartspace_view","id","com.android.systemui"));root.addView(cards);
        View helper=(View)Class.forName("androidx.constraintlayout.widget.Group",false,loader).getConstructor(Context.class).newInstance(context);
        helper.setId(context.getResources().getIdentifier("burn_in_layer","id","com.android.systemui"));root.addView(helper);
        root.measure(View.MeasureSpec.makeMeasureSpec(1200,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2670,View.MeasureSpec.EXACTLY));
        root.layout(0,0,1200,2670);
        ClockPlacement placement=new ClockPlacement(loader,context,small,large);
        check(ClockPlacement.retargetBurnIn(small)==large);
        check(ClockPlacement.retargetBurnIn(dates[0])==dates[1]);
        check(ClockPlacement.retargetBurnIn(cards)==cards);
        Class<?> setType=Class.forName("androidx.constraintlayout.widget.ConstraintSet",false,loader);
        int guide=context.getResources().getIdentifier("small_clock_guideline_top","id","com.android.systemui");
        int previousHeight=0, previousDateHeight=0, expandedTop=0;
        for(boolean largeActive:new boolean[]{false,true,false,true}) {
            Object set=setType.getConstructor().newInstance();
            setType.getMethod("setReferencedIds",int.class,int[].class).invoke(set,helper.getId(),new int[]{small.getId(),dates[0].getId()});
            op(set,"create",guide,0);op(set,"setGuidelineBegin",guide,199);
            op(set,"connect",small.getId(),6,0,6,91);
            op(set,"connect",small.getId(),3,0,3,199);
            op(set,"constrainHeight",small.getId(),371);
            op(set,"connect",large.getId(),3,0,3,440);
            op(set,"connect",large.getId(),4,0,4,0);
            op(set,"connect",dates[0].getId(),6,small.getId(),7,52);
            op(set,"setVisibility",small.getId(),largeActive?View.GONE:View.VISIBLE);
            op(set,"setVisibility",large.getId(),largeActive?View.VISIBLE:View.GONE);
            op(set,"setVisibility",dates[0].getId(),largeActive?View.GONE:View.VISIBLE);
            op(set,"setVisibility",dates[1].getId(),largeActive?View.VISIBLE:View.GONE);
            op(set,"setVisibility",cards.getId(),largeActive?View.VISIBLE:View.GONE);
            placement.apply(set,largeActive,true,root);
            setType.getMethod("applyTo",root.getClass()).invoke(set,root);
            // A live helper may be updated independently after ConstraintSet.
            helper.getClass().getMethod("setReferencedIds",int[].class).invoke(helper,(Object)new int[]{small.getId(),dates[0].getId()});
            Class<?> helperType=Class.forName("androidx.constraintlayout.widget.ConstraintHelper",false,loader);
            Field liveIds=helperType.getDeclaredField("mIds");liveIds.setAccessible(true);
            Field liveCount=helperType.getDeclaredField("mCount");liveCount.setAccessible(true);
            ClockPlacement.normalizeBurnIn(helper,liveIds,liveCount,helper.getClass().getMethod("setReferencedIds",int[].class));
            root.measure(View.MeasureSpec.makeMeasureSpec(1200,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(2670,View.MeasureSpec.EXACTLY));
            root.layout(0,0,1200,2670);
            View face=large,date=dates[1];
            check(Math.abs(face.getLeft()+face.getWidth()/2f-600)<=2);
            check(Math.abs(date.getLeft()+date.getWidth()/2f-600)<=2);
            check(date.getLeft()>=0 && date.getRight()<=1200);
            check(date.getTop()-face.getBottom()==Math.round(12*context.getResources().getDisplayMetrics().density));
            check(face.getWidth()<600 && face.getHeight()<350);
            check(largeActive?date.getBottom()<=Math.round(2670*.56f):date.getTop()<1000);
            check(face.getVisibility()==View.VISIBLE && small.getVisibility()==View.GONE);
            check(dates[0].getVisibility()==View.GONE && dates[1].getVisibility()==View.VISIBLE);
            check(((ViewGroup.MarginLayoutParams)((ViewGroup)date).getChildAt(1).getLayoutParams()).getMarginEnd()==0);
            if(previousHeight>0)check(face.getHeight()==previousHeight && date.getHeight()==previousDateHeight);
            if(largeActive){
                expandedTop=face.getTop();check(expandedTop>561);
                check(Math.abs(face.getTop()+((LegacyClockFace.Host)face).digitsCenterY()-2670*.36f)<=2);
            }else check(face.getTop()==Math.round(2670*.21f));
            if(largeActive && cards.getTop()-date.getBottom()!=Math.round(12*context.getResources().getDisplayMetrics().density))
                throw new AssertionError("Forecast gap: "+cards.getTop()+" - "+date.getBottom()+", visibility="+cards.getVisibility());
            check(cards.getVisibility()==(largeActive?View.VISIBLE:View.GONE));
            previousHeight=face.getHeight();previousDateHeight=date.getHeight();
        }
        check(placement.movement(large) instanceof android.transition.ChangeBounds);
        check(ClockPlacement.expandedClockY(560,1954,280,98,1008,2670)==560);
        check(ClockPlacement.expandedClockY(560,1954,280,98,0,2670)==957);
        check(ClockPlacement.expandedClockY(560,1954,280,98,9000,2670)==560);
    }

}
