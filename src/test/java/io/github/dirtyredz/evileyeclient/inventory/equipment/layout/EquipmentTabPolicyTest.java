package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Visible tab order, selection fallback, transitions and strip geometry by visible index. */
class EquipmentTabPolicyTest {
    @Test
    void equipmentViewsLeadAndStorageFollows() {
        assertEquals(List.of(PanelTab.EQUIPMENT, PanelTab.COSMETICS, PanelTab.INFO), EquipmentTabPolicy.visible(false, false));
        assertEquals(List.of(PanelTab.EQUIPMENT, PanelTab.COSMETICS, PanelTab.INFO, PanelTab.ENDER), EquipmentTabPolicy.visible(false, true));
        assertEquals((int) java.util.Arrays.stream(PanelTab.values()).filter(PanelTab::strip).count(), EquipmentTabPolicy.visible(true, true).size());
        assertFalse(EquipmentTabPolicy.visible(true, true).contains(PanelTab.TRASH), "the trash is never a strip tab");
    }

    @Test
    void aVanishedTabFallsBackToEquipment() {
        List<PanelTab> visible = EquipmentTabPolicy.visible(false, true);
        assertEquals(PanelTab.ENDER, EquipmentTabPolicy.selection(PanelTab.ENDER, visible));
        assertEquals(PanelTab.EQUIPMENT, EquipmentTabPolicy.selection(PanelTab.BACKPACK, visible));
    }

    @Test
    void onlySwitchesBetweenServerMenusAreTransitions() {
        assertFalse(PanelTab.EQUIPMENT.needsTransition(PanelTab.COSMETICS));
        assertFalse(PanelTab.INFO.needsTransition(PanelTab.EQUIPMENT));
        assertTrue(PanelTab.COSMETICS.needsTransition(PanelTab.BACKPACK));
        assertTrue(PanelTab.BACKPACK.needsTransition(PanelTab.ENDER));
        assertTrue(PanelTab.ENDER.needsTransition(PanelTab.INFO));
        assertTrue(PanelTab.TRASH.needsTransition(PanelTab.EQUIPMENT));
        assertTrue(PanelTab.BACKPACK.needsTransition(PanelTab.TRASH));
        assertEquals("trash", PanelTab.TRASH.target());
        for (EquipmentTab tab : EquipmentTab.values()) {
            assertEquals(tab, PanelTab.of(tab).equipmentTab());
        }
    }

    @Test
    void equipmentViewsKeepTheirOldPlaces() {
        for (EquipmentTab tab : EquipmentTab.values()) {
            assertEquals(EquipmentStrip.tab(tab.ordinal(), true), tab.bounds(340, true));
            assertEquals(EquipmentStrip.tab(tab.ordinal(), false), tab.bounds(340, false));
        }
    }

    @Test
    void allFiveTabsFitEveryPanelWidthWithoutOverlap() {
        int five = (int) java.util.Arrays.stream(PanelTab.values()).filter(PanelTab::strip).count();
        assertTrue(EquipmentStrip.fits(five, 340), "equipment panel");
        assertTrue(EquipmentStrip.fits(five, 176), "a nine-column backpack screen");
        assertFalse(EquipmentStrip.fits(five, 150));
        for (int i = 0; i < five; i++) {
            Rect selected = EquipmentStrip.tab(i, true);
            assertEquals(EquipmentTab.FRAME_TOP + 1, selected.bottom(), "the selected tab joins the frame");
            assertTrue(selected.right() <= 176 - EquipmentTab.MARGIN);
            for (int j = 0; j < five; j++) {
                if (i != j) {
                    assertFalse(selected.intersects(EquipmentStrip.tab(j, false)));
                }
            }
        }
    }
}
