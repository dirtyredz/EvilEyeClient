package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BackpackSettingsLayoutTest {
    @Test void dockUsesWindowHeightLessTheStorageMarginAndGridNeverOverlapsIt() {
        for (int height : new int[]{244, 360, 720}) {
            var layout = BackpackSettingsLayout.of(363, height, 140, 144);
            assertEquals(Math.max(EquipmentStorageLayout.MIN_HEIGHT, height - 2 * EquipmentStorageLayout.verticalMargin(height)),
                    layout.height());
            assertTrue(layout.grid().x() >= layout.dock().x() + layout.dock().width());
            assertTrue(layout.grid().x() + layout.grid().width() <= layout.width() - 8);
            assertTrue(layout.templates().y() >= layout.grid().y() + layout.grid().height());
            if (layout.maxGridScroll() > 0) assertNull(layout.cell(0, layout.maxGridScroll()));
            assertNotNull(layout.cell(143, layout.maxGridScroll()));
        }
    }

    /** 0.15.5 kept 4 px above and below, so the panel (and its template buttons) reached the HUD hotbar and EMI's bar. */
    @Test void settingsPanelKeepsTheSameClearSpaceAsTheStorageTabs() {
        for (int height : new int[]{292, 360, 540, 720}) {
            var settings = BackpackSettingsLayout.of(640, height, 140, 108);
            int top = (height - settings.height()) / 2;
            assertEquals(EquipmentStorageLayout.VERTICAL_MARGIN, top, "clear space above at screen height " + height);
            assertEquals(EquipmentStorageLayout.VERTICAL_MARGIN, height - top - settings.height(), "and below");
        }
        // A short screen shrinks the margin, never the panel below its minimum height.
        var short240 = BackpackSettingsLayout.of(640, 244, 140, 108);
        assertEquals(EquipmentStorageLayout.MIN_HEIGHT, short240.height());
    }

    @Test void everySettingsModeControlIsInsideThePanelFrame() {
        for (int screenHeight : new int[]{244, 292, 360, 720}) {
            for (int tabWidth : new int[]{60, 140, 400}) {
                var layout = BackpackSettingsLayout.of(640, screenHeight, tabWidth, 108);
                Rect interior = new Rect(1, EquipmentTab.FRAME_TOP + 1, layout.width() - 2, layout.height() - EquipmentTab.FRAME_TOP - 2);
                Rect trash = PanelActionLayout.trash(layout.width(), layout.height());
                for (Rect r : new Rect[]{layout.dock(), layout.grid(), layout.templates()}) {
                    assertTrue(r.width() > 0 && r.height() > 0, r.toString());
                    assertTrue(r.x() >= interior.x() && r.y() >= interior.y() && r.right() <= interior.right()
                            && r.bottom() <= interior.bottom(), r + " outside " + interior + " at " + screenHeight);
                    assertFalse(r.intersects(trash), r + " overlaps the trash button");
                }
                assertFalse(layout.dock().intersects(layout.grid()));
                assertFalse(layout.dock().intersects(layout.templates()));
                assertFalse(layout.grid().intersects(layout.templates()));
            }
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
