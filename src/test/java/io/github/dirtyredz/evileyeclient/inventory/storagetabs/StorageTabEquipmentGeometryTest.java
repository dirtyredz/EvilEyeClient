package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 0.11.0 regression (the owner's screenshot is 1091 x 816 px at GUI scale 3, i.e. a 363 x 272 GUI window): the equipment panel
 * is 340 x 236 and centred, leaving 18 px above and 18 px below. The 20 px tab row (18 px tab plus 2 px gap) fits in
 * neither, so the storage tabs were never shown. They now live inside the panel's own tab strip, which always exists.
 */
class StorageTabEquipmentGeometryTest {
    /** GUI-scaled window sizes: the owner's 363 x 272, 1080p at scales 2, 3 and 4, 1440p at 3. */
    private static final int[][] SCREENS = {{363, 272}, {960, 540}, {640, 360}, {480, 270}, {640, 360}, {853, 480}};

    private static Rect panel(int w, int h) {
        EquipmentGridLayout grid = EquipmentGridLayout.of(w, h, 40);
        Rect at = grid.place(w, h, List.of()).orElseThrow();
        return new Rect(at.x(), at.y(), grid.width(), grid.height());
    }

    @Test
    void theRowAroundThePanelHasNoRoomOnTheOwnersScreen() {
        Rect screen = new Rect(0, 0, 363, 272);
        Rect panel = panel(363, 272);
        assertEquals(18, panel.y());
        assertEquals(236, panel.height());
        assertTrue(StorageTabLayout.place(panel, screen, 2, List.of()).isEmpty(),
                "above and below both clip at on the 363 x 272 GUI window: this is the 0.11.0 bug");
    }

    @Test
    void theStripHoldsTheTabsOnEveryScreenSizeClearOfThePanelTabs() {
        for (int[] s : SCREENS) {
            Rect panel = panel(s[0], s[1]);
            List<Rect> row = StorageTabLayout.inStrip(panel, 2);
            assertEquals(2, row.size());
            Rect strip = new Rect(panel.x(), panel.y(), panel.width(), EquipmentTab.FRAME_TOP);
            for (Rect tab : row) {
                assertTrue(tab.x() >= strip.x() && tab.right() <= strip.right() && tab.y() >= strip.y()
                        && tab.bottom() <= strip.bottom(), "inside the strip on " + s[0] + "x" + s[1]);
                for (EquipmentTab t : EquipmentTab.values()) {
                    for (boolean selected : new boolean[]{true, false}) {
                        assertFalse(tab.intersects(t.bounds(panel.width(), selected).offset(panel.x(), panel.y())));
                    }
                }
            }
            assertFalse(row.get(0).intersects(row.get(1)));
            assertEquals(panel.right() - StorageTabLayout.STRIP_MARGIN, row.get(0).right());
        }
    }
}
