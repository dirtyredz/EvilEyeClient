package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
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

    @Test void lastRowCellDropsTheSeparatorSoTheOutlineOwnsThatRow() {
        SlotGroup g = new SlotGroup(7, 83, 9, 3, 0);
        assertEquals(18, g.cell(0, 0).height());
        assertEquals(18, g.cell(4, 1).height());
        assertEquals(17, g.cell(8, 2).height());
        assertEquals(g.bottom().y(), g.cell(8, 2).bottom());
        assertEquals(17, new SlotGroup(0, 0, 9, 1, 0).cell(3, 0).height());
    }

    @Test void cellsSampleCleanInteriorArtNeverTheArcRowOrColumn() {
        // CozyUI interior row 1 starts at y=101: no arc pixels, light cell at column 1 (x=25), dark at column 0 (x=7).
        SlotGroup g = new SlotGroup(0, 0, 2, 2, 0);
        Blit light = SlotGroupArt.cell(g, 0, 0);
        Blit dark = SlotGroupArt.cell(g, 1, 0);
        assertEquals(25, light.u());
        assertEquals(7, dark.u());
        assertEquals(101, light.v());
        assertEquals(101, dark.v());
        // Source rows 83 and 84 (arc) are not touched by any cell blit.
        for (Blit b : SlotGroupArt.cells(new SlotGroup(0, 0, 9, 3, 0))) {
            assertTrue(b.v() >= 101, "cell sampled above the interior row: " + b);
        }
    }

    @Test void arcsPaintOnlyTheCurveNotTheOutsideOfTheCorner() {
        SlotGroup g = new SlotGroup(10, 20, 4, 2, 0);
        Rect b = g.border();
        List<Blit> outline = SlotGroupArt.outline(g);
        // The outermost pixel of each corner is panel colour in the art, so nothing may draw there.
        for (int[] p : new int[][]{{b.x(), b.y()}, {b.right() - 1, b.y()}, {b.x(), b.bottom() - 1}, {b.right() - 1, b.bottom() - 1}}) {
            assertFalse(covers(outline, p[0], p[1]), "outer corner pixel painted at " + p[0] + "," + p[1]);
        }
        // The pixels beside it along each edge are outline.
        assertTrue(covers(outline, b.x() + 2, b.y()));
        assertTrue(covers(outline, b.x(), b.y() + 2));
        assertTrue(covers(outline, b.right() - 3, b.bottom() - 1));
        assertTrue(covers(outline, b.right() - 1, b.bottom() - 3));
        for (Blit blit : outline) {
            assertTrue(blit.x() >= b.x() && blit.y() >= b.y() && blit.x() + blit.w() <= b.right()
                    && blit.y() + blit.h() <= b.bottom(), "outline blit outside the border: " + blit);
        }
    }

    @Test void arrowIsASilhouetteWithNoBackgroundBox() {
        List<Blit> arrow = SlotGroupArt.arrow(new Rect(64, 80, 18, 18));
        Rect box = SlotGroup.craftingArrow(new Rect(64, 80, 18, 18));
        // The four corners of the 12x10 region are art background in CozyUI and must stay unpainted.
        assertFalse(covers(arrow, box.x(), box.y()));
        assertFalse(covers(arrow, box.right() - 1, box.y()));
        assertFalse(covers(arrow, box.x(), box.bottom() - 1));
        assertFalse(covers(arrow, box.right() - 1, box.bottom() - 1));
        assertFalse(covers(arrow, box.x(), box.y() + 1));
        // The shaft and head are painted.
        assertTrue(covers(arrow, box.x(), box.y() + 3));
        assertTrue(covers(arrow, box.x() + 10, box.y() + 4));
        assertTrue(covers(arrow, box.x() + 7, box.y()));
        // Every blit lands inside the arrow box and samples the matching source pixel (137,31).
        for (Blit b : arrow) {
            assertEquals(137 + (b.x() - box.x()), b.u());
            assertEquals(31 + (b.y() - box.y()), b.v());
        }
    }

    @Test void pixelMaskMergesRuns() {
        List<Blit> blits = new PixelMask("##.#", "....").blits(5, 6, 100, 200);
        assertEquals(List.of(Blit.copy(5, 6, 2, 1, 100, 200), Blit.copy(8, 6, 1, 1, 103, 200)), blits);
    }

    private static boolean covers(List<Blit> blits, int x, int y) {
        return blits.stream().anyMatch(b -> x >= b.x() && x < b.x() + b.w() && y >= b.y() && y < b.y() + b.h());
    }

    @Test void fixedGroupsFollowTheTab() {
        EquipmentGridLayout layout = EquipmentGridLayout.of(640, 360, 20);
        List<SlotGroup> equipment = SlotGroups.fixed(layout, EquipmentTab.EQUIPMENT);
        assertEquals(6, equipment.size());
        assertEquals(1, SlotGroups.fixed(layout, EquipmentTab.COSMETICS).stream().filter(g -> g.rows() == 4).count());
        assertEquals(1, equipment.stream().filter(g -> g.rows() == 4).count());
        assertTrue(SlotGroups.fixed(layout, EquipmentTab.INFO).isEmpty());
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
