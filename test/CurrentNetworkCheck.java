package dev.pixelsuite.network;

/** Real registration versus display overrides, without loading Android stub methods. */
public final class CurrentNetworkCheck {
    private static int checks;
    private static void check(String expected, boolean airplane, int service, boolean registered,
                              int data, int voice, int display, int override) {
        checks++;
        String actual = CurrentNetwork.label(airplane, service, registered, data, voice, display, override);
        if (!expected.equals(actual)) throw new AssertionError(checks + ": expected " + expected + ", got " + actual);
    }

    public static void main(String[] args) {
        check("5G", false, 0, true, 20, 20, 20, 0); // SA
        check("5G", false, 0, true, 13, 13, 13, 3); // NSA still has an LTE base
        check("5G", false, 0, true, 13, 13, 13, 4); // older mmWave indication
        check("5G+", false, 0, true, 13, 13, 13, 5);
        check("5G+", false, 0, true, 20, 20, 20, 5);
        check("4G+", false, 0, true, 13, 13, 13, 1);
        check("4G+", false, 0, true, 13, 13, 13, 2);
        check("4G+", false, 0, true, 19, 13, 0, 0);
        check("4G", false, 0, true, 13, 3, 13, 0);
        check("3G", false, 0, true, 3, 13, 13, 3); // stale 5G display must not override new 3G
        for (int type : new int[] {3, 5, 6, 8, 9, 10, 12, 14, 15, 17})
            check("3G", false, 0, true, type, 0, type, 0);
        for (int type : new int[] {1, 2, 4, 7, 11, 16})
            check("2G", false, 0, true, type, 0, type, 0);
        check("飞行模式", true, 0, true, 20, 20, 20, 5);
        check("无线电关闭", false, 3, false, 20, 20, 20, 5);
        check("无服务", false, 1, false, 20, 20, 20, 5);
        check("仅限紧急呼叫", false, 2, false, 20, 20, 20, 5);
        check("5G", false, 1, true, 20, 0, 20, 0); // data-only registration
        check("3G", false, 0, false, 0, 3, 13, 3); // voice-only / data disabled
        check("4G", false, 0, false, 18, 13, 13, 0); // IWLAN isn't the cellular RAT
        check("未知制式", false, -1, false, 0, 0, 0, 0);
        check("4G", false, 0, true, 13, 13, 20, 5); // mismatched NR display
        System.out.println("Current network checks passed: " + checks);
    }
}
