package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import java.util.stream.IntStream;

/**
 * The equipment menu's recipe-transfer ranges (Evil Eye Tweaks' index contract). Pure. Result 0, grid 1-4, ingredient
 * sources 9-44 (inventory and hotbar) only: armour 5-8, offhand 45, cosmetic armour 46-49 and curios 50+ are never
 * ingredients.
 */
public final class EquipmentRecipeTransferLayout {
    public static final String MENU_ID = "evileye_tweaks:equipment";
    public static final int RESULT = 0;
    public static final int GRID_START = 1;
    public static final int GRID_SIZE = 4;
    public static final int SOURCE_START = 9;
    public static final int SOURCE_END = 45;

    private EquipmentRecipeTransferLayout() {
    }

    /** The four grid slots, row-major. */
    public static int[] grid() {
        return IntStream.range(GRID_START, GRID_START + GRID_SIZE).toArray();
    }

    /** A shaped recipe's 3x3 positions mapped onto the 2x2 grid; -1 where the grid has no slot. */
    public static int[] shapedGrid() {
        return new int[]{1, 2, -1, 3, 4, -1, -1, -1, -1};
    }

    public static int[] inputSources() {
        return IntStream.range(SOURCE_START, SOURCE_END).toArray();
    }
}
