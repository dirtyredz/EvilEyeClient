package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentGridLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup.Corner;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SlotGroupTest {
    @Test void shadingAlternatesLikeACheckerboard() {
        SlotGroup g = new SlotGroup(0, 0, 9, 3, 0);
        assertTrue(g.light(0, 0));
        assertFalse(g.light(1, 0));
        assertFalse(g.light(0, 1));
        assertTrue(g.light(1, 1));
        assertTrue(g.light(8, 0));
    }

    @Test void phaseContinuesTheCheckerboardAcrossASplit() {
        List<SlotGroup> groups = SlotGroup.curios(new Rect(104, 54, 18, 18), 4, 9);
        assertEquals(2, groups.size());
        SlotGroup rest = groups.get(1);
        assertEquals(new Rect(104 - 1, 54 + 36 - 1, 20, 19), rest.border());
        // Global row 2, column 0 is light; global row 2, column 1 is dark.
        assertTrue(rest.light(0, 0));
        assertFalse(rest.light(1, 0));
    }

    @Test void oddRowSplitFlipsPhase() {
        SlotGroup rest = SlotGroup.curios(new Rect(0, 0, 18, 18), 4, 6).get(1);
        assertEquals(18, rest.y());
        assertFalse(rest.light(0, 0));
        assertTrue(rest.light(1, 0));
    }

    @Test void curioGroupsCoverEveryCellOnce() {
        for (int columns = 1; columns <= 12; columns++) {
            for (int count = 0; count <= 40; count++) {
                int cells = SlotGroup.curios(new Rect(0, 0, 18, 18), columns, count).stream()
                        .mapToInt(g -> g.columns() * g.rows()).sum();
                assertEquals(count, cells, columns + "x" + count);
            }
        }
    }

    @Test void borderMatchesCozyGridGeometry() {
        // CozyUI's 9x3 grid: cells x 7..168, y 83..135, outline x 6..169, y 82..136 (logical pixels).
        SlotGroup g = new SlotGroup(7, 83, 9, 3, 0);
        assertEquals(new Rect(6, 82, 164, 55), g.border());
        assertEquals(169, g.border().right() - 1);
        assertEquals(136, g.border().bottom() - 1);
        // The last row's separator line is the bottom edge.
        assertEquals(g.cell(0, 2).y() + 17, g.bottom().y());
    }

    @Test void cornersAndEdgesTileTheBorderWithoutOverlap() {
        for (int columns = 1; columns <= 9; columns++) {
            for (int rows = 1; rows <= 4; rows++) {
                SlotGroup g = new SlotGroup(10, 20, columns, rows, 0);
                Rect b = g.border();
                assertEquals(b.x(), g.corner(Corner.TOP_LEFT).x());
                assertEquals(b.right(), g.corner(Corner.TOP_RIGHT).right());
                assertEquals(b.bottom(), g.corner(Corner.BOTTOM_LEFT).bottom());
                assertEquals(g.top().right(), g.corner(Corner.TOP_RIGHT).x());
                assertEquals(g.left().bottom(), g.corner(Corner.BOTTOM_LEFT).y());
                assertTrue(g.top().width() >= 0 && g.left().height() >= 0, columns + "x" + rows);
                assertFalse(g.corner(Corner.TOP_LEFT).intersects(g.corner(Corner.TOP_RIGHT)));
                assertFalse(g.corner(Corner.TOP_LEFT).intersects(g.corner(Corner.BOTTOM_LEFT)));
            }
        }
    }

    @Test void cornerShadingFollowsTheCornerCell() {
        SlotGroup g = new SlotGroup(0, 0, 2, 2, 0);
        assertTrue(g.lightCorner(Corner.TOP_LEFT));
        assertFalse(g.lightCorner(Corner.TOP_RIGHT));
        assertFalse(g.lightCorner(Corner.BOTTOM_LEFT));
        assertTrue(g.lightCorner(Corner.BOTTOM_RIGHT));
    }

    @Test void fixedGroupsFollowTheTab() {
        EquipmentGridLayout layout = EquipmentGridLayout.of(640, 360, 20);
        List<SlotGroup> equipment = layout.fixedGroups(EquipmentTab.EQUIPMENT);
        assertEquals(6, equipment.size());
        assertEquals(1, layout.fixedGroups(EquipmentTab.COSMETICS).stream().filter(g -> g.rows() == 4).count());
        assertEquals(1, equipment.stream().filter(g -> g.rows() == 4).count());
        assertTrue(layout.fixedGroups(EquipmentTab.INFO).isEmpty());
    }

    @Test void craftingArrowSitsBetweenGridAndResultOutlines() {
        EquipmentGridLayout layout = EquipmentGridLayout.of(640, 360, 20);
        Rect result = layout.fixed(0, EquipmentTab.EQUIPMENT);
        Rect input = layout.fixed(1, EquipmentTab.EQUIPMENT);
        SlotGroup crafting = new SlotGroup(input.x(), input.y(), 2, 2, 0);
        SlotGroup resultGroup = new SlotGroup(result.x(), result.y(), 1, 1, 0);
        Rect arrow = SlotGroup.craftingArrow(result);
        assertEquals(3, resultGroup.border().x() - arrow.right());
        assertEquals(3, arrow.x() - crafting.border().right());
        // Vertically centred on the 2x2 grid like the result cell is.
        assertEquals(crafting.border().y() + crafting.border().height() / 2, result.y() + result.height() / 2 - 1 + 0);
        assertTrue(arrow.y() >= result.y() && arrow.bottom() <= result.bottom());
        assertFalse(arrow.intersects(crafting.border()) || arrow.intersects(resultGroup.border()));
    }
}
