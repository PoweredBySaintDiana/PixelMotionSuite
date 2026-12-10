package dev.pixelsuite.status;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import java.io.FileOutputStream;
import java.lang.reflect.*;

public final class StatusAssetsDeviceTest {
    private static Bitmap raster(Drawable icon) {
        Bitmap result = Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888);
        icon.setBounds(0,0,72,72); icon.draw(new Canvas(result));
        return result;
    }
    public static void main(String[] args)throws Exception {
        if(android.os.Looper.myLooper()==null)android.os.Looper.prepareMainLooper();
        Class<?> thread=Class.forName("android.app.ActivityThread");
        Object main=thread.getMethod("systemMain").invoke(null);
        Context context=(Context)thread.getMethod("getSystemContext").invoke(main);
        context=context.createPackageContext("com.android.systemui",Context.CONTEXT_IGNORE_SECURITY);
        try { render(context,args[0]); }
        catch (Throwable error) { error.printStackTrace(System.err); System.exit(1); }
    }
    static void render(Context context,String output)throws Exception {
        // Hold oppositely tinted instances alive simultaneously. Merely drawing
        // each immediately after creation cannot detect shared ConstantState.
        Drawable[] black = new Drawable[6];
        Bitmap[] before = new Bitmap[6];
        for (int i=0;i<black.length;i++) {
            black[i] = StatusIconAssets.signal(context);
            black[i].setLevel((i%5)|5<<8|(i==5?2<<16:0));
            black[i].setTintList(android.content.res.ColorStateList.valueOf(Color.BLACK));
            before[i] = raster(black[i]);
        }
        Drawable[] white = new Drawable[6];
        Bitmap[] whiteBefore = new Bitmap[6];
        for (int i=0;i<white.length;i++) {
            white[i] = StatusIconAssets.signal(context);
            white[i].setLevel((i%5)|5<<8|(i==5?2<<16:0));
            white[i].setTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
            whiteBefore[i] = raster(white[i]);
        }
        for (int i=0;i<black.length;i++) {
            if (!before[i].sameAs(raster(black[i])))
                throw new AssertionError("Keyguard tint changed shade signal at level " + i);
            black[i].setTintList(android.content.res.ColorStateList.valueOf(0xff123456));
        }
        for (int i=0;i<white.length;i++)
            if (!whiteBefore[i].sameAs(raster(white[i])))
                throw new AssertionError("Shade tint changed keyguard signal at level " + i);
        System.out.println("PASS 12 simultaneous original signal tint/state isolation checks");
        // The old adapter cleared an absent color filter on each tint update.
        // That marks LevelListDrawable's container as filtered, so switching a
        // level silently stops propagating its tint to the next vector child.
        int levelChecks = 0;
        for (int color : new int[]{Color.BLACK,Color.WHITE,0xff123456}) {
            Drawable actual = StatusIconAssets.signal(context);
            actual.setLevel(0 | 5<<8);
            StatusIconTint.apply(actual, android.content.res.ColorStateList.valueOf(color));
            for (int level : new int[]{1,2,3,4,0,3,1}) {
                actual.setLevel(level | 5<<8);
                Drawable expected = StatusIconAssets.signal(context);
                expected.setLevel(level | 5<<8);
                expected.setTintList(android.content.res.ColorStateList.valueOf(color));
                if (!raster(expected).sameAs(raster(actual)))
                    throw new AssertionError("Tint lost after level change: " + level + "/" + Integer.toHexString(color));
                levelChecks++;
            }
        }
        System.out.println("PASS " + levelChecks + " production tint / original Q signal level-change renders");
        if ("--isolation".equals(output)) return;
        Bitmap bitmap=Bitmap.createBitmap(1120,520,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);canvas.drawColor(Color.rgb(230,230,235));
        Paint text=new Paint(3);text.setColor(Color.BLACK);text.setTextSize(22);
        int[] levels={0,5,15,50,100};
        for(int row=0;row<4;row++)for(int col=0;col<5;col++) {
            int foreground=row%2==0?Color.BLACK:Color.WHITE;
            Paint background=new Paint();background.setColor(row%2==0?Color.WHITE:0xff222222);
            int x=col*220,y=row*105;
            canvas.drawRect(x,y,x+215,y+100,background);
            Drawable battery=StatusIconAssets.battery(context,foreground);
            StatusIconAssets.setBattery(battery,levels[col],row==2,row==3,foreground,0x4d888888);
            canvas.save();canvas.translate(x+14,y+14);battery.setBounds(0,0,36,60);battery.draw(canvas);canvas.restore();
            Drawable signal=StatusIconAssets.signal(context);signal.setTint(foreground);
            signal.setLevel(col|5<<8|(row==3?2<<16:0));canvas.save();canvas.translate(x+95,y+10);signal.setBounds(0,0,70,70);signal.draw(canvas);canvas.restore();
            canvas.drawText(""+levels[col],x+175,y+45,text);
        }
        try(FileOutputStream out=new FileOutputStream(output)){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}
        System.out.println("PASS actual Q drawable construction and rendering: 20 battery/signal combinations");
    }
}
