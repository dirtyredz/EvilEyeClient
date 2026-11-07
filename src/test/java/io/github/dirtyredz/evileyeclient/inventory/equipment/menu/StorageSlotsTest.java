package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StorageSlotsTest {
    @Test
    void enderOrderIsStorageThenMainThenHotbar() {
        StorageSlots slots = StorageSlots.ender(2);
        assertArrayEquals(new int[]{0, 1, -1, -1, -1}, java.util.Arrays.copyOf(slots.storage(), 5));
        assertEquals(-1, slots.player()[1]);
        assertEquals(0, slots.player()[2]);
        assertEquals(35, slots.player()[37]);
    }

    @Test
    void playerContainerSlotsMapHotbarAfterMain() {
        assertEquals(27, StorageSlots.playerPosition(0));
        assertEquals(35, StorageSlots.playerPosition(8));
        assertEquals(0, StorageSlots.playerPosition(9));
        assertEquals(26, StorageSlots.playerPosition(35));
        assertEquals(-1, StorageSlots.playerPosition(36));
    }
}
