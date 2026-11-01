package io.github.dirtyredz.evileyeclient.inventory.gestures;

/**
 * One vanilla inventory click on a slot.
 *
 * @param button    0 left, 1 right
 * @param quickMove shift-click ({@code ClickType.QUICK_MOVE}) instead of a plain pick-up/place
 */
public record Click(int button, boolean quickMove) {
    public static final Click LEFT = new Click(0, false);
    public static final Click RIGHT = new Click(1, false);
    public static final Click SHIFT_LEFT = new Click(0, true);
}
