package io.github.dirtyredz.evileyeclient.integration.emi;

/**
 * When EMI's recipe screen must rebuild its widgets because Tweaks' carried availability changed. EMI decides the "+"
 * enabled state and the tooltip once, when a recipe widget is built, and the red missing-ingredient overlay from the
 * handler's inventory at that moment; nothing tells it that carried storage arrived or changed later. Pure (no EMI or
 * Minecraft types), so it is unit-tested directly.
 */
public final class RecipeFillRefresh {
    private int seen = Integer.MIN_VALUE;

    /**
     * True when the recipe screen showing right now must be rebuilt: {@code revision} is Tweaks' availability revision
     * (negative when Tweaks offers none). Every new revision is remembered even while no recipe screen is open, since a
     * screen opened later builds its widgets from the current state anyway.
     */
    public boolean due(int revision, boolean viewingRecipes) {
        if (revision == seen) return false;
        seen = revision;
        return viewingRecipes && revision >= 0;
    }
}
