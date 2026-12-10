package dev.pixelsuite.status;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Explicit semantic matches: newer statuses without a Q counterpart keep their icon. */
final class StatusIconMapping {
    private static final Set<String> STATUS = new HashSet<>(Arrays.asList(
        "stat_sys_airplane_mode","stat_sys_alarm","stat_sys_alarm_dim","stat_sys_branded_vpn",
        "stat_sys_camera","stat_sys_cast","stat_sys_data_bluetooth_connected","stat_sys_data_saver",
        "stat_sys_dnd","stat_sys_ethernet","stat_sys_ethernet_fully","stat_sys_headset","stat_sys_headset_mic",
        "stat_sys_hotspot","stat_sys_location","stat_sys_managed_profile_status","stat_sys_mic_none",
        "stat_sys_ringer_silent","stat_sys_ringer_vibrate","stat_sys_roaming","stat_sys_rotate_landscape",
        "stat_sys_rotate_portrait","stat_sys_sensors_off","stat_sys_tty_mode","stat_sys_vpn_ic"));
    private static final Set<String> DATA = new HashSet<>(Arrays.asList(
        "ic_1x_mobiledata","ic_3g_mobiledata","ic_4g_mobiledata","ic_4g_plus_mobiledata",
        "ic_lte_mobiledata","ic_lte_plus_mobiledata","ic_5g_mobiledata","ic_5g_e_mobiledata",
        "ic_5g_plus_mobiledata","ic_g_mobiledata","ic_e_mobiledata","ic_h_mobiledata","ic_h_plus_mobiledata"));

    static String traditional(String name) {
        if(STATUS.contains(name))return "qstatus_"+name;
        if("stat_sys_roaming_updated".equals(name))return "qstatus_stat_sys_roaming";
        return null;
    }
    static String network(String name) {
        String base=name.endsWith("_updated")?name.substring(0,name.length()-8):name;
        if(DATA.contains(base))return "qstatus_"+base;
        if("ic_4g_lte_mobiledata".equals(base))return "qstatus_ic_lte_mobiledata";
        if("ic_4g_lte_plus_mobiledata".equals(base))return "qstatus_ic_lte_plus_mobiledata";
        if("ic_5g_plus_mobiledata_default".equals(base))return "qstatus_ic_5g_plus_mobiledata";
        if(base.matches("ic_wifi_[0-3](?:_error)?")) {
            int level=base.charAt(8)-'0';
            level=Math.round(level*4f/3f);
            return (base.endsWith("_error")?"qstatus_ic_qs_wifi_":"qframework_ic_wifi_signal_")+level;
        }
        if(base.matches("ic_wifi_signal_[0-4]"))return "qframework_"+base;
        if(base.matches("ic_qs_wifi_[0-4]"))return "qstatus_"+base;
        if("ic_wifi_off".equals(base)||"ic_qs_wifi_disconnected".equals(base))return "qstatus_ic_qs_wifi_disconnected";
        return traditional(name);
    }
}
