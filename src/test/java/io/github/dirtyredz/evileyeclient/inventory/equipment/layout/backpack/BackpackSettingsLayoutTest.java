package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BackpackSettingsLayoutTest {
    @Test void dockUsesWindowHeightAndGridNeverOverlapsIt() {
        for (int height : new int[]{244, 360, 720}) {
            var layout = BackpackSettingsLayout.of(363, height, 140, 144);
            assertEquals(height - 8, layout.height());
            assertTrue(layout.grid().x() >= layout.dock().x() + layout.dock().width());
            assertTrue(layout.grid().x() + layout.grid().width() <= layout.width() - 8);
            assertTrue(layout.templates().y() >= layout.grid().y() + layout.grid().height());
            if (layout.maxGridScroll() > 0) assertNull(layout.cell(0, layout.maxGridScroll()));
            assertNotNull(layout.cell(143, layout.maxGridScroll()));
        }
    }

    @Test void scrollingClampsAndLastPartialRowRemainsReachable() {
        var layout = BackpackSettingsLayout.of(640, 360, 180, 109);
        assertEquals(0, layout.clampGridScroll(-1));
        assertEquals(layout.maxGridScroll(), layout.clampGridScroll(999));
        assertNotNull(layout.cell(108, 999));
        assertNull(layout.cell(109, 999));
        assertEquals(0, layout.clampDockScroll(-10, 800));
        assertEquals(800 - layout.dock().height(), layout.clampDockScroll(9999, 800));
    }

    @Test void wideCategoriesKeepAtLeastOneGhostColumnAndFooterClear() {
        var layout = BackpackSettingsLayout.of(348, 244, 500, 108);
        assertTrue(layout.columns() >= 1);
        assertTrue(layout.grid().right() <= layout.width() - 8);
        assertTrue(layout.dock().bottom() <= layout.templates().y());
        assertTrue(layout.templates().right() < layout.width());
        assertNotNull(layout.cell(107, layout.maxGridScroll()));
    }
}
