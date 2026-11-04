package io.github.dirtyredz.evileyeclient.hud;

/**
 * A screen corner an overlay grows from. Constant names are stored in config as strings and must not change.
 * Pure.
 */
public enum ScreenCorner {
    TOP_LEFT(false, false), TOP_RIGHT(true, false), BOTTOM_LEFT(false, true), BOTTOM_RIGHT(true, true);

    private final boolean right;
    private final boolean bottom;

    ScreenCorner(boolean right, boolean bottom) {
        this.right = right;
        this.bottom = bottom;
    }

    public boolean right() {
        return right;
    }

    public boolean bottom() {
        return bottom;
    }

    /** Left edge of a box {@code extent} wide, {@code offset} in from this corner's side of a screen {@code width} wide. */
    public int anchorX(int width, int extent, int offset) {
        return right ? width - extent - offset : offset;
    }

    /** Top edge of a box {@code extent} tall, {@code offset} in from this corner's top or bottom of a screen {@code height} tall. */
    public int anchorY(int height, int extent, int offset) {
        return bottom ? height - extent - offset : offset;
    }
}
