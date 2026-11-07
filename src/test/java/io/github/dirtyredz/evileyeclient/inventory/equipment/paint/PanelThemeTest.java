package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Red only on the Trash Can; every other destination keeps the default teal, so leaving the trash restores it. */
class PanelThemeTest {
    @Test
    void onlyTheTrashIsRed() {
        for (PanelTab tab : PanelTab.values()) {
            assertEquals(tab == PanelTab.TRASH ? PanelTheme.TRASH : PanelTheme.DEFAULT, PanelTheme.of(tab), tab.toString());
        }
    }

    @Test
    void defaultKeepsTheOriginalColours() {
        assertEquals(0xf01b2428, PanelTheme.DEFAULT.panel());
        assertEquals(0xff8bc7bd, PanelTheme.DEFAULT.border());
        assertEquals(0xffd2fff4, PanelTheme.DEFAULT.borderHover());
        assertEquals(0xf0121b1f, PanelTheme.DEFAULT.tabIdle());
        assertEquals(0xffb1eee1, PanelTheme.DEFAULT.heading());
        assertEquals(0xff101618, PanelTheme.DEFAULT.track());
    }

    @Test
    void theTrashPaletteIsRedThroughout() {
        for (int colour : new int[]{PanelTheme.TRASH.panel(), PanelTheme.TRASH.border(), PanelTheme.TRASH.borderHover(),
                PanelTheme.TRASH.tabIdle(), PanelTheme.TRASH.heading(), PanelTheme.TRASH.track()}) {
            int r = colour >> 16 & 0xff, g = colour >> 8 & 0xff, b = colour & 0xff;
            assertTrue(r > g && r > b, Integer.toHexString(colour));
        }
        assertNotEquals(PanelTheme.TRASH.panel(), PanelTheme.TRASH.tabIdle(), "selected and unselected tabs differ");
        assertNotEquals(PanelTheme.TRASH.border(), PanelTheme.TRASH.borderHover());
    }
}
