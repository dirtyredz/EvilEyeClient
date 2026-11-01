package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

/** Where the advancements window sits on the screen. Pure arithmetic; unit-tested. */
public final class WindowLayout {
    /** Room left free beside the window for side tabs. */
    public static final int SIDE_MARGIN = 30;
    /** Room above the window for the top tab row. */
    public static final int TOP_MARGIN = 40;
    /** Room below the window for the page buttons. */
    public static final int BOTTOM_MARGIN = 30;
    /** Frame thickness left of, right of and below the tree. */
    public static final int FRAME_SIDE = 9;
    /** Frame thickness above the tree (the title strip). */
    public static final int FRAME_TOP = 18;
    private static final int MIN_WIDTH = 140;
    private static final int MIN_HEIGHT = 90;

    private WindowLayout() {
    }

    /** A rectangle in GUI coordinates; {@code right} and {@code bottom} are exclusive. */
    public record Rect(int left, int top, int right, int bottom) {
        public int width() {
            return right - left;
        }

        public int height() {
            return bottom - top;
        }

        public boolean contains(double x, double y) {
            return x >= left && x < right && y >= top && y < bottom;
        }
    }

    /** The window frame: the scaled screen area minus the margins, centred. */
    public static Rect window(int screenWidth, int screenHeight, int uiScaling) {
        int percent = Math.max(1, Math.min(100, uiScaling));
        int areaWidth = Math.max(Math.min(screenWidth, MIN_WIDTH + 2 * SIDE_MARGIN), screenWidth * percent / 100);
        int areaHeight = Math.max(Math.min(screenHeight, MIN_HEIGHT + TOP_MARGIN + BOTTOM_MARGIN),
                screenHeight * percent / 100);
        int areaLeft = (screenWidth - areaWidth) / 2;
        int areaTop = (screenHeight - areaHeight) / 2;
        int left = areaLeft + SIDE_MARGIN;
        int top = areaTop + TOP_MARGIN;
        int right = Math.max(left + MIN_WIDTH, areaLeft + areaWidth - SIDE_MARGIN);
        int bottom = Math.max(top + MIN_HEIGHT, areaTop + areaHeight - BOTTOM_MARGIN);
        return new Rect(left, top, right, bottom);
    }

    /** The viewport inside the frame where the tree is drawn. */
    public static Rect inside(Rect window) {
        return new Rect(window.left() + FRAME_SIDE, window.top() + FRAME_TOP,
                window.right() - FRAME_SIDE, window.bottom() - FRAME_SIDE);
    }
}
