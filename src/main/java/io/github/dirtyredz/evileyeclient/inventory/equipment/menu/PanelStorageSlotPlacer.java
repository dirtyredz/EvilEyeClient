package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.function.Predicate;

/**
 * Maps a storage tab's storage and player slots to the cells the panel draws them in, recording each in a
 * {@link SlotClassification}. Storage rows scrolled out of view and cells a panel overlay covers leave the panel: never
 * drawn, hovered or clicked. The generic classify/move mechanics are {@link SlotClassification} and
 * {@link EquipmentSlotPlacer#put}; only the storage-list mapping lives here.
 */
public final class PanelStorageSlotPlacer {
    private PanelStorageSlotPlacer() {
    }

    /**
     * Moves every slot of {@code menuSlots}: position {@code i} in the list is classified by {@code mapping} (storage
     * cell, player cell, or neither: unreachable), and lands in {@code layout} at storage scroll {@code scroll} unless
     * {@code covered} says its cell is under something else.
     */
    public static void place(List<Slot> menuSlots, StorageSlots mapping, EquipmentStorageLayout layout, int scroll,
                             Kind storageKind, Predicate<Rect> covered, SlotClassification out) {
        for (int i = 0; i < menuSlots.size(); i++) {
            Slot slot = menuSlots.get(i);
            Kind kind = Kind.PLACEHOLDER;
            Rect cell = null;
            if (i < mapping.storage().length && mapping.storage()[i] >= 0) {
                kind = storageKind;
                cell = layout.cell(mapping.storage()[i], scroll);
            } else if (i < mapping.player().length && mapping.player()[i] >= 0) {
                kind = Kind.INVENTORY;
                int player = mapping.player()[i];
                cell = player < StorageSlots.MAIN ? layout.inventory(player) : layout.hotbar(player - StorageSlots.MAIN);
            }
            if (cell != null && covered.test(cell)) {
                cell = null;
            }
            out.place(slot, kind, cell);
        }
    }
}
