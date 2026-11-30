package dev.pixelmotion.a10.recents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.PowerManager;
import android.view.View;

/** Screen events gate maintenance work; animation clocks never use this gate. */
final class VisibleWork {
    private final Context context;
    private final PowerManager power;
    private final Runnable changed;
    private boolean registered;
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { changed.run(); }
    };

    VisibleWork(Context context, Runnable changed) {
        this.context = context;
        power = context.getSystemService(PowerManager.class);
        this.changed = changed;
    }

    boolean visible(View view) {
        return view != null && view.getWindowToken() != null && view.isShown()
                && view.getWindowVisibility() == View.VISIBLE
                && power != null && power.isInteractive();
    }

    void start() {
        if (registered) return;
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_USER_PRESENT);
        context.registerReceiver(receiver, filter);
        registered = true;
    }

    void stop() {
        if (!registered) return;
        context.unregisterReceiver(receiver);
        registered = false;
    }
}
