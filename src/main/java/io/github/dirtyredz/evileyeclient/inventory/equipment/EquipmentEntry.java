package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;

/** Pre-opening checks shared by every entry point into the equipment panel. */
public final class EquipmentEntry {
    private EquipmentEntry() {
    }

    /** Whether the panel can be placed on a GUI-scaled screen of this size, clear of the sidebar. */
    public static boolean fits(int width, int height) {
        return EquipmentGridLayout.of(width,height,0).place(width,height,EquipmentScreen.reservations(width,height)).isPresent();
    }
}
