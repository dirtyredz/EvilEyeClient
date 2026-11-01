package io.github.dirtyredz.evileyeclient.inventory.gestures;

/**
 * The stack held on the mouse cursor.
 *
 * @param key      identity as in {@link SlotFacts#key()}; {@code null} when the cursor is empty
 * @param count    items held
 * @param maxStack stack size limit of the held item
 * @param bundle   a bundle, which takes items from any slot instead of stacking
 */
public record Cursor(Object key, int count, int maxStack, boolean bundle) {
    public static final Cursor EMPTY = new Cursor(null, 0, 0, false);

    public boolean empty() {
        return key == null;
    }
}
