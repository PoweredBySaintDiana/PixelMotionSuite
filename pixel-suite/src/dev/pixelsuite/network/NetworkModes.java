package dev.pixelsuite.network;

/** Radio access technology masks, not legacy preferred-network-mode integers. */
public final class NetworkModes {
    public static final long THREE_G_MASK = 93108L;
    public static final long LTE_MASK = 4096L;
    public static final long NR_MASK = 524288L;
    private static final long LTE_CA_MASK = 262144L;

    private NetworkModes() {}

    public enum Mode {
        THREE_G(93108L, "仅3G", "仅3G", THREE_G_MASK),
        FOUR_G(4096L, "仅4G", "仅4G", LTE_MASK),
        FIVE_G(528384L, "5G/4G（兼容NSA）", "5G/4G", NR_MASK),
        FIVE_G_SA(524288L, "仅5G（SA）", "仅5G", NR_MASK);

        public final long mask;
        public final String label;
        public final String shortLabel;
        public final long requiredFamilyMask;

        Mode(long mask, String label, String shortLabel, long requiredFamilyMask) {
            this.mask = mask;
            this.label = label;
            this.shortLabel = shortLabel;
            this.requiredFamilyMask = requiredFamilyMask;
        }

        /** SA capability itself cannot be established from the NR family bit. */
        public boolean supports(long supportedRadioMask) {
            if (supportedRadioMask == -1L) return true; // Capability query unavailable.
            long supported = normalize(supportedRadioMask);
            if (this == FIVE_G) return (supported & (NR_MASK | LTE_MASK)) == (NR_MASK | LTE_MASK);
            return (supported & requiredFamilyMask) != 0L;
        }

        /** Validates the requested generation and removes unsupported families. */
        public long supportedMask(long supportedRadioMask) {
            if (!supports(supportedRadioMask)) {
                throw new IllegalArgumentException("设备不支持“" + label + "”所需的网络制式");
            }
            long result = supportedRadioMask == -1L ? mask : mask & normalize(supportedRadioMask);
            if (result == 0L) {
                throw new IllegalArgumentException("此 SIM 没有可用的目标网络制式");
            }
            return result;
        }
    }

    /** LTE_CA is represented as LTE by modern allowed-network-type APIs. */
    static long normalize(long mask) {
        if ((mask & LTE_CA_MASK) != 0L) {
            mask = (mask & ~LTE_CA_MASK) | LTE_MASK;
        }
        return mask;
    }

    /** Describes the allowed USER policy; this is not the currently registered RAT. */
    public static String classify(long allowedMask) {
        long mask = normalize(allowedMask);
        if (mask == NR_MASK) return "仅5G";
        if (mask == (NR_MASK | LTE_MASK)) return "5G/4G";
        if (mask == LTE_MASK) return "仅4G";
        if (mask != 0L && (mask & ~THREE_G_MASK) == 0L) return "仅3G";
        if ((mask & NR_MASK) != 0L) return "5G优先";
        if ((mask & LTE_MASK) != 0L) return "4G优先";
        if ((mask & THREE_G_MASK) != 0L) return "3G优先";
        return mask == 0L ? "未知" : "自定义";
    }
}
