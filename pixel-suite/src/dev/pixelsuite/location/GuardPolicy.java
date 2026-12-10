package dev.pixelsuite.location;

/** Pure policy: selects existing observations; never invents or remembers a coordinate. */
public final class GuardPolicy {
    public static final int KEEP = 0, USE_CELL = 1, DROP_WIFI = 2;
    public static final class Point {
        public final double latitude, longitude, accuracy;
        public final long ageMs;
        public Point(double latitude, double longitude, double accuracy, long ageMs) {
            this.latitude=latitude;this.longitude=longitude;this.accuracy=accuracy;this.ageMs=ageMs;
        }
        public boolean valid() {
            return Double.isFinite(latitude)&&Double.isFinite(longitude)&&Double.isFinite(accuracy)
                &&Math.abs(latitude)<=90&&Math.abs(longitude)<=180&&accuracy>0;
        }
    }
    public static final class Decision {
        public final int action;
        public final String reason;
        Decision(int action,String reason){this.action=action;this.reason=reason;}
    }
    private static final Decision UNCHANGED=new Decision(KEEP,"unchanged");
    public static boolean recent(Point p,double maxAccuracy) {
        return p!=null&&p.valid()&&p.accuracy<=maxAccuracy&&p.ageMs>=0&&p.ageMs<=120000;
    }
    public static double distance(Point a,Point b) {
        double r1=Math.toRadians(a.latitude),r2=Math.toRadians(b.latitude);
        double d1=r2-r1,d2=Math.toRadians(b.longitude-a.longitude);
        double h=Math.sin(d1/2)*Math.sin(d1/2)+Math.cos(r1)*Math.cos(r2)*Math.sin(d2/2)*Math.sin(d2/2);
        return 6371008.8*2*Math.asin(Math.sqrt(Math.max(0,Math.min(1,h))));
    }
    /** Deliberately generous envelope, not a national border or a position substitute. */
    public static boolean withinChinaEnvelope(Point p) {
        return p.latitude>=0&&p.latitude<=56&&p.longitude>=70&&p.longitude<=140;
    }
    public static Decision evaluate(Point wifi,Point cell,Point gps,int currentNetworkMcc) {
        if(wifi==null)return UNCHANGED;
        if(!wifi.valid())return new Decision(DROP_WIFI,"invalid_wifi_position");
        boolean china=currentNetworkMcc==460||currentNetworkMcc==461;
        boolean goodCell=recent(cell,30000)&&(!china||withinChinaEnvelope(cell));
        if(recent(gps,200)) {
            double tolerance=Math.max(5000,10*(gps.accuracy+wifi.accuracy));
            if(distance(wifi,gps)<=tolerance)return UNCHANGED;
            if(goodCell&&distance(cell,gps)<=Math.max(10000,10*(cell.accuracy+gps.accuracy)))
                return new Decision(USE_CELL,"wifi_conflicts_with_gps_and_cell");
            return new Decision(DROP_WIFI,"wifi_conflicts_with_fresh_gps");
        }
        if(goodCell&&distance(wifi,cell)>Math.max(200000,10*(wifi.accuracy+cell.accuracy)))
            return new Decision(USE_CELL,"wifi_cell_intercontinental_conflict");
        if(china&&!withinChinaEnvelope(wifi))
            return new Decision(goodCell?USE_CELL:DROP_WIFI,"foreign_wifi_on_china_mobile_network");
        return UNCHANGED;
    }

    /** Network positioning is cellular only. GPS remains with GMS' native fused provider. */
    public static Decision cellularOnly(Point cell) {
        return recent(cell, 30000)
                ? new Decision(USE_CELL, "cellular_only")
                : new Decision(DROP_WIFI, "cellular_only_waiting_for_cell");
    }
    private GuardPolicy(){}
}
