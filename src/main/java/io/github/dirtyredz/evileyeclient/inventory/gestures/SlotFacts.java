package io.github.dirtyredz.evileyeclient.inventory.gestures;

/**
 * What the gesture logic needs to know about one menu slot, copied out of Minecraft so the decisions stay pure.
 *
 * @param playerInventory true when the slot belongs to the player's own inventory (the other side is "the container")
 * @param y               the slot's drawn row, for the position-aware wheel direction
 * @param ignored         never touched by gestures (creative screens: anything outside the player inventory)
 * @param craftingOutput  a result slot that produces items when taken
 * @param key             identity of the held stack (item and components); {@code null} when the slot is empty
 * @param count           items in the slot
 * @param maxStack        most this slot holds of its current stack ({@code Slot#getMaxStackSize(stack)})
 * @param slotLimit       most this slot holds of any stack ({@code Slot#getMaxStackSize()})
 * @param placeSelected   whether the slot accepts the hovered stack (read for empty slots only)
 * @param placeCursor     whether the slot accepts the stack on the cursor
 */
public record SlotFacts(boolean playerInventory, int y, boolean ignored, boolean craftingOutput, Object key,
                        int count, int maxStack, int slotLimit, boolean placeSelected, boolean placeCursor) {
    public boolean empty() {
        return key == null;
    }

    /** Either side empty, or the same item with identical components (vanilla's stacking rule). */
    public static boolean compatible(Object a, Object b) {
        return a == null || b == null || a.equals(b);
    }
}
