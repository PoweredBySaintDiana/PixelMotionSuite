package dev.pixelmotion.a11.motion;

import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import com.android.launcher3.*;
import com.android.launcher3.allapps.ActivityAllAppsContainerView;
import com.android.launcher3.remoteanimations.AnimOpenProperties;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import dev.pixelsuite.FeatureConfig;

public final class OpeningContentHookTest {
    static int checks;
    static boolean enabled;
    static void check(boolean result,String message){checks++;if(!result)throw new AssertionError(message);}
    static AnimOpenProperties open(View icon,Rect target,boolean splash,boolean error)throws Throwable {
        Object[] args={null,target,new RectF(),icon,0,0,splash,false};
        AnimOpenProperties properties=new AnimOpenProperties(null,target,new RectF(),icon,0,0,splash,false);
        XposedBridge.constructed(properties,args,error);
        check(properties.cropWidthEnd==1080 && properties.cropHeightEnd==2400
                && properties.cropCenterXEnd==540 && properties.cropCenterYEnd==1200,"native final bounds are untouched");
        check(properties.dX==17 && properties.dY==23 && properties.initialAppIconScale==1
                && properties.finalAppIconScale==11 && properties.iconAlphaStart==1,"position, scale, fade and animation timing are native");
        return properties;
    }
    static void untouched(AnimOpenProperties p){check(p.cropWidthStart==108 && p.cropHeightStart==108 && p.cropCenterXStart==540 && p.cropCenterYStart==1200,"ineligible/open-disabled crop stays native");}
    static void square(AnimOpenProperties p,int side){
        if(!enabled){untouched(p);return;}
        check(p.cropWidthStart==side && p.cropHeightStart==side,"source uses restored pre-2.3.16 crop");
        check(p.cropCenterXStart==side/2 && p.cropCenterYStart==side/2,"source is centered on the same restored square");
        float firstScale=96f/p.cropWidthStart;
        check(firstScale<.1f,"real content starts substantially scaled down instead of near its original size");
    }
    public static void main(String[] args)throws Throwable {
        String mode=args[0];enabled=!mode.equals("disabled");
        if(!mode.equals("default"))XSharedPreferences.saved.put(FeatureConfig.MOTION_CONTENT_SCALE,enabled);
        XSharedPreferences.saved.put(FeatureConfig.MOTION_ICON,false);
        XSharedPreferences.saved.put(FeatureConfig.SPLASH_LAYERS,false);
        XSharedPreferences.saved.put("unknown_key",true);
        check(FeatureConfig.enabled(FeatureConfig.MOTION_CONTENT_SCALE,true)==enabled,"saved/default content toggle loads through the real key filter");
        check(!FeatureConfig.enabled(FeatureConfig.MOTION_ICON,true),"content toggle independent of general icon motion");
        check(!FeatureConfig.enabled(FeatureConfig.SPLASH_LAYERS,true),"content toggle independent of splash layers");
        check(!FeatureConfig.enabled("unknown_key",false),"unrecognized preferences remain excluded");
        OpeningContent.install(OpeningContentHookTest.class.getClassLoader());
        check((XposedBridge.member!=null)==enabled,"disabled toggle does not install the content hook");
        if(enabled)check(XposedBridge.member instanceof java.lang.reflect.Constructor,"hook is construction-only with no shared surface/gesture mutation");
        for(View host:new View[]{new Workspace(),new Hotseat(),new ActivityAllAppsContainerView()}){
            BubbleTextView icon=new BubbleTextView();View row=new View();row.parent=host;icon.parent=row;
            square(open(icon,new Rect(1080,2400),false,false),1080);
            square(open(icon,new Rect(1080,2320),false,false),1080);
            untouched(open(icon,new Rect(1080,2400),true,false));
            untouched(open(icon,new Rect(540,2000),false,false));
            untouched(open(icon,new Rect(1080,2319),false,false));
            Rect shifted=new Rect(1080,2400);shifted.left=32;shifted.right+=32;untouched(open(icon,shifted,false,false));
            untouched(open(icon,new Rect(1080,2400),false,true));
            Motion.ui=false;untouched(open(icon,new Rect(1080,2400),false,false));Motion.ui=true;
            icon.attached=false;untouched(open(icon,new Rect(1080,2400),false,false));icon.attached=true;
            untouched(open(icon,null,false,false));
            View widget=new View();widget.parent=row;untouched(open(widget,new Rect(1080,2400),false,false));
            host.width=2400;host.height=1080;square(open(icon,new Rect(2400,1080),false,false),1080);
            host.width=1080;host.height=2400;
            // Native inset rebuilds create another properties instance. Restore
            // that instance too, without changing any old runner's endpoints.
            square(open(icon,new Rect(1080,2320),false,false),1080);
        }
        BubbleTextView elsewhere=new BubbleTextView();elsewhere.parent=new View();untouched(open(elsewhere,new Rect(1080,2400),false,false));
        System.out.println("PASS content toggle "+mode+": "+checks+" construction, snapshot, source, splash, bounds and live-tile isolation checks");
    }
}
