package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import net.minecraft.world.inventory.Slot;

import java.util.Arrays;

/**
 * Kind and on-screen state per slot, keyed by the slot's authoritative {@code Slot.index} (a Sophisticated menu numbers
 * its upgrade and ghost slots after {@code menu.slots}, so the caller sizes the record). Indices nobody classified stay
 * unreachable placeholders. Any panel screen fills one, however it maps its slots to cells.
 */
public final class SlotClassification {
    private final Kind[] kinds;
    private final boolean[] onScreen;

    public SlotClassification(int size) {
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

    /** Puts {@code slot} into {@code cell} (off the panel when null) and records it as {@code kind}. */
    public void place(Slot slot, Kind kind, Rect cell) {
        put(slot.index, kind, EquipmentSlotPlacer.put(slot, cell));
    }

    public Kind[] kinds() {
        return kinds;
    }

    public boolean[] onScreen() {
        return onScreen;
    }
}
