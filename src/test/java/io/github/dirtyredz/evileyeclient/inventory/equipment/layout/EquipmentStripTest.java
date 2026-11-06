package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.storagetabs.StorageTabLayout;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentStripTest {
    private static final Rect PANEL = new Rect(10, 20, 340, 236);

    @Test
    void slotsPackAgainstTheRightMarginFirstRightmostLevelWithUnselectedTabs() {
        List<Rect> slots = EquipmentStrip.trailingSlots(PANEL, 2, 18, 2);
        assertEquals(new Rect(PANEL.right() - EquipmentTab.MARGIN - 18, 20 + EquipmentTab.FRAME_TOP - 1 - 18, 18, 18), slots.get(0));
        assertEquals(slots.get(0).x() - 20, slots.get(1).x());
        assertEquals(slots.get(0).y(), slots.get(1).y());
    }

    @Test
    void slotsStayInsideTheStripAndClearOfPanelTabs() {
        for (Rect slot : EquipmentStrip.trailingSlots(PANEL, 3, 18, 2)) {
            assertTrue(slot.y() >= PANEL.y() && slot.bottom() <= PANEL.y() + EquipmentTab.FRAME_TOP);
            for (EquipmentTab tab : EquipmentTab.values()) {
                assertFalse(slot.intersects(tab.bounds(PANEL.width(), false).offset(PANEL.x(), PANEL.y())));
                assertFalse(slot.intersects(tab.bounds(PANEL.width(), true).offset(PANEL.x(), PANEL.y())));
            }
        }
    }

    @Test
    void aStripTooNarrowForAllSlotsReturnsOnlyThoseThatFit() {
        Rect narrow = new Rect(0, 0, EquipmentStrip.tabsEnd() + EquipmentTab.MARGIN + 18 + 2, 100);
        assertEquals(1, EquipmentStrip.trailingSlots(narrow, 3, 18, 2).size());
        assertTrue(EquipmentStrip.trailingSlots(PANEL, 0, 18, 2).isEmpty());
    }

    @Test
    void layoutStyleFollowsTheScreenKind() {
        Rect screen = new Rect(0, 0, 363, 272);
        assertEquals(StorageTabLayout.Style.STRIP, StorageTabLayout.slots(true, PANEL, screen, 1, List.of()).orElseThrow().get(0).style());
        Rect inventory = new Rect(100, 60, 176, 166);
        assertEquals(StorageTabLayout.Style.ROW, StorageTabLayout.slots(false, inventory, screen, 1, List.of()).orElseThrow().get(0).style());
    }
}
