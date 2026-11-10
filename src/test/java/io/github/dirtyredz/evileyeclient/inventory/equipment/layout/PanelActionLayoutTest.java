package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The trash button sits inside the bottom-right corner; the rail column above it never meets slots or the button. */
class PanelActionLayoutTest {
    @Test
    void trashSitsInsideTheBottomRightCorner() {
        for (int height : new int[]{224, 236, 344, 500}) {
            Rect trash = PanelActionLayout.trash(340, height);
            assertEquals(340 - PanelActionLayout.RIGHT_MARGIN, trash.right());
            assertEquals(height - 8, trash.bottom());
            assertTrue(trash.x() > 0 && trash.y() > EquipmentTab.FRAME_TOP);
        }
    }

    @Test
    void trashNeverCoversEquipmentOrStorageSlots() {
        for (int slots : new int[]{0, 40, 200}) {
            EquipmentGridLayout grid = EquipmentGridLayout.of(1000, 600, slots);
            Rect trash = PanelActionLayout.trash(grid.width(), grid.height());
            for (EquipmentTab tab : EquipmentTab.values()) {
                for (int i = 0; i < 60; i++) {
                    Rect cell = grid.fixed(i, tab);
                    if (cell != null) assertFalse(cell.intersects(trash), tab + " slot " + i);
                }
            }
            for (int i = 0; i < grid.capacity(); i++) assertFalse(grid.cell(i).intersects(trash), "curio " + i);
        }
        for (int capacity : new int[]{27, 54, 120}) {
            EquipmentStorageLayout layout = EquipmentStorageLayout.of(400, 300, capacity);
            Rect trash = PanelActionLayout.trash(layout.width(), layout.height());
            for (int i = 0; i < 27; i++) assertFalse(layout.inventory(i).intersects(trash));
            for (int i = 0; i < 9; i++) assertFalse(layout.hotbar(i).intersects(trash));
        }
    }

    @Test
    void railColumnRunsFromTheGridTopToAboveTheTrashBesideTheScrollbar() {
        EquipmentStorageLayout layout = EquipmentStorageLayout.of(400, 300, 120);
        Rect rail = PanelActionLayout.rail(layout.width(), layout.height(), EquipmentStorageLayout.GRID_Y, layout.contentRight());
        Rect trash = PanelActionLayout.trash(layout.width(), layout.height());
        assertEquals(EquipmentStorageLayout.GRID_Y, rail.y());
        assertTrue(rail.x() > layout.scrollbar().right(), "right of the scrollbar");
        assertTrue(rail.right() <= layout.width() - 1, "inside the frame");
        assertFalse(rail.intersects(trash));
        assertTrue(rail.height() >= 4 * 18 + 3 * 2, "room for every rail button");
        for (int i = 0; i < 27; i++) assertFalse(rail.intersects(layout.inventory(i)));
        for (int i = 0; i < 120; i++) {
            Rect cell = layout.cell(i, 0);
            if (cell != null) assertFalse(rail.intersects(cell), "storage " + i);
        }
    }

    @Test
    void noRailWhereTheContentReachesTheEdge() {
        assertNull(PanelActionLayout.rail(340, 236, 54, 330));
        assertNull(PanelActionLayout.rail(340, 70, 54, 100), "no height left above the trash");
    }
}
