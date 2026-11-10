package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Ender tab's geometry: growth, scrolling and the fixed inventory block. */
class EquipmentStorageLayoutTest {
    @Test
    void aPouchFitsTheSmallestSupportedGuiWithoutScrolling() {
        EquipmentStorageLayout layout = EquipmentStorageLayout.of(363, 272, 27);
        assertEquals(3, layout.visibleRows());
        assertEquals(0, layout.maxScroll());
        assertEquals(EquipmentStorageLayout.MIN_HEIGHT, layout.height(), "three rows keep the equipment panel's height");
        assertTrue(layout.fits(363, 272));
        assertNull(layout.scrollbar());
    }

    @Test
    void largeBagsGrowThenScrollWholeRows() {
        EquipmentStorageLayout small = EquipmentStorageLayout.of(363, 272, 54);
        assertEquals(6, small.totalRows());
        assertTrue(small.fits(363, 272), "never taller than the screen");
        EquipmentStorageLayout tall = EquipmentStorageLayout.of(640, 360, 54);
        assertEquals(6, tall.visibleRows(), "a tall screen shows every row");
        assertEquals(0, tall.maxScroll());
        EquipmentStorageLayout cramped = EquipmentStorageLayout.of(363, 250, 54);
        assertTrue(cramped.maxScroll() > 0, "a short screen scrolls");
        assertTrue(cramped.fits(363, 250));
        assertNotNull(cramped.scrollbar());
        assertEquals(cramped.maxScroll(), cramped.clampScroll(99));
        assertEquals(0, cramped.clampScroll(-3));
    }

    @Test
    void cellsScrollAndLeaveTheViewport() {
        EquipmentStorageLayout layout = EquipmentStorageLayout.of(363, 250, 54);
        assertEquals(new Rect(112, 54, 18, 18), layout.cell(0, 0));
        assertNull(layout.cell(0, 1), "the first row scrolls out");
        assertEquals(new Rect(112, 54, 18, 18), layout.cell(9, 1), "the second row moves up");
        assertNull(layout.cell(layout.visibleRows() * 9, 0), "rows past the viewport are off the panel");
        assertNull(layout.cell(-1, 0));
    }

    @Test
    void partialRowsCountAsRows() {
        assertEquals(2, EquipmentStorageLayout.of(640, 480, 10).totalRows());
        assertEquals(1, EquipmentStorageLayout.of(640, 480, 0).totalRows(), "a broken description still lays out");
    }

    @Test
    void inventoryAndHotbarKeepTheEquipmentPanelPositions() {
        for (int capacity : new int[]{9, 27, 54}) {
            EquipmentStorageLayout layout = EquipmentStorageLayout.of(363, 272, capacity);
            assertEquals(new Rect(112, layout.height() - 82, 18, 18), layout.inventory(0));
            assertEquals(new Rect(112 + 8 * 18, layout.height() - 82 + 2 * 18, 18, 18), layout.inventory(26));
            assertEquals(new Rect(112, layout.height() - 24, 18, 18), layout.hotbar(0));
            Rect grid = layout.grid();
            assertTrue(grid.bottom() <= layout.height() - 94, "the grid ends above the inventory heading");
            assertFalse(grid.intersects(layout.inventory(0)));
        }
    }

    @Test
    void theThumbStaysOnTheTrack() {
        EquipmentStorageLayout layout = EquipmentStorageLayout.of(363, 250, 54);
        Rect track = layout.scrollbar();
        for (int scroll = 0; scroll <= layout.maxScroll(); scroll++) {
            Rect thumb = layout.thumb(scroll);
            assertTrue(thumb.y() >= track.y() && thumb.bottom() <= track.bottom());
        }
        assertEquals(track.bottom(), layout.thumb(layout.maxScroll()).bottom());
    }

    @Test
    void theCentredPanelStaysClearOfTheHotbarAndTheViewerBarAtEveryGuiScale() {
        // Window heights of 1078 and 1440 px, 720 and 1080 at GUI scales 1-4, plus odd sizes.
        int[] screenHeights = {1078, 719, 539, 359, 269, 1079 / 3, 1079 / 2, 480, 360, 300, 292, 293};
        for (int height : screenHeights) {
            for (int capacity : new int[]{9, 27, 54, 108}) {
                EquipmentStorageLayout layout = EquipmentStorageLayout.of(640, height, capacity);
                int margin = EquipmentStorageLayout.verticalMargin(height);
                int top = (height - layout.height()) / 2;
                if (height >= EquipmentStorageLayout.MIN_HEIGHT + 2 * EquipmentStorageLayout.VERTICAL_MARGIN) {
                    assertTrue(top + layout.height() <= height - EquipmentStorageLayout.VERTICAL_MARGIN,
                            "bottom " + (top + layout.height()) + " clears the hotbar on a " + height + " px screen");
                    assertTrue(top >= EquipmentStorageLayout.VERTICAL_MARGIN);
                }
                assertTrue(layout.height() <= Math.max(EquipmentStorageLayout.MIN_HEIGHT, height - 2 * margin));
                assertTrue(layout.visibleRows() >= 1);
                // Scrolling absorbs the rest: the inventory block is always whole.
                assertEquals(layout.height() - 82, layout.inventory(0).y());
            }
        }
    }

    @Test
    void theMarginShrinksOnlyWhenTheMinimumPanelNeedsTheRoom() {
        assertEquals(EquipmentStorageLayout.VERTICAL_MARGIN, EquipmentStorageLayout.verticalMargin(1078));
        assertEquals(EquipmentStorageLayout.VERTICAL_MARGIN, EquipmentStorageLayout.verticalMargin(292));
        assertEquals(17, EquipmentStorageLayout.verticalMargin(270));
        assertEquals(4, EquipmentStorageLayout.verticalMargin(244));
        assertEquals(EquipmentStorageLayout.MIN_HEIGHT, EquipmentStorageLayout.of(640, 270, 108).height());
        EquipmentStorageLayout tall = EquipmentStorageLayout.of(640, 359, 108);
        assertTrue(tall.maxScroll() > 0, "a big bag on a 359 px screen scrolls instead of growing into the hotbar");
        assertEquals(8, tall.visibleRows());
    }
}
