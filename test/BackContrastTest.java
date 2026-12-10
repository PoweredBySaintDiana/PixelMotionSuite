package dev.pixelsuite.back;

import android.graphics.Rect;
import android.view.View;
import android.view.WindowManager;
import com.android.wm.shell.shared.handles.RegionSamplingHelper;

public final class BackContrastTest {
    public static final class Panel extends View {
        boolean dark,animated; int colors,offset=10;
        public void setIsDark(boolean value,boolean animate) { dark=value; animated=animate; colors++; }
        public void adjustRectToBoundingBox(Rect bounds) { bounds.left+=offset; bounds.right-=10; }
    }
    private static void check(boolean value) { if(!value)throw new AssertionError(); }
    public static void main(String[] args) {
        Panel panel=new Panel();
        BackContrast bridge=BackContrast.create(BackContrastTest.class.getClassLoader(),panel);
        check(bridge!=null);
        RegionSamplingHelper host=RegionSamplingHelper.latest;
        check(host.mWindowVisible && !host.callback.isSamplingEnabled());
        host.callback.onRegionDarknessChanged(true); check(panel.colors==0);
        WindowManager.LayoutParams params=new WindowManager.LayoutParams();
        params.width=228;params.height=312;params.y=1000;params.gravity=3;
        bridge.start(panel,params,1200);
        check(host.callback.isSamplingEnabled() && host.starts==1);
        check(host.region.left==10 && host.region.right==218 && host.region.top==1000);
        check(host.callback.getSampledRegion()==host.region);
        host.callback.onRegionDarknessChanged(true);check(!panel.dark && panel.colors==1 && !panel.animated);
        host.callback.onRegionDarknessChanged(true);check(panel.colors==1);
        host.callback.onRegionDarknessChanged(false);check(panel.dark && panel.colors==2 && panel.animated);
        bridge.update(panel,params,1200);check(host.updates==0);
        panel.offset=30;bridge.update(panel,params,1200);
        check(host.updates==1 && host.mSamplingRequestBounds.left==30 && host.starts==1);
        bridge.update(panel,params,1200);check(host.updates==1);
        bridge.stop(); check(!host.callback.isSamplingEnabled() && host.stops==1);
        host.callback.onRegionDarknessChanged(false);check(panel.colors==2);
        params.gravity=5;bridge.start(panel,params,1200);
        check(host.region.left==1002 && host.region.right==1190);
        panel.attached=false;host.callback.onRegionDarknessChanged(true);check(panel.colors==2);
        bridge.stop();
        System.out.println("PASS native contrast callback: background polarity, original bounds, both sides and inactive/detached isolation");
    }
}
