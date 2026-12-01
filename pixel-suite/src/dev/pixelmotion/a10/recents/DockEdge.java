package dev.pixelmotion.a10.recents;

enum DockEdge {
    RIGHT(1, 0, false), BOTTOM(0, 1, true), LEFT(-1, 0, true), TOP(0, -1, false);
    final int outwardX, outwardY;
    final boolean reversed;

    DockEdge(int outwardX, int outwardY, boolean reversed) {
        this.outwardX = outwardX;
        this.outwardY = outwardY;
        this.reversed = reversed;
    }

    static DockEdge forOverview(int touchRotation, int bufferRotation) {
        if ((touchRotation & 1) == 0) return BOTTOM;
        switch ((touchRotation - bufferRotation) & 3) {
            case 0: return RIGHT;
            case 1: return BOTTOM;
            case 2: return LEFT;
            default: return TOP;
        }
    }

    boolean vertical() { return outwardX != 0; }

    int inset(int left, int top, int right, int bottom) {
        switch (this) {
            case RIGHT: return right;
            case LEFT: return left;
            case TOP: return top;
            default: return bottom;
        }
    }

    /** Center the icon row in the native target card's unused outer strip. */
    int centeredInset(int width, int height, int left, int top, int right, int bottom,
            int rowWidth, int maxInset, int fallback) {
        int limit = Math.max(0, maxInset);
        int previous = Math.max(0, Math.min(limit, fallback));
        if (width <= 0 || height <= 0 || rowWidth <= 0 || left < 0 || top < 0
                || right <= left || bottom <= top || right > width || bottom > height) return previous;
        int gap;
        switch (this) {
            case RIGHT: gap = width - right; break;
            case LEFT: gap = left; break;
            case TOP: gap = top; break;
            default: gap = height - bottom;
        }
        if (gap <= 0) return previous;
        return Math.max(0, Math.min(limit, Math.round((gap - rowWidth) * .5f)));
    }

    int slotCenter(int index, int count, int slots, int span) {
        float cell = span / (float) slots;
        int position = reversed ? count - 1 - index : index;
        return Math.round((span - cell * count) / 2f + (position + .5f) * cell);
    }
}
