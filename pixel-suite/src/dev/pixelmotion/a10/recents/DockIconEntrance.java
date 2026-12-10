package dev.pixelmotion.a10.recents;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

/** Seekable finger motion, followed by one shuffled release/rebound clock. */
final class DockIconEntrance {
    private static final long FLIGHT_MS = 450L;
    private final Random random;
    private final Runnable completion;
    private final IdentityHashMap<View, Pose> poses = new IdentityHashMap<>();
    private int[] ranks = new int[0];
    private boolean released, releaseFinished;
    private ValueAnimator running;
    private DockEdge runningEdge;
    private float parentOffset;
    private Runnable redraw;
    private View search;
    private final IdentityHashMap<View, Pose> handoff = new IdentityHashMap<>();
    private float handoffParent;
    private DockEdge handoffEdge;

    DockIconEntrance() { this(new Random(), null); }
    DockIconEntrance(Random random) { this(random, null); }
    DockIconEntrance(Runnable completion) { this(new Random(), completion); }
    DockIconEntrance(Random random, Runnable completion) { this.random = random; this.completion = completion; }

    boolean active() { return running != null; }

    /** Called only on a released/committed OVERVIEW entry, never on pause intent. */
    void release() { released = true; }

    /** Freeze the actual release pose before native target selection moves the row. */
    void captureRelease(ViewGroup row, View searchBar, DockEdge edge, float offset) {
        if (running != null || releaseFinished || !handoff.isEmpty()) return;
        for (int i = 0; i < row.getChildCount(); i++) handoff.put(row.getChildAt(i), new Pose(row.getChildAt(i)));
        if (searchBar != null) handoff.put(searchBar, new Pose(searchBar));
        handoffParent = offset; handoffEdge = edge;
    }

    void cancelPendingRelease() { if (!handoff.isEmpty() && running == null) reset(); }

    void update(ViewGroup row, float progress, DockEdge edge, float distance) {
        update(row, progress, edge, distance, 0f, false);
    }

    void update(ViewGroup row, float progress, DockEdge edge, float distance, float hostOffset, boolean reserveLanding) {
        update(row, progress, edge, distance, hostOffset, reserveLanding, null);
    }

    void update(ViewGroup row, float progress, DockEdge edge, float distance, float hostOffset, boolean reserveLanding, View searchBar) {
        if (!Float.isFinite(progress) || !Float.isFinite(distance) || !Float.isFinite(hostOffset)) return;
        parentOffset = hostOffset;
        if (search != searchBar) {
            if (running != null) { stop(); releaseFinished = true; }
            restore();
            search = searchBar;
        }
        int count = row.getChildCount();
        if (ranks.length != count) {
            // Rebinding/removing slots during a release cannot leave old views
            // transformed or restart the animation with another random order.
            if (running != null) { stop(); releaseFinished = true; }
            restore();
            ranks = new int[count];
            for (int i = 0; i < count; i++) ranks[i] = i;
            for (int i = count - 1; i > 0; i--) {
                int other = random.nextInt(i + 1), previous = ranks[i];
                ranks[i] = ranks[other]; ranks[other] = previous;
            }
        }
        if (!handoff.isEmpty()) {
            if (handoffEdge != edge) { reset(); return; }
            for (Map.Entry<View, Pose> entry : handoff.entrySet()) {
                View view = entry.getKey(); Pose origin = entry.getValue();
                if (!poses.containsKey(view)) poses.put(view, origin);
                view.setTranslationX(origin.x + edge.outwardX * (handoffParent - parentOffset));
                view.setTranslationY(origin.y + edge.outwardY * (handoffParent - parentOffset));
                view.setScaleX(origin.scaleX); view.setScaleY(origin.scaleY); view.setAlpha(origin.alpha);
            }
            if (!released) return;
        }
        if (running != null) {
            if (runningEdge != edge) { stop(); restore(); releaseFinished = true; }
            else if (redraw != null) redraw.run();
            return;
        }
        if (releaseFinished) {
            if (Math.abs(parentOffset) < .5f) restore();
            else for (Map.Entry<View, Pose> entry : poses.entrySet()) {
                View icon = entry.getKey(); Pose base = entry.getValue();
                icon.setTranslationX(base.x - edge.outwardX * parentOffset);
                icon.setTranslationY(base.y - edge.outwardY * parentOffset);
            }
            return;
        }
        // Take ownership immediately, including a short release below halfway.
        // Waiting for a visibility threshold lets the native row jump ahead.
        if (released && (count > 0 || search != null) && row.getWindowToken() != null && row.isShown()) {
            startRelease(row, edge, distance);
            return;
        }
        if (!handoff.isEmpty()) return;
        if (progress >= 1f && (!reserveLanding || released)) { restore(); return; }
        progress = Math.max(0f, Math.min(1f, progress));
        for (int i = 0; i < count; i++) {
            View icon = row.getChildAt(i);
            Pose pose = poses.get(icon);
            if (pose == null) { pose = new Pose(icon); poses.put(icon, pose); }
            float delay = count < 2 ? .04f : .04f + .32f * ranks[i] / (count - 1f);
            float t = Math.max(0f, Math.min(1f, (progress - delay) / .64f));
            // Ease out past the resting pose, then rebound once. No timer is
            // started on RECENTS intent, rebind, or while a finger is held.
            float pop = pop(t);
            float scale = .55f + .45f * pop;
            float offset = distance * (1f - pop);
            // Landscape's card clock can finish before ACTION_UP. Keep the
            // emerged icons just outside their landing positions until release.
            if (reserveLanding && !released) offset = Math.max(offset, distance * .9f * progress * progress);
            write(icon, pose.x + edge.outwardX * offset,
                    pose.y + edge.outwardY * offset, pose.scaleX * scale,
                    pose.scaleY * scale, pose.alpha * Math.min(1f, t / .24f));
        }
    }

    private static float pop(float t) {
        float x = t - 1f;
        return t == 0f ? 0f : t == 1f ? 1f : 1f + x * x * (2.7f * x + 1.7f);
    }

    /** Zero velocity and acceleration at both ends; no hard overshoot plateau. */
    private static float smooth(float t) { return t * t * t * (10f + t * (-15f + 6f * t)); }

    private void startRelease(ViewGroup row, DockEdge edge, float distance) {
        final int iconCount = row.getChildCount();
        final View bar = search != null && search.getWindowToken() != null && search.isShown() ? search : null;
        final int count = iconCount + (bar == null ? 0 : 1);
        if (count == 0) return;
        final View[] icons = new View[count];
        final Pose[] starts = new Pose[count], bases = new Pose[count];
        final int[] order = new int[count];
        System.arraycopy(ranks, 0, order, 0, iconCount);
        // The search bar uses the same leading beat and flight, not another
        // independently timed bounce. Only app icons are randomly staggered.
        final float fromParent = parentOffset;
        final float[] sourceX = new float[count], sourceY = new float[count], overshoot = new float[count];
        final float[] frameX = new float[count], frameY = new float[count];
        final float[] lastElapsed = new float[]{Float.NaN};
        for (int i = 0; i < count; i++) {
            icons[i] = i < iconCount ? row.getChildAt(i) : bar;
            Pose base = poses.get(icons[i]);
            if (base == null) { base = new Pose(icons[i]); poses.put(icons[i], base); }
            bases[i] = base;
            starts[i] = new Pose(icons[i]);
            sourceX[i] = starts[i].x - base.x + edge.outwardX * fromParent;
            sourceY[i] = starts[i].y - base.y + edge.outwardY * fromParent;
            float travel = sourceX[i] * edge.outwardX + sourceY[i] * edge.outwardY;
            // Limit the spring's amplitude before sampling; clipping each
            // displayed position would stop motion flat at the overshoot cap.
            overshoot[i] = Math.min(Math.max(0f, travel) * .10f, distance * .45f);
        }
        handoff.clear(); handoffEdge = null;
        final long stagger = iconCount < 2 ? 0L : Math.min(15L, 45L / (iconCount - 1));
        final long duration = FLIGHT_MS + stagger * Math.max(0, iconCount - 1);
        ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(duration);
        animation.setInterpolator(new LinearInterpolator());
        redraw = () -> {
            if (running != animation) return;
            if (row.getWindowToken() == null || !row.isShown() || row.getChildCount() != iconCount
                    || (bar != null && (search != bar || bar.getWindowToken() == null || !bar.isShown()))) {
                stop(); restore(); releaseFinished = true; return;
            }
            for (int i = 0; i < iconCount; i++) if (row.getChildAt(i) != icons[i]) {
                stop(); restore(); releaseFinished = true; return;
            }
            float elapsed = ((Number) animation.getAnimatedValue()).floatValue() * duration;
            boolean advance = elapsed != lastElapsed[0];
            for (int i = 0; i < count; i++) {
                View icon = icons[i];
                Pose base = bases[i];
                if (advance) {
                    float t = Math.max(0f, Math.min(1f, (elapsed - order[i] * stagger) / FLIGHT_MS));
                    Pose start = starts[i];
                    float arrive = smooth(Math.min(1f, t / .65f));
                    float rebound = smooth(Math.max(0f, (t - .65f) / .35f));
                    float beyond = overshoot[i] * (arrive - rebound);
                    frameX[i] = base.x + sourceX[i] * (1f - arrive) - edge.outwardX * beyond;
                    frameY[i] = base.y + sourceY[i] * (1f - arrive) - edge.outwardY * beyond;
                    float fade = t * t * (3f - 2f * t);
                    setAppearance(icon, start.scaleX + (base.scaleX - start.scaleX) * fade,
                            start.scaleY + (base.scaleY - start.scaleY) * fade,
                            start.alpha + (base.alpha - start.alpha) * fade);
                }
                // The parent can update several times during this animation
                // sample. Only compensate it then, without resampling all art.
                setPosition(icon, frameX[i] - edge.outwardX * parentOffset,
                        frameY[i] - edge.outwardY * parentOffset);
            }
            lastElapsed[0] = elapsed;
        };
        animation.addUpdateListener(clock -> { if (redraw != null) redraw.run(); });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator finished) {
                if (running != finished) return;
                running = null; runningEdge = null; redraw = null;
                releaseFinished = true;
                if (Math.abs(parentOffset) < .5f) restore();
                animation.removeAllUpdateListeners(); animation.removeAllListeners();
                if (completion != null) completion.run();
            }
        });
        running = animation; runningEdge = edge;
        animation.start();
    }

    private void stop() {
        ValueAnimator previous = running;
        running = null; runningEdge = null; redraw = null;
        if (previous != null) {
            previous.removeAllUpdateListeners(); previous.removeAllListeners(); previous.cancel();
        }
    }

    /** Re-arm only for another entrance; item replacement keeps the same order. */
    void reset() {
        stop(); restore(); ranks = new int[0];
        handoff.clear(); handoffEdge = null;
        search = null;
        released = releaseFinished = false;
    }

    private void restore() {
        for (Map.Entry<View, Pose> entry : poses.entrySet()) entry.getValue().restore(entry.getKey());
        poses.clear();
    }

    private static final class Pose {
        final float x, y, scaleX, scaleY, alpha;
        Pose(View icon) {
            x = icon.getTranslationX(); y = icon.getTranslationY();
            scaleX = icon.getScaleX(); scaleY = icon.getScaleY(); alpha = icon.getAlpha();
        }
        void restore(View icon) {
            write(icon, x, y, scaleX, scaleY, alpha);
        }
    }

    private static void write(View icon, float x, float y, float scaleX, float scaleY, float alpha) {
        setPosition(icon, x, y);
        setAppearance(icon, scaleX, scaleY, alpha);
    }

    private static void setPosition(View icon, float x, float y) {
        if (icon.getTranslationX() != x) icon.setTranslationX(x);
        if (icon.getTranslationY() != y) icon.setTranslationY(y);
    }

    private static void setAppearance(View icon, float scaleX, float scaleY, float alpha) {
        if (icon.getScaleX() != scaleX) icon.setScaleX(scaleX);
        if (icon.getScaleY() != scaleY) icon.setScaleY(scaleY);
        if (icon.getAlpha() != alpha) icon.setAlpha(alpha);
    }
}
