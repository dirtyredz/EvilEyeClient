package io.github.dirtyredz.evileyeclient.screens.advancements.layout;

/**
 * Lays tab buttons around the window: along the top first, then down the right edge, then down the left.
 * Offsets are relative to the window's top-left corner. Pure arithmetic; unit-tested.
 */
public final class TabPlacement {
    private static final int SPACING = 32;

    private TabPlacement() {
    }

    /** Which window edge a tab sits on. */
    public enum Side {
        ABOVE(28, 32, 6, 9, "tab_above_", "left", "right"),
        RIGHT(32, 28, 6, 5, "tab_right_", "top", "bottom"),
        LEFT(32, 28, 10, 5, "tab_left_", "top", "bottom");

        private final int width;
        private final int height;
        private final int iconX;
        private final int iconY;
        private final String spritePrefix;
        private final String firstName;
        private final String lastName;

        Side(int width, int height, int iconX, int iconY, String spritePrefix, String firstName, String lastName) {
            this.width = width;
            this.height = height;
            this.iconX = iconX;
            this.iconY = iconY;
            this.spritePrefix = spritePrefix;
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public int width() {
            return width;
        }

        public int height() {
            return height;
        }

        /** Offset of the item icon inside the tab. */
        public int iconX() {
            return iconX;
        }

        public int iconY() {
            return iconY;
        }

        /** Path of the vanilla GUI sprite for this edge, position and selection state. */
        public String spritePath(boolean first, boolean last, boolean selected) {
            String part = first ? firstName : last ? lastName : "middle";
            return "advancements/" + spritePrefix + part + (selected ? "_selected" : "");
        }
    }

    /**
     * One tab slot.
     *
     * @param side      edge of the window
     * @param sideIndex position along that edge
     * @param sideMax   number of slots on that edge
     * @param x         left, relative to the window's left edge
     * @param y         top, relative to the window's top edge
     */
    public record Slot(Side side, int sideIndex, int sideMax, int x, int y) {
        public boolean first() {
            return sideIndex == 0;
        }

        public boolean last() {
            return sideIndex == sideMax - 1;
        }

        public int width() {
            return side.width;
        }

        public int height() {
            return side.height;
        }

        public boolean contains(int windowLeft, int windowTop, double mouseX, double mouseY) {
            int left = windowLeft + x;
            int top = windowTop + y;
            return mouseX > left && mouseX < left + width() && mouseY > top && mouseY < top + height();
        }
    }

    public static int capacity(Side side, int windowWidth, int windowHeight) {
        int span = side == Side.ABOVE ? windowWidth : windowHeight;
        return Math.max(1, span / SPACING);
    }

    /** Tabs that fit on one page. */
    public static int perPage(int windowWidth, int windowHeight) {
        int total = 0;
        for (Side side : Side.values()) {
            total += capacity(side, windowWidth, windowHeight);
        }
        return total;
    }

    public static int pageCount(int tabCount, int windowWidth, int windowHeight) {
        int perPage = perPage(windowWidth, windowHeight);
        return Math.max(1, (tabCount + perPage - 1) / perPage);
    }

    /** The slot for the {@code indexOnPage}-th tab of a page; the index wraps within the page. */
    public static Slot slot(int indexOnPage, int windowWidth, int windowHeight) {
        int index = Math.floorMod(indexOnPage, perPage(windowWidth, windowHeight));
        for (Side side : Side.values()) {
            int max = capacity(side, windowWidth, windowHeight);
            if (index < max) {
                return switch (side) {
                    case ABOVE -> new Slot(side, index, max, (side.width + 4) * index, -side.height + 4);
                    case RIGHT -> new Slot(side, index, max, windowWidth - 4, side.height * index);
                    case LEFT -> new Slot(side, index, max, -side.width + 4, side.height * index);
                };
            }
            index -= max;
        }
        throw new IllegalStateException("index outside every side");
    }
}
