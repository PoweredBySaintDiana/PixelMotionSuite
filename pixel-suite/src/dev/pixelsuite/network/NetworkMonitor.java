package dev.pixelsuite.network;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.provider.Settings;
import android.telephony.AccessNetworkConstants;
import android.telephony.NetworkRegistrationInfo;
import android.telephony.ServiceState;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyDisplayInfo;
import android.telephony.TelephonyManager;

import java.util.List;
import java.util.concurrent.Executor;

/** All state and callbacks are serialized on the controller's radio worker. No polling. */
final class NetworkMonitor {
    interface Listener {
        void onNetworkChanged(int subId, String label);
        void onSubscriptionsChanged();
    }

    private static final String DEFAULT_DATA_CHANGED = "android.intent.action.ACTION_DEFAULT_DATA_SUBSCRIPTION_CHANGED";
    private static final String SIM_STATE_CHANGED = "android.intent.action.SIM_STATE_CHANGED";
    private final Context context;
    private final Executor executor;
    private final Listener listener;
    private final SubscriptionManager subscriptions;
    private boolean running;
    private int subId = SubscriptionManager.INVALID_SUBSCRIPTION_ID;
    private TelephonyManager telephony;
    private RadioCallback callback;
    private BroadcastReceiver receiver;
    private SubscriptionManager.OnSubscriptionsChangedListener subscriptionListener;
    private ServiceState service;
    private TelephonyDisplayInfo display;
    private int fallbackData, fallbackVoice;

    NetworkMonitor(Context context, Executor executor, Listener listener) {
        this.context = context; this.executor = executor; this.listener = listener;
        subscriptions = context.getSystemService(SubscriptionManager.class);
    }

    void start() {
        if (running) return;
        running = true;
        BroadcastReceiver currentReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent intent) {
                executor.execute(() -> {
                    if (!running || receiver != this) return;
                    publish();
                    if (!Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) listener.onSubscriptionsChanged();
                });
            }
        };
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED);
            filter.addAction(DEFAULT_DATA_CHANGED);
            filter.addAction(SIM_STATE_CHANGED);
            receiver = currentReceiver;
            if (Build.VERSION.SDK_INT >= 33)
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            else context.registerReceiver(receiver, filter);
        } catch (Throwable error) { receiver = null; SystemUiHook.log(error); }
        if (subscriptions != null) {
            try {
                subscriptionListener = new SubscriptionManager.OnSubscriptionsChangedListener() {
                    @Override public void onSubscriptionsChanged() {
                        if (running && subscriptionListener == this) listener.onSubscriptionsChanged();
                    }
                };
                subscriptions.addOnSubscriptionsChangedListener(executor, subscriptionListener);
            }
            catch (Throwable error) { subscriptionListener = null; SystemUiHook.log(error); }
        }
        select(subId);
    }

    void select(int id) {
        if (subId == id && callback != null) return;
        unbind();
        subId = id;
        if (!running) return;
        if (SubscriptionManager.isValidSubscriptionId(id)) {
            try {
                TelephonyManager base = context.getSystemService(TelephonyManager.class);
                if (base == null) throw new IllegalStateException("系统未提供蜂窝网络服务");
                telephony = base.createForSubscriptionId(id);
                try { service = telephony.getServiceState(); }
                catch (Throwable error) { SystemUiHook.log(error); }
                try { fallbackData = telephony.getDataNetworkType(); fallbackVoice = telephony.getVoiceNetworkType(); }
                catch (Throwable error) { SystemUiHook.log(error); }
                RadioCallback next = new RadioCallback();
                callback = next;
                telephony.registerTelephonyCallback(executor, next);
            } catch (Throwable error) { unbind(); SystemUiHook.log(error); }
        }
        publish();
    }

    void stop() {
        running = false;
        unbind();
        if (receiver != null) {
            try { context.unregisterReceiver(receiver); }
            catch (Throwable error) { SystemUiHook.log(error); }
            receiver = null;
        }
        if (subscriptionListener != null && subscriptions != null) {
            try { subscriptions.removeOnSubscriptionsChangedListener(subscriptionListener); }
            catch (Throwable error) { SystemUiHook.log(error); }
            subscriptionListener = null;
        }
    }

    private void unbind() {
        RadioCallback old = callback; callback = null;
        if (old != null && telephony != null) {
            try { telephony.unregisterTelephonyCallback(old); }
            catch (Throwable error) { SystemUiHook.log(error); }
        }
        telephony = null; service = null; display = null; fallbackData = 0; fallbackVoice = 0;
    }

    private void publish() {
        if (!running) return;
        try {
            boolean airplane = Settings.Global.getInt(context.getContentResolver(), Settings.Global.AIRPLANE_MODE_ON, 0) != 0;
            if (!SubscriptionManager.isValidSubscriptionId(subId)) {
                listener.onNetworkChanged(subId, airplane ? "飞行模式" : "无 SIM");
                return;
            }
            int data = service == null ? fallbackData : TelephonyManager.NETWORK_TYPE_UNKNOWN;
            int voice = fallbackVoice;
            boolean packetRegistered = false;
            if (service != null) {
                List<NetworkRegistrationInfo> entries = service.getNetworkRegistrationInfoList();
                for (NetworkRegistrationInfo entry : entries) {
                    if (entry.getTransportType() != AccessNetworkConstants.TRANSPORT_TYPE_WWAN || !entry.isRegistered()) continue;
                    if ((entry.getDomain() & NetworkRegistrationInfo.DOMAIN_PS) != 0) {
                        packetRegistered = true; data = entry.getAccessNetworkTechnology();
                    }
                    if ((entry.getDomain() & NetworkRegistrationInfo.DOMAIN_CS) != 0)
                        voice = entry.getAccessNetworkTechnology();
                }
            }
            listener.onNetworkChanged(subId, CurrentNetwork.label(airplane,
                    service == null ? -1 : service.getState(), packetRegistered, data, voice,
                    display == null ? 0 : display.getNetworkType(),
                    display == null ? 0 : display.getOverrideNetworkType()));
        } catch (Throwable error) {
            listener.onNetworkChanged(subId, "读取失败"); SystemUiHook.log(error);
        }
    }

    private final class RadioCallback extends TelephonyCallback implements
            TelephonyCallback.DisplayInfoListener, TelephonyCallback.ServiceStateListener,
            TelephonyCallback.DataConnectionStateListener {
        private boolean current() { return running && callback == this; }

        @Override public void onDisplayInfoChanged(TelephonyDisplayInfo value) {
            if (!current()) return;
            display = value; publish();
        }

        @Override public void onServiceStateChanged(ServiceState value) {
            if (!current()) return;
            service = value; publish();
        }

        @Override public void onDataConnectionStateChanged(int state, int networkType) {
            if (!current()) return;
            fallbackData = networkType; publish();
        }
    }
}
