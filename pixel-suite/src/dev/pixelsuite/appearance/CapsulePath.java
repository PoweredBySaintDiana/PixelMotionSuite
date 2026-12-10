package dev.pixelsuite.appearance;

import android.graphics.Path;
import android.graphics.RectF;

/**
 * Android Path port of the default G2 profile in Kyant's Capsule.
 * Copyright 2025 Kyant. Licensed under the Apache License, Version 2.0.
 */
final class CapsulePath {
    private static final double EXTENSION = 0.5286651;
    private static final double CAPSULE_EXTENSION = EXTENSION * 0.75;
    private static final double ARC_FRACTION = 5.0 / 9.0;
    private static final double ARC_CURVATURE = 1.0732051;
    private static final double SQRT_HALF = Math.sqrt(0.5);
    private final RectF arc = new RectF();
    private final Bezier enter = new Bezier();
    private final Bezier exit = new Bezier();

    // Reuse one scratch object in each rendering thread.
    private static final ThreadLocal<CapsulePath> SCRATCH = ThreadLocal.withInitial(CapsulePath::new);

    static void set(Path path, RectF bounds, float tl, float tr, float br, float bl) {
        SCRATCH.get().build(path, bounds, tl, tr, br, bl);
    }

    /** Keep a visible straight edge on small icon boxes even at a large system radius. */
    static float iconRadius(float radius, float width, float height) {
        return Math.min(radius, Math.min(width, height) * 0.4f);
    }

    private void build(Path path, RectF bounds, float tl, float tr, float br, float bl) {
        path.rewind();
        if (bounds.isEmpty()) return;
        double halfWidth = bounds.width() * 0.5;
        double halfHeight = bounds.height() * 0.5;
        double maxRadius = Math.min(halfWidth, halfHeight);
        double topLeft = radius(tl, maxRadius);
        double topRight = radius(tr, maxRadius);
        double bottomRight = radius(br, maxRadius);
        double bottomLeft = radius(bl, maxRadius);
        if (topLeft + topRight + bottomRight + bottomLeft == 0.0) {
            path.addRect(bounds, Path.Direction.CW);
            return;
        }
        if (topLeft == maxRadius && topRight == maxRadius
                && bottomRight == maxRadius && bottomLeft == maxRadius) {
            if (halfWidth == halfHeight) {
                path.addOval(bounds, Path.Direction.CW);
            } else if (halfWidth > halfHeight) {
                cap(path, bounds.right - maxRadius, bounds.top + maxRadius, maxRadius, halfWidth, 0, true);
                cap(path, bounds.left + maxRadius, bounds.bottom - maxRadius, maxRadius, halfWidth, 2, false);
            } else {
                cap(path, bounds.right - maxRadius, bounds.bottom - maxRadius, maxRadius, halfHeight, 1, true);
                cap(path, bounds.left + maxRadius, bounds.top + maxRadius, maxRadius, halfHeight, 3, false);
            }
        } else {
            corner(path, bounds.right - topRight, bounds.top + topRight, topRight, halfWidth, halfHeight, 0, true);
            corner(path, bounds.right - bottomRight, bounds.bottom - bottomRight, bottomRight, halfHeight, halfWidth, 1, false);
            corner(path, bounds.left + bottomLeft, bounds.bottom - bottomLeft, bottomLeft, halfWidth, halfHeight, 2, false);
            corner(path, bounds.left + topLeft, bounds.top + topLeft, topLeft, halfHeight, halfWidth, 3, false);
        }
        path.close();
    }

    private static double radius(float value, double max) {
        return Float.isFinite(value) ? Math.max(0.0, Math.min(value, max)) : 0.0;
    }

    /** Corner orientation follows the four clockwise edge tangents, starting at the top. */
    private void corner(Path path, double cx, double cy, double radius,
            double enterRoom, double exitRoom, int edge, boolean first) {
        if (radius == 0.0) {
            start(path, cx, cy, first);
            return;
        }
        double enterRatio = ratio(enterRoom, radius, EXTENSION);
        double exitRatio = ratio(exitRoom, radius, EXTENSION);
        double cornerRatio = Math.min(enterRatio, exitRatio);
        double extension = CAPSULE_EXTENSION + (EXTENSION - CAPSULE_EXTENSION) * cornerRatio;
        double sweep = 90.0 * ARC_FRACTION * cornerRatio;
        double angle = (90.0 - sweep) * 0.5;
        double curvature = 1.0 + (ARC_CURVATURE - 1.0) * cornerRatio;
        // Match the curvature of the connecting arc at both ends.
        enter.resolve(extension * enterRatio, angle, curvature);
        exit.resolve(extension * exitRatio, angle, curvature);

        int tx = tangentX(edge), ty = tangentY(edge);
        int nx = -ty, ny = tx;
        forward(path, cx - radius * nx, cy - radius * ny, tx, ty, radius, enter, first);
        double arcOffset = radius * (1.0 - 1.0 / curvature) * SQRT_HALF;
        appendArc(path, cx + (tx - nx) * arcOffset, cy + (ty - ny) * arcOffset,
                radius / curvature, edge * 90.0 - 90.0 + angle, sweep);
        reverse(path, cx + radius * tx, cy + radius * ty, -nx, -ny, radius, exit);
    }

    private void cap(Path path, double cx, double cy, double radius,
            double room, int edge, boolean first) {
        double ratio = ratio(room, radius, CAPSULE_EXTENSION);
        enter.resolve(CAPSULE_EXTENSION * ratio, 45.0, 1.0);
        int tx = tangentX(edge), ty = tangentY(edge);
        int nx = -ty, ny = tx;
        forward(path, cx - radius * nx, cy - radius * ny, tx, ty, radius, enter, first);
        // Split at the side's cardinal point so the conic bounds stay tight.
        appendArc(path, cx, cy, radius, edge * 90.0 - 45.0, 45.0);
        appendArc(path, cx, cy, radius, edge * 90.0, 45.0);
        // The opposite edge travels backwards along this curve, so the
        // incoming tangent still points toward the cap in its local frame.
        reverse(path, cx + radius * nx, cy + radius * ny, tx, ty, radius, enter);
    }

    private static double ratio(double room, double radius, double extension) {
        return Math.min(1.0, (room / radius - 1.0) / extension);
    }

    private static int tangentX(int edge) {
        return edge == 0 ? 1 : edge == 2 ? -1 : 0;
    }

    private static int tangentY(int edge) {
        return edge == 1 ? 1 : edge == 3 ? -1 : 0;
    }

    private static void start(Path path, double x, double y, boolean first) {
        if (first) path.moveTo((float)x, (float)y);
        else path.lineTo((float)x, (float)y);
    }

    private static void forward(Path path, double x, double y, int tx, int ty,
            double r, Bezier curve, boolean first) {
        start(path, x + tx * r * curve.start, y + ty * r * curve.start, first);
        path.cubicTo((float)(x + tx * r * curve.control1), (float)(y + ty * r * curve.control1),
                (float)(x + tx * r * curve.control2x - ty * r * curve.control2y),
                (float)(y + ty * r * curve.control2x + tx * r * curve.control2y),
                (float)(x + tx * r * curve.endX - ty * r * curve.endY),
                (float)(y + ty * r * curve.endX + tx * r * curve.endY));
    }

    // Travel backwards along the adjacent edge's Bezier. Its inward normal
    // points to the left of that edge's reversed tangent.
    private static void reverse(Path path, double x, double y, int tx, int ty,
            double r, Bezier curve) {
        path.cubicTo((float)(x + tx * r * curve.control2x + ty * r * curve.control2y),
                (float)(y + ty * r * curve.control2x - tx * r * curve.control2y),
                (float)(x + tx * r * curve.control1), (float)(y + ty * r * curve.control1),
                (float)(x + tx * r * curve.start), (float)(y + ty * r * curve.start));
    }

    private void appendArc(Path path, double cx, double cy, double radius, double angle, double sweep) {
        if (sweep <= 0.0) return;
        arc.set((float)(cx - radius), (float)(cy - radius), (float)(cx + radius), (float)(cy + radius));
        path.arcTo(arc, (float)angle, (float)sweep, false);
    }

    private static final class Bezier {
        double start, control1, control2x, control2y, endX, endY;

        // Capsule's zero-start-curvature construction with a circular-arc end tangent.
        void resolve(double extension, double degrees, double curvature) {
            double angle = Math.toRadians(degrees);
            double sin = Math.sin(angle), cos = Math.cos(angle);
            double radius = 1.0 / curvature;
            double offset = (1.0 - radius) * SQRT_HALF;
            start = -extension;
            endX = offset + sin * radius;
            endY = 1.0 - offset - cos * radius;
            double endTangent = endY / sin;
            double startTangent = endX - start - endTangent * cos
                    - 1.5 * curvature * endTangent * endTangent / sin;
            control1 = start + Math.max(0.0, startTangent);
            control2x = endX - endTangent * cos;
            control2y = 0.0;
        }
    }
}
