package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import net.minecraft.world.inventory.Slot;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * Places a storage tab's storage and player slots where the panel draws them and records what each one is, keyed by
 * the slot's authoritative {@code Slot.index} (a Sophisticated menu numbers its upgrade slots after {@code menu.slots},
 * so the record is sized by the caller and other slots can be added with {@link Classification#put}). Storage rows
 * scrolled out of view and cells a panel overlay covers leave the panel: never drawn, hovered or clicked.
 */
public final class PanelStorageSlotPlacer {
    private PanelStorageSlotPlacer() {
    }

    /** Kind and on-screen state per slot index; indices nobody classified stay unreachable placeholders. */
    public static final class Classification {
        private final Kind[] kinds;
        private final boolean[] onScreen;

        public Classification(int size) {
            kinds = new Kind[size];
            onScreen = new boolean[size];
            Arrays.fill(kinds, Kind.PLACEHOLDER);
        }

        /** Records {@code index}; out-of-range indices are ignored (a menu that changed under the caller). */
        public void put(int index, Kind kind, boolean shown) {
            if (index >= 0 && index < kinds.length) {
                kinds[index] = kind;
                onScreen[index] = shown;
            }
        }

        public Kind[] kinds() {
            return kinds;
        }

        public boolean[] onScreen() {
            return onScreen;
        }
    }

    /**
     * Moves every slot of {@code menuSlots}: position {@code i} in the list is classified by {@code mapping} (storage
     * cell, player cell, or neither: unreachable), and lands in {@code layout} at storage scroll {@code scroll} unless
     * {@code covered} says its cell is under something else.
     */
    public static void place(List<Slot> menuSlots, StorageSlots mapping, EquipmentStorageLayout layout, int scroll,
                             Kind storageKind, Predicate<Rect> covered, Classification out) {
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
            out.put(slot.index, kind, put(slot, cell));
        }
    }

    /** Puts {@code slot} into {@code cell}, or off the panel when null; true when it is on the panel. */
    public static boolean put(Slot slot, Rect cell) {
        if (cell == null) {
            EquipmentSlotPlacer.moveOff(slot);
            return false;
        }
        EquipmentSlotPlacer.move(slot, cell);
        return true;
    }
}
