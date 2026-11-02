package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

/**
 * Cosmetic armour display on this client.
 *
 * @param showCosmetics draw cosmetic armour over worn armour; off shows the real equipment on every player
 *                      (skin flags still hide), like Cosmetic Armor Reworked's local display switch
 */
public record CosmeticArmorSettings(boolean showCosmetics) {
    public static final CosmeticArmorSettings DEFAULT = new CosmeticArmorSettings(true);
}
