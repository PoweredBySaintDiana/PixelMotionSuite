package dev.pixelsuite.network;

/** Offline checks for generation isolation and incomplete modem capabilities. */
public final class NetworkModesCheck {
    private static int checks;
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        long secondGeneration = 1L | 2L | 8L | 64L | 32768L;
        long lte = 1L << 12;
        long nr = 1L << 19;
        long umts = 1L << 2;
        long hspa = 1L << 9;
        long tdScdma = 1L << 16;
        check((NetworkModes.Mode.THREE_G.mask & secondGeneration) == 0, "3G must exclude 2G/1x");
        check((NetworkModes.Mode.THREE_G.mask & (lte | nr)) == 0, "3G must exclude LTE and NR");
        check(NetworkModes.Mode.FOUR_G.mask == lte, "4G must be LTE only");
        check(NetworkModes.Mode.FIVE_G.mask == (nr | lte), "NSA must retain its LTE anchor");
        check(NetworkModes.Mode.FIVE_G_SA.mask == nr, "SA-only must exclude LTE");
        check(NetworkModes.Mode.THREE_G.supportedMask(umts | hspa | lte) == (umts | hspa), "Respect modem 3G families");
        check("仅3G".equals(NetworkModes.classify(tdScdma)), "Partial 3G family must still classify as 3G");
        check(!NetworkModes.Mode.FIVE_G.supports(nr), "Do not silently turn NSA into SA-only");
        check(!NetworkModes.Mode.FIVE_G.supports(lte), "Do not silently turn NSA into LTE-only");
        check(!NetworkModes.Mode.FIVE_G_SA.supports(lte), "NR-absent modem cannot use SA-only");
        check(!NetworkModes.Mode.THREE_G.supports(lte | nr), "Do not enable absent 3G generation");
        check(!NetworkModes.Mode.FOUR_G.supports(0), "Confirmed empty capability must reject");
        check(NetworkModes.Mode.FOUR_G.supportedMask(-1) == lte, "Unknown capability must preserve request");
        check("仅4G".equals(NetworkModes.classify(1L << 18)), "Legacy LTE_CA must normalize to LTE");
        check("5G优先".equals(NetworkModes.classify(nr | lte | umts | secondGeneration)), "Mixed policy is not locked 5G");
        check("4G优先".equals(NetworkModes.classify(lte | umts | secondGeneration)), "Mixed policy is not locked LTE");
        check("仅5G".equals(NetworkModes.classify(nr)), "SA and NSA labels must differ");
        check("5G/4G".equals(NetworkModes.classify(nr | lte)), "Show LTE fallback honestly");
        try {
            NetworkModes.Mode.THREE_G.supportedMask(lte);
            throw new AssertionError("Missing generation must fail before radio write");
        } catch (IllegalArgumentException expected) { checks++; }
        System.out.println("Network mode checks passed: " + checks);
    }
}
