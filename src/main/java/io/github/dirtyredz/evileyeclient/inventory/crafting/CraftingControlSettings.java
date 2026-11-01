package io.github.dirtyredz.evileyeclient.inventory.crafting;

/**
 * Crafting-grid controls (the client half of the Crafting Tweaks replacement). Defaults are the pack's
 * {@code config/craftingtweaks-common.toml} values.
 *
 * @param hotkeys               the crafting keys act (Crafting Tweaks {@code mode = "HOTKEYS"}; its
 *                              on-screen buttons are not ported)
 * @param rightClickCraftsStack right-clicking a crafting result crafts a full stack onto the cursor
 * @param hideRecipeBookButton  crafting screens show no recipe-book button (the recipe viewers replace it)
 */
public record CraftingControlSettings(boolean hotkeys, boolean rightClickCraftsStack, boolean hideRecipeBookButton) {
    public static final CraftingControlSettings DEFAULT = new CraftingControlSettings(true, true, true);
}
