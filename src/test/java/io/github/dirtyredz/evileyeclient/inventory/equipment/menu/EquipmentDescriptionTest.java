package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * What each grid tab lists, and the note an empty one shows. The 0.11.1 Stable report: every Curios slot type there
 * has no cosmetic slot (slot data defaults {@code add_cosmetic} off), so the description holds only functional curios
 * and the Cosmetics tab was a heading over empty space.
 */
class EquipmentDescriptionTest {
    private static CompoundTag curio(int menu, String id, int index, boolean cosmetic) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Menu", menu);
        tag.putString("Id", id);
        tag.putInt("Index", index);
        tag.putBoolean("Cosmetic", cosmetic);
        tag.putString("Name", "curios.identifier." + id);
        return tag;
    }

    private static EquipmentDescription describe(CompoundTag... curios) {
        CompoundTag root = new CompoundTag();
        root.putInt("Protocol", EquipmentDescription.PROTOCOL);
        ListTag list = new ListTag();
        for (CompoundTag curio : curios) {
            list.add(curio);
        }
        root.put("Curios", list);
        return EquipmentDescription.read(root);
    }

    @Test
    void packWithoutCosmeticSlotsShowsTheNoteInsteadOfEmptySpace() {
        EquipmentDescription description = describe(curio(50, "back", 0, false), curio(51, "belt", 0, false), curio(52, "necklace", 0, false));
        assertEquals(3, description.shownOn(EquipmentTab.EQUIPMENT).size());
        assertEquals(0, description.shownOn(EquipmentTab.COSMETICS).size());
        assertNull(description.emptyNoteKey(EquipmentTab.EQUIPMENT));
        assertEquals("evileye_client.equipment.empty.cosmetics", description.emptyNoteKey(EquipmentTab.COSMETICS));
    }

    @Test
    void cosmeticSlotsListOnTheirOwnTabAndNeedNoNote() {
        EquipmentDescription description = describe(curio(50, "back", 0, false), curio(51, "back", 0, true));
        assertEquals(1, description.shownOn(EquipmentTab.COSMETICS).size());
        assertEquals(51, description.shownOn(EquipmentTab.COSMETICS).get(0).menuIndex());
        assertEquals(1, description.shownOn(EquipmentTab.EQUIPMENT).size());
        assertNull(description.emptyNoteKey(EquipmentTab.COSMETICS));
    }

    @Test
    void placeholdersAreNotListedAndTheInfoTabNeverNotes() {
        CompoundTag placeholder = curio(51, "back", 0, true);
        placeholder.putBoolean("Placeholder", true);
        EquipmentDescription description = describe(curio(50, "back", 0, false), placeholder);
        assertNotNull(description.emptyNoteKey(EquipmentTab.COSMETICS));
        assertNull(description.emptyNoteKey(EquipmentTab.INFO));
    }

    @Test
    void noCurioSlotsAtAllNotesTheEquipmentTabToo() {
        assertEquals("evileye_client.equipment.empty.equipment", describe().emptyNoteKey(EquipmentTab.EQUIPMENT));
    }
}
