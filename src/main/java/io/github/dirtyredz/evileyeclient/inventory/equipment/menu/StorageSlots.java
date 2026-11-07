package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

/**
 * Which menu slot is which in an embedded storage menu, so one screen can lay out Ender and Backpack menus alike:
 * per menu index its position in the storage grid (-1 if none) and in the player block (0-26 main, 27-35 hotbar; -1
 * if none). Indexed by position in {@code menu.slots}; an entry in neither is unreachable. A Sophisticated backpack's
 * upgrade and upgrade-tab slots are not in {@code menu.slots} at all (its menu keeps them in a separate list numbered
 * after it), so they never appear here; the Backpack tab places them itself.
 */
public record StorageSlots(int capacity, int[] storage, int[] player) {
    public static final int MAIN = 27;
    public static final int PLAYER = 36;

    /** The Ender menu's order: {@code capacity} storage slots, then the 27 main and 9 hotbar slots. */
    public static StorageSlots ender(int capacity) {
        int[] storage = new int[capacity + PLAYER];
        int[] player = new int[capacity + PLAYER];
        for (int i = 0; i < storage.length; i++) {
            storage[i] = i < capacity ? i : -1;
            player[i] = i < capacity ? -1 : i - capacity;
        }
        return new StorageSlots(capacity, storage, player);
    }

    /** The player block position of inventory container slot {@code containerSlot} (0-8 hotbar, 9-35 main), or -1. */
    public static int playerPosition(int containerSlot) {
        if (containerSlot < 0 || containerSlot >= PLAYER) {
            return -1;
        }
        return containerSlot < 9 ? MAIN + containerSlot : containerSlot - 9;
    }
}
