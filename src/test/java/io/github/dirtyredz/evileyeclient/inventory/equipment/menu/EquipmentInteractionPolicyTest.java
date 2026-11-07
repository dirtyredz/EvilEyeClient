package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which equipment slots input may reach. */
class EquipmentInteractionPolicyTest {
    @Test
    void modalBlocksEverything() {
        for (Kind kind : Kind.values()) {
            assertFalse(EquipmentInteractionPolicy.interactable(kind, true, true), kind.toString());
        }
    }

    @Test
    void offScreenBlocksEverything() {
        for (Kind kind : Kind.values()) {
            assertFalse(EquipmentInteractionPolicy.interactable(kind, false, false), kind.toString());
        }
    }

    @Test
    void placeholdersAreNeverInteractable() {
        assertFalse(EquipmentInteractionPolicy.interactable(Kind.PLACEHOLDER, true, false));
        for (Kind kind : Kind.values()) {
            if (kind != Kind.PLACEHOLDER) {
                assertTrue(EquipmentInteractionPolicy.interactable(kind, true, false), kind.toString());
            }
        }
    }

    @Test
    void onlyInventoryCraftingAndStorageAreAutomaticTargets() {
        for (Kind kind : Kind.values()) {
            boolean expected = kind == Kind.INVENTORY || kind == Kind.CRAFTING || kind == Kind.STORAGE;
            assertEquals(expected, EquipmentInteractionPolicy.automaticTarget(kind), kind.toString());
        }
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.COSMETIC_ARMOR));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.CURIO));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.COSMETIC_CURIO));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.ARMOR));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.OFFHAND));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.UPGRADE));
        assertTrue(EquipmentInteractionPolicy.interactable(Kind.UPGRADE, true, false));
        assertFalse(EquipmentInteractionPolicy.automaticTarget(Kind.DISPOSAL), "a gesture never sends items into the trash");
        assertTrue(EquipmentInteractionPolicy.interactable(Kind.DISPOSAL, true, false), "but a direct click does");
        assertFalse(EquipmentInteractionPolicy.interactable(Kind.DISPOSAL, false, false), "off screen, not even that");
    }

    @Test
    void fixedKindMapsMenuIndices() {
        assertEquals(Kind.RESULT, EquipmentInteractionPolicy.fixedKind(0));
        assertEquals(Kind.CRAFTING, EquipmentInteractionPolicy.fixedKind(1));
        assertEquals(Kind.CRAFTING, EquipmentInteractionPolicy.fixedKind(4));
        assertEquals(Kind.ARMOR, EquipmentInteractionPolicy.fixedKind(5));
        assertEquals(Kind.ARMOR, EquipmentInteractionPolicy.fixedKind(8));
        assertEquals(Kind.INVENTORY, EquipmentInteractionPolicy.fixedKind(9));
        assertEquals(Kind.INVENTORY, EquipmentInteractionPolicy.fixedKind(44));
        assertEquals(Kind.OFFHAND, EquipmentInteractionPolicy.fixedKind(45));
        assertEquals(Kind.COSMETIC_ARMOR, EquipmentInteractionPolicy.fixedKind(46));
        assertEquals(Kind.COSMETIC_ARMOR, EquipmentInteractionPolicy.fixedKind(49));
        assertEquals(Kind.PLACEHOLDER, EquipmentInteractionPolicy.fixedKind(50));
    }

    @Test
    void resetsInputOnEitherChange() {
        assertFalse(EquipmentInteractionPolicy.resetsInput(false, false));
        assertTrue(EquipmentInteractionPolicy.resetsInput(true, false));
        assertTrue(EquipmentInteractionPolicy.resetsInput(false, true));
        assertTrue(EquipmentInteractionPolicy.resetsInput(true, true));
    }
}
