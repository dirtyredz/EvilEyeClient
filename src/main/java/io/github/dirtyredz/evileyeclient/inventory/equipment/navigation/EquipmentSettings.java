package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

/**
 * Equipment panel presentation.
 *
 * @param enabled open the equipment panel from the Curios key and inventory button when the server supports it
 *                (off keeps the stock Curios screen)
 */
public record EquipmentSettings(boolean enabled) {
    public static final EquipmentSettings DEFAULT = new EquipmentSettings(true);
}
