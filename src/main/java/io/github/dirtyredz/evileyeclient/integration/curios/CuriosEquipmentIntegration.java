package io.github.dirtyredz.evileyeclient.integration.curios;

import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentEntry;

/**
 * Entry routing for Curios's own openers (its key, normally G, and its inventory button). Called by the Curios
 * mixins before Curios sends its opening request or touches the cursor: when {@link EquipmentEntry#tryOpen()} requests
 * the equipment panel, Curios's request is skipped; otherwise Curios proceeds exactly as before. Names no Curios type.
 */
public final class CuriosEquipmentIntegration {
    private CuriosEquipmentIntegration() {
    }

    /** True when the equipment panel was requested in place of Curios's screen. */
    public static boolean tryOpen() {
        return EquipmentEntry.tryOpen();
    }
}
