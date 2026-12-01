package dev.pixelmotion.a10.recents;

import android.view.View;
import android.view.ViewGroup;
import android.animation.ValueAnimator;
import java.util.Random;
import java.util.HashSet;

public final class DockIconEntranceTest {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(float actual,float expected,String message){check(Math.abs(actual-expected)<.0002f,message+": "+actual+" vs "+expected);}
    private static ViewGroup row(int count){ViewGroup row=new ViewGroup();for(int i=0;i<count;i++)row.children.add(new View());return row;}
    public static void main(String[] args){
        ViewGroup row=row(4);DockIconEntrance entrance=new DockIconEntrance(new Random(7));
        entrance.update(row,0,DockEdge.BOTTOM,36);
        for(View icon:row.children){near(icon.alpha,0,"hidden at entry start");near(icon.y,36,"entrance starts outward");}
        HashSet<String> sequences=new HashSet<>();
        for(int run=0;run<12;run++){
            entrance.reset();StringBuilder order=new StringBuilder();HashSet<Integer> seen=new HashSet<>();
            boolean overshoot=false;
            for(int frame=0;frame<=200;frame++){
                float progress=frame/200f;entrance.update(row,progress,DockEdge.BOTTOM,36);
                for(int slot=0;slot<4;slot++){
                    View icon=row.getChildAt(slot);
                    if(icon.alpha>0 && seen.add(slot))order.append(slot);
                    overshoot|=icon.sy>1.001f && icon.y<0;
                    check(Float.isFinite(icon.y) && icon.sy>=.55f && icon.sy<1.06f,"bounded pop and rebound");
                }
            }
            sequences.add(order.toString());check(seen.size()==4,"every slot appears once");check(overshoot,"icons pass the rest pose and rebound");
            for(View icon:row.children){near(icon.y,0,"resting translation");near(icon.sy,1,"resting scale");near(icon.alpha,1,"resting opacity");}
            entrance.update(row,1,DockEdge.BOTTOM,36);
            for(View icon:row.children)near(icon.y,0,"suggestion refresh does not replay entry");
        }
        check(sequences.size()>4,"different entrances shuffle their timing");
        entrance.reset();entrance.update(row,.42f,DockEdge.BOTTOM,36);
        float[] held=new float[4];for(int i=0;i<4;i++)held[i]=row.getChildAt(i).y;
        entrance.update(row,.42f,DockEdge.BOTTOM,36);
        for(int i=0;i<4;i++)near(row.getChildAt(i).y,held[i],"paused finger never starts an independent clock");
        entrance.update(row,.15f,DockEdge.BOTTOM,36);entrance.update(row,.42f,DockEdge.BOTTOM,36);
        for(int i=0;i<4;i++)near(row.getChildAt(i).y,held[i],"reversing finger travel is seekable without a new shuffle");
        entrance.reset();for(View icon:row.children){near(icon.y,0,"cancel/detach restores translation");near(icon.sy,1,"cancel/detach restores scale");near(icon.alpha,1,"cancel/detach restores opacity");}
        View icon=row.getChildAt(0);icon.x=12;icon.y=-8;icon.sx=.9f;icon.sy=.8f;icon.alpha=.7f;
        entrance.update(row,.2f,DockEdge.RIGHT,36);entrance.reset();
        near(icon.x,12,"native X survives cleanup");near(icon.y,-8,"native Y survives cleanup");
        near(icon.sx,.9f,"native scale X survives cleanup");near(icon.sy,.8f,"native scale Y survives cleanup");near(icon.alpha,.7f,"native opacity survives cleanup");
        for(DockEdge edge:DockEdge.values()){
            ViewGroup rotated=row(1);entrance.reset();entrance.update(rotated,0,edge,36);
            near(rotated.getChildAt(0).x,edge.outwardX*36,"pop follows visual edge X");near(rotated.getChildAt(0).y,edge.outwardY*36,"pop follows visual edge Y");
        }
        entrance.reset();entrance.update(row(0),.4f,DockEdge.BOTTOM,36);
        ViewGroup single=row(1);entrance.update(single,.4f,DockEdge.BOTTOM,36);entrance.update(single,1.06f,DockEdge.BOTTOM,36);
        near(single.getChildAt(0).sy,1,"parent overshoot cannot leave residual icon scale");
        releaseChecks();
        searchChecks();
        handoffChecks();
        System.out.println("PASS: "+checks+" shuffled stagger, rebound, held/reversed finger, native pose, refresh and orientation assertions");
    }

    private static ValueAnimator latest(){return ValueAnimator.starts.get(ValueAnimator.starts.size()-1);}
    private static void searchChecks(){
        ViewGroup row=row(4);View bar=new View();bar.x=7;bar.y=13;bar.alpha=.8f;
        DockIconEntrance entrance=new DockIconEntrance(new Random(11));
        entrance.update(row,.2f,DockEdge.BOTTOM,36,400,false,bar);
        entrance.update(row,.4f,DockEdge.BOTTOM,36,300,false,bar);
        near(bar.y,13,"held search bar keeps the original finger-following transform");
        entrance.reset();entrance.update(row,1,DockEdge.BOTTOM,36,180,false,bar);
        int before=ValueAnimator.starts.size();entrance.release();entrance.update(row,.7f,DockEdge.BOTTOM,36,180,false,bar);
        ValueAnimator clock=latest();check(ValueAnimator.starts.size()==before+1,"icons and search use exactly one clock");
        check(clock.duration==495,"search does not introduce a fifth stagger or longer duration");
        near(bar.x,7,"search handoff preserves native X");near(bar.y,13,"search handoff has no jump");
        clock.sample(20);int leader=0;
        for(int i=1;i<4;i++)if(row.getChildAt(i).y<row.getChildAt(leader).y)leader=i;
        boolean beyond=false;
        for(int ms=25;ms<=clock.getDuration();ms+=5){
            clock.sample(ms);float parent=Math.max(0,180*(1-ms/120f));
            entrance.update(row,1,DockEdge.BOTTOM,36,parent,false,bar);
            near(bar.y-13+parent,row.getChildAt(leader).y+parent,"search and leading icon share the exact screen-space curve");
            near(bar.x,7,"search does not drift sideways");near(bar.sx,1,"search keeps native width");near(bar.sy,1,"search keeps native height");near(bar.alpha,.8f,"search preserves native opacity");
            beyond|=bar.y-13+parent<-.05f;
        }
        check(beyond,"search crosses its target and rebounds with the icons");clock.end();
        near(bar.y,13,"search lands at its original Y");check(!entrance.active(),"shared clock releases after search and icons land");
        for(int condition=0;condition<5;condition++){
            row=row(4);bar=new View();bar.y=17;entrance=new DockIconEntrance(new Random(8));
            entrance.update(row,1,DockEdge.BOTTOM,36,180,false,bar);entrance.release();entrance.update(row,.7f,DockEdge.BOTTOM,36,180,false,bar);clock=latest();clock.sample(90);
            if(condition==0)entrance.reset();
            if(condition==1){bar.shown=false;clock.sample(100);}
            if(condition==2){bar.attached=false;clock.sample(100);}
            if(condition==3)entrance.update(row,.8f,DockEdge.BOTTOM,36,100,false,null);
            if(condition==4)entrance.update(row,.8f,DockEdge.RIGHT,36,100,true,null);
            check(clock.cancelled && clock.updates.isEmpty(),"hide/exit/rotation cancels search and icon clock together");
            clock.end();near(bar.y,17,"cancelled search cannot retain an old offset");
            for(View icon:row.children)near(icon.y,0,"search cancellation also restores all icons");
        }
        row=row(0);bar=new View();entrance=new DockIconEntrance(new Random(9));
        entrance.update(row,1,DockEdge.BOTTOM,36,180,false,bar);entrance.release();entrance.update(row,.7f,DockEdge.BOTTOM,36,180,false,bar);
        clock=latest();check(clock.duration==450,"search works before suggestions load without a separate clock");
        entrance.update(row,1,DockEdge.BOTTOM,36,0,false,bar);clock.sample(390);check(bar.y<0,"search-only reveal retains overshoot");clock.end();near(bar.y,0,"search-only reveal settles");
    }

    private static void releaseChecks(){
        for(DockEdge edge:DockEdge.values()) {
            // Different start times must be visible on screen even while the
            // entire row reaches its endpoint much earlier than the icons.
            ViewGroup row=row(4);DockIconEntrance entrance=new DockIconEntrance(new Random(19));
            entrance.update(row,1,edge,36,180,false);int before=ValueAnimator.starts.size();
            check(ValueAnimator.starts.size()==before,"intent/held entry has no release clock");
            entrance.release();entrance.update(row,.7f,edge,36,180,false);
            check(ValueAnimator.starts.size()==before+1,"release starts one shared clock");ValueAnimator clock=latest();
            check(clock.duration==495,"four icons use a 45ms total stagger and 450ms individual flights");
            for(View icon:row.children){near(icon.x,0,"no jump on release X");near(icon.y,0,"no jump on release Y");near(icon.alpha,1,"visible icons are never hidden/restarted");}
            long[] first=new long[]{-1,-1,-1,-1};boolean[] rebound=new boolean[4];
            for(int ms=5;ms<=clock.getDuration();ms+=5){
                clock.sample(ms);
                float parent=Math.max(0,180*(1-ms/120f));
                entrance.update(row,1,edge,36,parent,false); // row reaches endpoint at 120ms
                for(int i=0;i<4;i++){
                    View icon=row.getChildAt(i);float outward=icon.x*edge.outwardX+icon.y*edge.outwardY+parent;
                    if(outward<179.99f && first[i]<0)first[i]=ms;
                    rebound[i]|=outward<-.05f;
                    check(Float.isFinite(outward) && outward>=-16.201f && outward<=180.001f,"screen-space flight and overshoot stay bounded");
                    near(icon.sx,1,"fully sized icons do not pulse scale");
                    near(icon.alpha,1,"release does not blink visible icons");
                }
            }
            HashSet<Long> times=new HashSet<>();
            for(int i=0;i<4;i++){times.add(first[i]);check(first[i]>=0 && rebound[i],"each icon travels past its target before rebounding");}
            check(times.size()==4,"all four actual screen positions begin moving at distinct stagger times");
            clock.end();for(View icon:row.children){near(icon.x,0,"release endpoint X");near(icon.y,0,"release endpoint Y");near(icon.sx,1,"release endpoint scale");}
            entrance.release();entrance.update(row,1,edge,36);check(ValueAnimator.starts.size()==before+1,"repeat commit/refresh cannot replay release");
        }
        // A short release owns its pose immediately, before the row reaches halfway.
        ViewGroup row=row(4);DockIconEntrance entrance=new DockIconEntrance(new Random(8));
        entrance.update(row,.1f,DockEdge.BOTTOM,36);int before=ValueAnimator.starts.size();entrance.release();
        float[] y=new float[4],scale=new float[4],alpha=new float[4];
        for(int i=0;i<4;i++){View icon=row.getChildAt(i);y[i]=icon.y;scale[i]=icon.sy;alpha[i]=icon.alpha;}
        entrance.update(row,.1f,DockEdge.BOTTOM,36);ValueAnimator clock=latest();
        check(ValueAnimator.starts.size()==before+1,"short release clock starts at the actual release frame");
        for(int i=0;i<4;i++){View icon=row.getChildAt(i);near(icon.y,y[i],"partly revealed icon preserves actual Y");near(icon.sy,scale[i],"partly revealed icon preserves scale");near(icon.alpha,alpha[i],"partly revealed icon preserves opacity");}
        clock.sample(100);float held=row.getChildAt(0).y;entrance.update(row,1,DockEdge.BOTTOM,36);
        near(row.getChildAt(0).y,held,"parent finish cannot compress remaining icon animation");clock.end();
        for(View icon:row.children){near(icon.y,0,"short release settles");near(icon.sy,1,"short release restores size");near(icon.alpha,1,"short release restores alpha");}

        // Detach, hidden windows, orientation and rebind stop the bounded animation.
        for(int condition=0;condition<5;condition++){
            row=row(4);entrance=new DockIconEntrance(new Random(9));entrance.update(row,1,DockEdge.BOTTOM,36);entrance.release();entrance.update(row,1,DockEdge.BOTTOM,36);clock=latest();clock.sample(80);
            View removed=row.getChildAt(3);
            if(condition==0)entrance.reset();
            if(condition==1){row.shown=false;clock.sample(100);}
            if(condition==2){row.attached=false;clock.sample(100);}
            if(condition==3)entrance.update(row,1,DockEdge.RIGHT,36);
            if(condition==4){row.children.remove(3);entrance.update(row,1,DockEdge.BOTTOM,36);}
            check(clock.cancelled && clock.updates.isEmpty() && clock.listeners.isEmpty(),"cancel releases listeners and clock");
            clock.end();near(removed.y,0,"stale animation never writes removed view");
            for(View icon:row.children){near(icon.y,0,"cleanup restores current icons");near(icon.sx,1,"cleanup restores scale");}
        }
        row=row(4);row.getChildAt(0).x=12;row.getChildAt(0).sy=.8f;
        entrance=new DockIconEntrance(new Random(3));entrance.update(row,1,DockEdge.BOTTOM,36);entrance.release();entrance.update(row,1,DockEdge.BOTTOM,36);latest().sample(90);entrance.reset();
        near(row.getChildAt(0).x,12,"interrupted release preserves native translation");near(row.getChildAt(0).sy,.8f,"interrupted release preserves native scale");

        // A fully revealed portrait icon is already at its target: never replay a hop.
        row=row(4);entrance=new DockIconEntrance(new Random(5));entrance.update(row,1,DockEdge.BOTTOM,36);
        entrance.release();entrance.update(row,1,DockEdge.BOTTOM,36);clock=latest();clock.sample(150);
        for(View icon:row.children){near(icon.y,0,"landed portrait icons are not bounced again");near(icon.sy,1,"landed icons never pulse scale");}clock.end();

        // Landscape keeps the final physical landing distance until ACTION_UP.
        row=row(4);entrance=new DockIconEntrance(new Random(4));before=ValueAnimator.starts.size();
        entrance.update(row,1,DockEdge.RIGHT,36,0,true);
        for(View icon:row.children)near(icon.x,32.4f,"landscape emerged icon reserves final flight distance");
        check(ValueAnimator.starts.size()==before,"landscape reservation does not autoplay");
        entrance.release();entrance.update(row,1,DockEdge.RIGHT,36,0,true);clock=latest();clock.sample(0);
        for(View icon:row.children)near(icon.x,32.4f,"landscape release preserves starting screen position");
        clock.sample(390);boolean over=false;for(View icon:row.children)over|=icon.x<0;check(over,"landscape icon crosses target before returning");clock.end();
        for(View icon:row.children){near(icon.x,0,"landscape final position");near(icon.sx,1,"landscape has no scale pulse");}

        // A slower native row clock cannot move the already landed icons again.
        row=row(4);entrance=new DockIconEntrance(new Random(4));entrance.update(row,1,DockEdge.BOTTOM,36,180,false);
        entrance.release();entrance.update(row,.7f,DockEdge.BOTTOM,36,180,false);clock=latest();
        entrance.update(row,.8f,DockEdge.BOTTOM,36,70,false);clock.end();
        for(View icon:row.children)near(icon.y+70,0,"finished icon remains at target with slower parent");
        entrance.update(row,.9f,DockEdge.BOTTOM,36,30,false);for(View icon:row.children)near(icon.y+30,0,"remaining row motion is compensated without a new clock");
        entrance.update(row,1,DockEdge.BOTTOM,36,0,false);for(View icon:row.children)near(icon.y,0,"parent endpoint releases compensation cleanly");

        // At 120Hz the old clipped curve could freeze at its cap for many
        // samples, then suddenly move again. The new path must stay continuous.
        row=row(1);int[] finished={0};entrance=new DockIconEntrance(new Random(1),()->finished[0]++);
        entrance.update(row,1,DockEdge.BOTTOM,36,300,false);entrance.release();entrance.update(row,.6f,DockEdge.BOTTOM,36,300,false);
        clock=latest();entrance.update(row,1,DockEdge.BOTTOM,36,0,false);float previous=row.getChildAt(0).y;
        clock.sample(8);float firstStep=previous-row.getChildAt(0).y;check(firstStep>0 && firstStep<1,"release begins smoothly without a 40px first step");
        int paused=0,longestPause=0;float lowest=0;
        previous=row.getChildAt(0).y;
        for(int ms=16;ms<=clock.getDuration();ms+=8){
            clock.sample(ms);float current=row.getChildAt(0).y;lowest=Math.min(lowest,current);
            if(Math.abs(current-previous)<.0001f && current<-1)paused++;else paused=0;
            longestPause=Math.max(longestPause,paused);previous=current;
        }
        check(lowest<-15 && lowest>=-16.201f,"overshoot amplitude is bounded without clipping the sampled position");
        check(longestPause<=1,"no multi-frame overshoot plateau");
        check(entrance.active() && finished[0]==0,"completion waits for the real animator endpoint");
        clock.end();check(!entrance.active() && finished[0]==1,"one successful release resumes deferred work exactly once");
        entrance.release();entrance.update(row,1,DockEdge.BOTTOM,36);check(finished[0]==1,"repeated commit does not repeat completion");
        entrance.reset();entrance.update(row,.6f,DockEdge.BOTTOM,36);entrance.release();entrance.update(row,.6f,DockEdge.BOTTOM,36);clock=latest();clock.sample(90);entrance.reset();clock.end();
        check(!entrance.active() && finished[0]==1,"cancelled flight never resumes work through stale completion");
    }

    private static void handoffChecks(){
        for(DockEdge edge:DockEdge.values()){
            ViewGroup row=row(4);View bar=new View();bar.x=9;bar.y=13;
            DockIconEntrance entrance=new DockIconEntrance(new Random(5));
            entrance.update(row,.15f,edge,36,500,false,bar);
            float[] x=new float[4],y=new float[4];
            for(int i=0;i<4;i++){x[i]=row.getChildAt(i).x+edge.outwardX*500;y[i]=row.getChildAt(i).y+edge.outwardY*500;}
            float barX=bar.x+edge.outwardX*500,barY=bar.y+edge.outwardY*500;
            int before=ValueAnimator.starts.size();entrance.captureRelease(row,bar,edge,500);
            // Native target selection is deferred and has already advanced the parent.
            entrance.update(row,.4f,edge,36,350,false,bar);
            check(ValueAnimator.starts.size()==before,"late native target does not start speculative animation");
            for(int i=0;i<4;i++){near(row.getChildAt(i).x+edge.outwardX*350,x[i],"pending handoff preserves released screen X");near(row.getChildAt(i).y+edge.outwardY*350,y[i],"pending handoff preserves released screen Y");}
            near(bar.x+edge.outwardX*350,barX,"pending handoff preserves search X");near(bar.y+edge.outwardY*350,barY,"pending handoff preserves search Y");
            entrance.release();entrance.update(row,.48f,edge,36,310,false,bar);ValueAnimator clock=latest();
            check(ValueAnimator.starts.size()==before+1,"confirmed release starts without waiting for midpoint");
            for(int i=0;i<4;i++){near(row.getChildAt(i).x+edge.outwardX*310,x[i],"first released frame X is continuous");near(row.getChildAt(i).y+edge.outwardY*310,y[i],"first released frame Y is continuous");}
            near(bar.x+edge.outwardX*310,barX,"search first frame X continuous");near(bar.y+edge.outwardY*310,barY,"search first frame Y continuous");
            clock.sample(0);entrance.update(row,.75f,edge,36,90,false,bar);
            for(int i=0;i<4;i++){near(row.getChildAt(i).x+edge.outwardX*90,x[i],"same-time parent callback cannot jump X");near(row.getChildAt(i).y+edge.outwardY*90,y[i],"same-time parent callback cannot jump Y");}
            entrance.update(row,1,edge,36,0,false,bar);clock.end();
            for(View icon:row.children){near(icon.x,0,"handoff restores icon X");near(icon.y,0,"handoff restores icon Y");}
            near(bar.x,9,"handoff restores search X");near(bar.y,13,"handoff restores search Y");
        }
        ViewGroup row=row(4);DockIconEntrance entrance=new DockIconEntrance(new Random(8));View bar=new View();
        entrance.update(row,.1f,DockEdge.BOTTOM,36,500,false,bar);entrance.captureRelease(row,bar,DockEdge.BOTTOM,500);
        entrance.update(row,.3f,DockEdge.BOTTOM,36,300,false,bar);entrance.cancelPendingRelease();
        check(!entrance.active(),"non-RECENTS target discards pending release without a clock");
        for(View icon:row.children)near(icon.y,0,"cancelled pending release clears icon compensation");near(bar.y,0,"cancelled pending release clears search compensation");
    }
}
