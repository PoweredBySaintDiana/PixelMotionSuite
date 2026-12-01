package dev.pixelmotion.a11.motion;

/** Travel for a committed return; opening keeps its existing lift. */
final class WorkspaceSink {
    private WorkspaceSink() { }

    static float dockDistance(float base, float density, boolean dockTarget) {
        if (!dockTarget) return base;
        // Page children add up to 35% on top of the page's own travel. Keep
        // Hotseat visibly ahead even on a slow release with small base travel.
        return Math.max(base * 1.8f, base * 1.35f + 10f * density);
    }
}
