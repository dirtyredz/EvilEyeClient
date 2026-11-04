package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;

import java.util.ArrayList;
import java.util.List;

/** The slot groups a grid layout draws: slotgrid reads the layout's cell rects, the layout knows nothing of groups. Pure. */
public final class SlotGroups {
    private SlotGroups() {
    }

    /** The fixed slot blocks painted as grids for {@code tab}: result, crafting, armour column, inventory, hotbar, offhand. */
    public static List<SlotGroup> fixed(EquipmentGridLayout grid, EquipmentTab tab) {
        List<SlotGroup> out = new ArrayList<>();
        int[][] blocks = {{0, 1, 1}, {1, 2, 2}, {5, 1, 4}, {9, 9, 3}, {36, 9, 1}, {45, 1, 1}, {46, 1, 4}};
        for (int[] b : blocks) {
            Rect r = grid.fixed(b[0], tab);
            if (r != null) {
                out.add(new SlotGroup(r.x(), r.y(), b[1], b[2], 0));
            }
        }
        return out;
    }

    /** The curio grid blocks for {@code count} cells on the current page. */
    public static List<SlotGroup> curios(EquipmentGridLayout grid, int count) {
        return SlotGroup.curios(grid.cell(0), grid.columns(), count);
    }
}
