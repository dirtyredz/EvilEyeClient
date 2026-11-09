package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackSettingsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.SlotClassification;
import net.minecraft.world.inventory.Slot;

import java.util.List;

/**
 * Pages the settings menu's ghost (upgrade-template) slots through the grid: the scroll position and the placement of
 * each ghost slot into its cell or off the panel. Every ghost slot is {@link Kind#UPGRADE}, reachable by direct clicks
 * only. The cell mapping is {@link BackpackSettingsLayout#cell}; the classify and move mechanics are
 * {@link SlotClassification}'s.
 */
final class SettingsGhostSlots {
    private int scroll;

    /** Scrolls by {@code rows}; the next {@link #place} clamps it. */
    void scrollBy(int rows) {
        scroll += rows;
    }

    /** The visible first row (clamped by the last {@link #place}). */
    int scroll() {
        return scroll;
    }

    /** Places {@code ghostSlots} in the grid of {@code layout}; {@code menuSlotCount} sizes the classification. */
    SlotClassification place(List<? extends Slot> ghostSlots, int menuSlotCount, BackpackSettingsLayout layout) {
        scroll = layout.clampGridScroll(scroll);
        SlotClassification placed = new SlotClassification(menuSlotCount);
        for (int i = 0; i < ghostSlots.size(); i++) {
            placed.place(ghostSlots.get(i), Kind.UPGRADE, layout.cell(i, scroll));
        }
        return placed;
    }
}
