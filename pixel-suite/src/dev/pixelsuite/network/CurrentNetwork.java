package dev.pixelsuite.network;

import android.telephony.ServiceState;
import android.telephony.TelephonyDisplayInfo;
import android.telephony.TelephonyManager;

/** Current cellular indication, independent of the allowed-network policy. */
final class CurrentNetwork {
    private CurrentNetwork() {}

    static String label(boolean airplane, int serviceState, boolean packetRegistered,
                        int dataType, int voiceType, int displayType, int overrideType) {
        if (airplane) return "飞行模式";
        if (serviceState == ServiceState.STATE_POWER_OFF) return "无线电关闭";
        if (!packetRegistered && serviceState != -1 && serviceState != ServiceState.STATE_IN_SERVICE)
            return serviceState == ServiceState.STATE_EMERGENCY_ONLY ? "仅限紧急呼叫" : "无服务";

        int type = cellular(dataType) ? dataType : voiceType;
        if (!cellular(type) && serviceState == ServiceState.STATE_IN_SERVICE) type = displayType;
        // Only use overrides for the same base technology. A queued/stale LTE/NR display
        // event must not turn a new 3G registration or an out-of-service SIM into 5G.
        boolean matchingDisplay = type == displayType;
        if (type == TelephonyManager.NETWORK_TYPE_NR) {
            return matchingDisplay && overrideType == TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED
                    ? "5G+" : "5G";
        }
        if (type == TelephonyManager.NETWORK_TYPE_LTE || type == 19 /* legacy LTE_CA */) {
            if (matchingDisplay) {
                switch (overrideType) {
                    case TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA:
                    case TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_NSA_MMWAVE: return "5G";
                    case TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_NR_ADVANCED: return "5G+";
                    case TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_LTE_CA:
                    case TelephonyDisplayInfo.OVERRIDE_NETWORK_TYPE_LTE_ADVANCED_PRO: return "4G+";
                    default: break;
                }
            }
            return type == 19 ? "4G+" : "4G";
        }
        switch (type) {
            case TelephonyManager.NETWORK_TYPE_GPRS:
            case TelephonyManager.NETWORK_TYPE_EDGE:
            case TelephonyManager.NETWORK_TYPE_CDMA:
            case TelephonyManager.NETWORK_TYPE_1xRTT:
            case TelephonyManager.NETWORK_TYPE_IDEN:
            case TelephonyManager.NETWORK_TYPE_GSM: return "2G";
            case TelephonyManager.NETWORK_TYPE_UMTS:
            case TelephonyManager.NETWORK_TYPE_EVDO_0:
            case TelephonyManager.NETWORK_TYPE_EVDO_A:
            case TelephonyManager.NETWORK_TYPE_EVDO_B:
            case TelephonyManager.NETWORK_TYPE_HSDPA:
            case TelephonyManager.NETWORK_TYPE_HSUPA:
            case TelephonyManager.NETWORK_TYPE_HSPA:
            case TelephonyManager.NETWORK_TYPE_HSPAP:
            case TelephonyManager.NETWORK_TYPE_EHRPD:
            case TelephonyManager.NETWORK_TYPE_TD_SCDMA: return "3G";
            default: return "未知制式";
        }
    }

    private static boolean cellular(int type) {
        return type != TelephonyManager.NETWORK_TYPE_UNKNOWN && type != TelephonyManager.NETWORK_TYPE_IWLAN;
    }
}
