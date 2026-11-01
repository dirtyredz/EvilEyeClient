package io.github.dirtyredz.evileyeclient.inventory.gestures;

/**
 * Validated inventory-gesture settings. Defaults are the pack's Mouse Tweaks 2.26.1 configuration
 * ({@code config/MouseTweaks.cfg}).
 *
 * @param rmbDrag             hold the right button with an item on the cursor and drag: place one item per slot
 * @param lmbDragWithItem     hold the left button with an item and drag: gather matching stacks (shift: quick-move them)
 * @param lmbDragWithoutItem  hold shift and the left button with an empty cursor and drag: quick-move every slot
 * @param wheel               scroll over a slot to move items one by one between the two inventories
 * @param wheelSearchOrder    in which slot order the wheel looks for a stack to pull from
 * @param wheelScrollDirection which scroll direction pushes items away from the hovered slot
 * @param wheelItemScaling    how many items one scroll step moves
 */
public record GestureSettings(boolean rmbDrag, boolean lmbDragWithItem, boolean lmbDragWithoutItem, boolean wheel,
                              SearchOrder wheelSearchOrder, ScrollDirection wheelScrollDirection,
                              ItemScaling wheelItemScaling) {
    public static final GestureSettings DEFAULT = new GestureSettings(true, true, true, true,
            SearchOrder.LAST_TO_FIRST, ScrollDirection.NORMAL, ItemScaling.PROPORTIONAL);

    /** Slot order searched when pulling items towards the hovered slot. */
    public enum SearchOrder {
        FIRST_TO_LAST, LAST_TO_FIRST
    }

    /** Which scroll direction pushes items out of the hovered slot (scrolling down, unless inverted). */
    public enum ScrollDirection {
        /** Scroll down pushes, scroll up pulls. */
        NORMAL,
        /** Scroll up pushes, scroll down pulls. */
        INVERTED,
        /** Scrolling towards the other inventory pushes: down, unless that inventory is drawn above the slot. */
        INVENTORY_POSITION_AWARE,
        /** The opposite of {@link #INVENTORY_POSITION_AWARE}. */
        INVENTORY_POSITION_AWARE_INVERTED;

        public boolean inverted() {
            return this == INVERTED || this == INVENTORY_POSITION_AWARE_INVERTED;
        }

        public boolean positionAware() {
            return this == INVENTORY_POSITION_AWARE || this == INVENTORY_POSITION_AWARE_INVERTED;
        }
    }

    /** How a scroll step converts to an item count. */
    public enum ItemScaling {
        /** The scroll amount itself (high-resolution wheels move more). */
        PROPORTIONAL,
        /** One item per step whatever the wheel reports. */
        ALWAYS_ONE;

        public double scale(double scrollDelta) {
            return this == PROPORTIONAL ? scrollDelta : Math.signum(scrollDelta);
        }
    }
}
