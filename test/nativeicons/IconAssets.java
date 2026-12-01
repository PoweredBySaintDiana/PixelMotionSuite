package dev.local.sunwindowdemo.features.iconlayers;

import android.content.*;
import android.graphics.drawable.Drawable;

/** Test-only host API. Production must reuse its host, never connect a second copy. */
public final class IconAssets {
    public static boolean ready;
    public static Drawable colored, cover;
    public static int reads;
    public static boolean ready() { return ready; }
    public static Drawable cover(Context context, String pkg, Drawable original) { reads++; return cover; }
    public static Drawable colored(Context context, String pkg) { reads++; return colored; }
    public static void connect(Context context) { throw new AssertionError("must reuse the existing host"); }
    public static final class Refresh extends BroadcastReceiver {
        @Override public void onReceive(Context c, Intent i) { }
    }
}
