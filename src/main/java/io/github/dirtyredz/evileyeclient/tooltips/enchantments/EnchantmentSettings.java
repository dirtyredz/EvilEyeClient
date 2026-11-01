package io.github.dirtyredz.evileyeclient.tooltips.enchantments;

/**
 * Enchantment description settings. Defaults are Enchantment Descriptions 21.1.11's (the pack's file
 * used an older key format the 1.21.1 version no longer reads, so its effective values were these).
 *
 * @param enabled             add descriptions at all
 * @param onlyBooks           only on enchanted books
 * @param onlyEnchantingTable only while the enchanting table screen is open
 * @param requireShift        only while Shift is held (a hint line shows otherwise)
 * @param color               description text colour, 0xRRGGBB
 */
public record EnchantmentSettings(boolean enabled, boolean onlyBooks, boolean onlyEnchantingTable, boolean requireShift,
                                  int color) {
    /** Minecraft's dark grey. */
    public static final int DARK_GRAY = 0x555555;
    public static final EnchantmentSettings DEFAULT = new EnchantmentSettings(true, false, false, false, DARK_GRAY);
}
