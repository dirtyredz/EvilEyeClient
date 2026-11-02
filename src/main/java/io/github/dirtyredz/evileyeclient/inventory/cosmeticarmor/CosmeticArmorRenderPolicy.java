package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

/**
 * What one armour position shows. Pure. Precedence (Cosmetic Armor Reworked's): "show skin" hides the position
 * entirely; otherwise a cosmetic stack replaces the worn one's appearance; otherwise the worn armour shows. The local
 * display switch turns cosmetics off but keeps skin flags.
 */
public final class CosmeticArmorRenderPolicy {
    /** The outcome for one position. */
    public enum Choice { REAL, COSMETIC, HIDDEN }

    private CosmeticArmorRenderPolicy() {
    }

    public static Choice choose(boolean hasCosmetic, boolean skin, boolean showCosmetics) {
        if (skin) {
            return Choice.HIDDEN;
        }
        return hasCosmetic && showCosmetics ? Choice.COSMETIC : Choice.REAL;
    }
}
