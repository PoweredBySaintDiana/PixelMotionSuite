package dev.pixelsuite.assist;

import android.animation.AnimatorSet;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

/** Runs in an isolated app_process; never attaches a window or changes the live lockscreen. */
public final class AssistAssetsDeviceTest {
    private static int checks;
    private static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    private static void near(float actual,float expected){check(Math.abs(actual-expected)<.01f);}
    private static AnimatorSet animation(CornerOverlay overlay,String name) throws Exception {
        Field field=CornerOverlay.class.getDeclaredField(name);field.setAccessible(true);
        return (AnimatorSet)field.get(overlay);
    }
    public static void main(String[] args) throws Exception {
        android.os.Looper.prepareMainLooper();
        Class<?> thread=Class.forName("android.app.ActivityThread");
        Object main=thread.getMethod("systemMain").invoke(null);
        Context system=(Context)thread.getMethod("getSystemContext").invoke(main);
        Class<?> memory=Class.forName("com.android.internal.os.ApplicationSharedMemory");
        memory.getMethod("setInstance",memory).invoke(null,memory.getMethod("create").invoke(null));
        android.graphics.Typeface.class.getMethod("setSystemFontMap",android.os.SharedMemory.class).invoke(null,(Object)null);
        Context host=system.createPackageContext("com.android.systemui",Context.CONTEXT_IGNORE_SECURITY|Context.CONTEXT_INCLUDE_CODE);
        try {
            Context launcher=system.createPackageContext("com.google.android.apps.nexuslauncher",Context.CONTEXT_IGNORE_SECURITY|Context.CONTEXT_INCLUDE_CODE);
            HomeAssistCorners home=new HomeAssistCorners(launcher.getClassLoader());
            check(home.normal!=null && home.current.getType().getName().equals("com.android.launcher3.statemanager.BaseState"));
            check(home.add.getParameterTypes()[0]==home.listenerType && home.inTransition.getReturnType()==boolean.class);
            for(String name:new String[]{"onCreate","onResume","onPause","onDestroy","onWindowFocusChanged"}){
                Class<?>[] types=name.equals("onCreate")?new Class<?>[]{android.os.Bundle.class}:name.equals("onWindowFocusChanged")?new Class<?>[]{boolean.class}:new Class<?>[0];
                home.launcher.getDeclaredMethod(name,types);
            }
            launcher.getClassLoader().loadClass("com.android.launcher3.util.SystemUiController").getDeclaredMethod("updateUiState",int.class,int.class);
            run(host,args[0]);
        }
        catch(Throwable error){error.printStackTrace();System.exit(1);}
        System.exit(0);
    }
    private static void run(Context host,String output) throws Exception {
        ClassLoader loader=host.getClassLoader();
        Class<?> helper=Class.forName("com.android.systemui.navigationbar.NavBarHelper",false,loader);
        check(helper.getDeclaredField("mContext").getType()==Context.class);
        check(helper.getDeclaredField("mAssistantTouchGestureEnabled").getType()==boolean.class);
        check(helper.getDeclaredField("mAssistantAvailable").getType()==boolean.class);
        helper.getDeclaredMethod("updateAssistantAvailability");
        int defaultId=host.getResources().getIdentifier("config_assistTouchGestureEnabledDefault","bool","android");
        boolean previous=host.getResources().getBoolean(defaultId);
        Context adapted=NativeAssistGesture.context(host);
        check(adapted!=host && NativeAssistGesture.context(adapted)==adapted);
        check(adapted.getResources().getBoolean(defaultId));
        check(host.getResources().getBoolean(defaultId)==previous);
        check(adapted.getContentResolver()==host.getContentResolver());
        check(adapted.getResources().getConfiguration()==host.getResources().getConfiguration());
        check(adapted.getResources().getDisplayMetrics()==host.getResources().getDisplayMetrics());
        for(String name:new String[]{"config_assistLongPressHomeEnabledDefault","config_showNavigationBar"}) {
            int id=host.getResources().getIdentifier(name,"bool","android");
            if(id!=0)check(adapted.getResources().getBoolean(id)==host.getResources().getBoolean(id));
        }
        try {adapted.getResources().getBoolean(0);throw new AssertionError("Invalid resource must still fail");}
        catch(android.content.res.Resources.NotFoundException expected){checks++;}
        Class<?> key=Class.forName("com.android.systemui.statusbar.policy.KeyguardStateControllerImpl",false,loader);
        for(String name:new String[]{"mShowing","mOccluded","mKeyguardGoingAway"})check(key.getDeclaredField(name).getType()==boolean.class);
        key.getDeclaredMethod("notifyKeyguardState",boolean.class,boolean.class);
        key.getDeclaredMethod("notifyKeyguardGoingAway",boolean.class);
        Class<?> status=Class.forName("com.android.systemui.statusbar.StatusBarStateControllerImpl",false,loader);
        check(status.getDeclaredField("mIsDozing").getType()==boolean.class);
        check(status.getDeclaredField("mDozeAmount").getType()==float.class);
        status.getDeclaredMethod("setDozeAmountInternal",float.class);
        Class.forName("com.android.systemui.statusbar.phone.DozeServiceHost",false,loader).getDeclaredMethod("updateDozing");
        Class<?> root=Class.forName("com.android.systemui.shade.NotificationShadeWindowView",false,loader);
        root.getDeclaredMethod("onAttachedToWindow");root.getDeclaredMethod("onConfigurationChanged",android.content.res.Configuration.class);
        check(ClassicAssistCorners.eligible(true,true,Display.STATE_ON,true,false,false,false,0));
        for(int bit=0;bit<8;bit++)check(!ClassicAssistCorners.eligible(bit!=0,bit!=1,
                bit==2?Display.STATE_DOZE:Display.STATE_ON,bit!=3,bit==4,bit==5,bit==6,bit==7?.01f:0));
        check(!ClassicAssistCorners.eligible(true,true,Display.STATE_OFF,true,false,false,false,0));
        check(!ClassicAssistCorners.eligible(true,true,Display.STATE_DOZE_SUSPEND,true,false,false,false,0));
        FrameLayout container=new FrameLayout(host);
        CornerOverlay overlay=new CornerOverlay(host,container);
        check(!overlay.isClickable() && !overlay.isFocusable());
        check(overlay.getImportantForAccessibility()==View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        for(int[] size:new int[][]{{1200,2670},{2670,1200}}) {
            overlay.fit(size[0],size[1]);overlay.visible(true);
            check(overlay.shown() && overlay.animating());
            AnimatorSet left=animation(overlay,"leftAnimation"),right=animation(overlay,"rightAnimation");
            check(left.getTotalDuration()==1950 && right.getTotalDuration()==1950);
            left.setCurrentPlayTime(750);right.setCurrentPlayTime(750);
            near(overlay.left.getScaleX(),.9f);near(overlay.right.getScaleY(),.9f);
            check(overlay.left.getTranslationX()>0 && overlay.right.getTranslationX()<0);
            left.end();right.end();
            near(overlay.left.getScaleX(),1);near(overlay.right.getScaleY(),1);
            near(overlay.left.getTranslationY(),0);near(overlay.right.getTranslationX(),0);
            check(!overlay.animating());
            Bitmap bitmap=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888);
            overlay.draw(new Canvas(bitmap));
            int leftPixels=0,rightPixels=0,elsewhere=0;
            for(int y=0;y<size[1];y++)for(int x=0;x<size[0];x++) {
                int color=bitmap.getPixel(x,y);
                if((color>>>24)<32)continue;
                check((color&0xffffff)==0xffffff);
                if(y>size[1]-200 && x<200)leftPixels++;
                else if(y>size[1]-200 && x>size[0]-200)rightPixels++;
                else elsewhere++;
            }
            check(leftPixels>30 && rightPixels>30 && elsewhere==0);
            check(Math.abs(leftPixels-rightPixels)<20);
            if(size[0]==1200)try(FileOutputStream stream=new FileOutputStream(output)){bitmap.compress(Bitmap.CompressFormat.PNG,100,stream);}
            overlay.darkness(1f);bitmap.eraseColor(0);overlay.draw(new Canvas(bitmap));int darkPixels=0;
            for(int y=0;y<size[1];y++)for(int x=0;x<size[0];x++)if((bitmap.getPixel(x,y)>>>24)>=32){check((bitmap.getPixel(x,y)&0xffffff)==0);darkPixels++;}
            // Software antialiasing can move a few edge alpha values across the
            // threshold when RGB changes. The original curve/area stays equal.
            check(darkPixels>30&&Math.abs(darkPixels-leftPixels-rightPixels)<=Math.max(12,(leftPixels+rightPixels)/100));overlay.darkness(0f);
            bitmap.recycle();
            overlay.visible(false);check(!overlay.shown() && !overlay.animating());
            check(overlay.left.getVisibility()==View.INVISIBLE && overlay.right.getAlpha()==0);
            overlay.visible(true);left=animation(overlay,"leftAnimation");right=animation(overlay,"rightAnimation");
            left.setCurrentPlayTime(400);right.setCurrentPlayTime(400);
            overlay.visible(false);check(!left.isStarted() && !right.isStarted() && !overlay.animating());
            overlay.visible(false);check(!overlay.animating());
        }
        FrameLayout homeRoot=new FrameLayout(host);CornerOverlay homeCorners=new CornerOverlay(host,homeRoot);homeRoot.addView(homeCorners,new FrameLayout.LayoutParams(-1,-1));
        for(int[] size:new int[][]{{1200,2670},{2670,1200},{1200,2670}}){
            homeRoot.measure(View.MeasureSpec.makeMeasureSpec(size[0],View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(size[1],View.MeasureSpec.EXACTLY));homeRoot.layout(0,0,size[0],size[1]);
            check(homeCorners.getWidth()==size[0]&&homeCorners.getHeight()==size[1]);check(homeCorners.left.getBottom()==size[1]&&homeCorners.right.getRight()==size[0]);
            check(homeCorners.left.getLeft()==0&&homeCorners.right.getBottom()==size[1]);
        }
        check(!homeCorners.dispatchTouchEvent(android.view.MotionEvent.obtain(0,0,android.view.MotionEvent.ACTION_DOWN,10,10,0)));
        System.out.println("PASS original Q assistant corners: "+checks+" actual launcher/SystemUI ABI, lockscreen/AOD, portrait/landscape first-layout and black/white pixels, native bounce, cancel and idle checks");
    }
}
