package dev.pixelsuite.status;

public final class StatusIconMappingTest {
    private static int checks;
    private static void equal(Object actual,Object expected) {
        checks++;if(expected==null?actual!=null:!expected.equals(actual))throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args) {
        for(String name:new String[]{"stat_sys_alarm","stat_sys_ringer_silent","stat_sys_data_bluetooth_connected",
                "stat_sys_dnd","stat_sys_vpn_ic","stat_sys_hotspot","stat_sys_location"})
            equal(StatusIconMapping.traditional(name),"qstatus_"+name);
        for(String name:new String[]{"stat_sys_no_internet_vpn_ic","stat_sys_screen_record","notification_chat","stat_sys_data_bluetooth_connected_battery_4"})
            equal(StatusIconMapping.traditional(name),null);
        int[] wifi={0,1,3,4};
        for(int i=0;i<4;i++) {
            equal(StatusIconMapping.network("ic_wifi_"+i),"qframework_ic_wifi_signal_"+wifi[i]);
            equal(StatusIconMapping.network("ic_wifi_"+i+"_error"),"qstatus_ic_qs_wifi_"+wifi[i]);
        }
        equal(StatusIconMapping.network("ic_wifi_connecting"),null);
        equal(StatusIconMapping.network("ic_carrier_wifi_updated"),null);
        equal(StatusIconMapping.network("ic_4g_lte_mobiledata_updated"),"qstatus_ic_lte_mobiledata");
        equal(StatusIconMapping.network("ic_5g_plus_mobiledata_default"),"qstatus_ic_5g_plus_mobiledata");
        for(String name:new String[]{"ic_g_mobiledata","ic_e_mobiledata","ic_h_mobiledata","ic_lte_plus_mobiledata","ic_5g_mobiledata"})
            equal(StatusIconMapping.network(name+"_updated"),"qstatus_"+name);
        for(int i=0;i<=4;i++)equal(StatusIconMapping.network("ic_wifi_signal_"+i),"qframework_ic_wifi_signal_"+i);
        System.out.println("PASS "+checks+" status resource mapping/state isolation checks");
    }
}
