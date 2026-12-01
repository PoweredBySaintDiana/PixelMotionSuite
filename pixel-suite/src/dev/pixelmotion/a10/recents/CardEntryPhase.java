package dev.pixelmotion.a10.recents;

import android.view.animation.Interpolator;

/** Allocate 270ms to extension and 180ms to return on the native 450ms clock. */
final class CardEntryPhase implements Interpolator {
    static final float REBOUND_AT = .6f;
    private static final int STEPS = 256;
    private final float peak;
    private final float[] extension, rebound;

    private CardEntryPhase(float peak, float[] extension, float[] rebound) {
        this.peak = peak;
        this.extension = extension;
        this.rebound = rebound;
    }

    /** Sample once at entry; frame updates use only a short table lookup. */
    static CardEntryPhase forCurve(Interpolator original) {
        float start = original.getInterpolation(0f), end = original.getInterpolation(1f);
        if (!Float.isFinite(start) || !Float.isFinite(end) || end <= start) return null;
        int best = -1;
        float maximum = Math.max(start, end) + .0001f;
        for (int i = 1; i < 64; i++) {
            float value = original.getInterpolation(i / 64f);
            if (!Float.isFinite(value)) return null;
            if (value > maximum) { maximum = value; best = i; }
        }
        if (best < 0) return null; // Keep unknown/non-rebounding animations native.
        float low = (best - 1) / 64f, high = (best + 1) / 64f;
        for (int i = 0; i < 18; i++) {
            float a = low + (high - low) / 3f, b = high - (high - low) / 3f;
            if (original.getInterpolation(a) < original.getInterpolation(b)) low = a;
            else high = b;
        }
        float peak = (low + high) * .5f;
        float[] extension = new float[STEPS + 1], rebound = new float[STEPS + 1];
        for (int i = 0; i <= STEPS; i++) {
            float t = i / (float) STEPS;
            extension[i] = original.getInterpolation(peak * t);
            rebound[i] = original.getInterpolation(peak + (1f - peak) * t);
            if (!Float.isFinite(extension[i]) || !Float.isFinite(rebound[i])) return null;
            if (i > 0 && (extension[i] < extension[i - 1] - .00001f
                    || rebound[i] > rebound[i - 1] + .00001f)) return null;
        }
        return new CardEntryPhase(peak, extension, rebound);
    }

    @Override public float getInterpolation(float input) {
        if (input <= 0f) return 0f;
        if (input >= 1f) return 1f;
        if (input == REBOUND_AT) return peak;
        if (input < REBOUND_AT) {
            float target = blend(extension[0], extension[STEPS], smooth(input / REBOUND_AT));
            return peak * inverse(extension, target, true);
        }
        float target = blend(rebound[0], rebound[STEPS], smooth((input - REBOUND_AT) / (1f - REBOUND_AT)));
        return peak + (1f - peak) * inverse(rebound, target, false);
    }

    private static float inverse(float[] values, float target, boolean increasing) {
        int low = 0, high = STEPS;
        while (high - low > 1) {
            int mid = (low + high) >>> 1;
            if (increasing ? values[mid] < target : values[mid] > target) low = mid;
            else high = mid;
        }
        float span = values[high] - values[low];
        float fraction = Math.abs(span) < 1e-9f ? 0f : (target - values[low]) / span;
        return (low + Math.max(0f, Math.min(1f, fraction))) / STEPS;
    }

    private static float blend(float from, float to, float t) { return from + (to - from) * t; }
    private static float smooth(float t) {
        double x = Math.max(0f, Math.min(1f, t));
        return (float) (x * x * x * (10d + x * (-15d + 6d * x)));
    }
}
