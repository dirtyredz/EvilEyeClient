package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The classification a storage tab publishes, keyed by authoritative slot index: a Sophisticated menu's upgrade
 * slots are numbered after {@code menu.slots}, so the record must hold indices beyond that list and leave unclassified
 * indices unreachable.
 */
class PanelStorageSlotPlacerTest {
    @Test
    void unclassifiedIndicesAreUnreachablePlaceholders() {
        PanelStorageSlotPlacer.Classification placed = new PanelStorageSlotPlacer.Classification(4);
        for (int i = 0; i < 4; i++) {
            assertEquals(Kind.PLACEHOLDER, placed.kinds()[i]);
            assertFalse(placed.onScreen()[i]);
            assertFalse(EquipmentInteractionPolicy.interactable(placed.kinds()[i], placed.onScreen()[i], false));
        }
    }

    @Test
    void upgradeIndicesBeyondTheMenuListAreRecordedAsDirectOnlyTargets() {
        int menuSlots = 63;
        PanelStorageSlotPlacer.Classification placed = new PanelStorageSlotPlacer.Classification(menuSlots + 3 + 10);
        placed.put(menuSlots, Kind.UPGRADE, true);
        placed.put(menuSlots + 4, Kind.UPGRADE, false);
        assertEquals(Kind.UPGRADE, placed.kinds()[menuSlots]);
        assertTrue(EquipmentInteractionPolicy.interactable(placed.kinds()[menuSlots], placed.onScreen()[menuSlots], false));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.UPGRADE), "never a gesture target");
        assertFalse(EquipmentInteractionPolicy.interactable(placed.kinds()[menuSlots + 4], placed.onScreen()[menuSlots + 4], false),
                "a covered or off-page upgrade slot cannot be clicked");
    }

    @Test
    void indicesOutsideTheRecordAreIgnoredNotThrown() {
        PanelStorageSlotPlacer.Classification placed = new PanelStorageSlotPlacer.Classification(2);
        placed.put(-1, Kind.STORAGE, true);
        placed.put(2, Kind.STORAGE, true);
        assertArrayEquals(new Kind[]{Kind.PLACEHOLDER, Kind.PLACEHOLDER}, placed.kinds());
    }
}
