package com.android.wm.shell.startingsurface;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.window.StartingWindowInfo;

/** Public shapes from the supported SystemUI; test bodies are driven through ordered hooks. */
public final class SplashscreenContentDrawer {
    public Context mContext;
    public Handler mSplashscreenWorkerHandler;
    public SplashScreenWindowAttrs mTmpAttrs=new SplashScreenWindowAttrs();
    public int mIconSize=144;
    public Object makeSplashScreenContentView(Context context,StartingWindowInfo window,int type,SplashscreenWindowCreator$$ExternalSyntheticLambda4 done) { return null; }
    public static final class SplashScreenWindowAttrs {
        public Drawable mSplashScreenIcon,mBrandingImage;
    }
    public static final class SplashViewBuilder {
        public SplashscreenContentDrawer this$0;
        public int mSuggestType=1;
        public Drawable mOverlayDrawable;
        public ActivityInfo mActivityInfo;
        public Object build() { return null; }
    }
}
