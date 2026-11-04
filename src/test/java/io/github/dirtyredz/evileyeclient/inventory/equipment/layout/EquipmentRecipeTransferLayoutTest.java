package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Recipe transfer only touches crafting grid and inventory/hotbar indices. */
class EquipmentRecipeTransferLayoutTest {
    private static boolean forbidden(int index) {
        return (index >= 5 && index <= 8) || index == 45 || (index >= 46 && index <= 49) || index >= 50;
    }

    @Test
    void gridIsSlotsOneToFour() {
        assertArrayEquals(new int[]{1, 2, 3, 4}, EquipmentRecipeTransferLayout.grid());
    }

    @Test
    void sourcesAreInventoryAndHotbarOnly() {
        int[] sources = EquipmentRecipeTransferLayout.inputSources();
        assertEquals(36, sources.length);
        for (int i = 0; i < sources.length; i++) {
            assertEquals(9 + i, sources[i]);
        }
        assertEquals(44, sources[35]);
    }

    @Test
    void shapedGridMapsTheTwoByTwoCorner() {
        assertArrayEquals(new int[]{1, 2, -1, 3, 4, -1, -1, -1, -1}, EquipmentRecipeTransferLayout.shapedGrid());
    }

    @Test
    void noProtectedIndexAppearsAnywhere() {
        assertFalse(Arrays.stream(EquipmentRecipeTransferLayout.grid()).anyMatch(EquipmentRecipeTransferLayoutTest::forbidden));
        assertFalse(Arrays.stream(EquipmentRecipeTransferLayout.inputSources()).anyMatch(EquipmentRecipeTransferLayoutTest::forbidden));
        assertFalse(Arrays.stream(EquipmentRecipeTransferLayout.shapedGrid()).anyMatch(EquipmentRecipeTransferLayoutTest::forbidden));
        assertFalse(Arrays.stream(EquipmentRecipeTransferLayout.inputSources()).anyMatch(i -> i == EquipmentRecipeTransferLayout.RESULT));
    }
}
