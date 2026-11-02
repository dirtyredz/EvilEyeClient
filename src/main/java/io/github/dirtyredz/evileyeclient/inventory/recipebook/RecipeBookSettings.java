package io.github.dirtyredz.evileyeclient.inventory.recipebook;

/**
 * @param hideButton crafting screens show no recipe-book button (the recipe viewers replace it)
 */
public record RecipeBookSettings(boolean hideButton) {
    public static final RecipeBookSettings DEFAULT = new RecipeBookSettings(true);
}
