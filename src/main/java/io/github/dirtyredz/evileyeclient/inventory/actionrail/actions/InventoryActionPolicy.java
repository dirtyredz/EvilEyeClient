package io.github.dirtyredz.evileyeclient.inventory.actionrail.actions;

/** Eligibility facts extracted by the screen adapter, after viewers have had an opportunity to consume input. */
public final class InventoryActionPolicy {
    private InventoryActionPolicy() { }

    public enum Hover { MAIN, HOTBAR, STORAGE, OTHER }
    public enum Target { MAIN, STORAGE, NONE }

    public record Context(boolean negotiated, boolean pending, boolean carried, boolean quickCraft,
                          boolean modal, boolean viewerConsumed, boolean creativeCatalog,
                          boolean visible, boolean mainSortable, boolean storageSortable) { }

    public static Target sort(Context context, Hover hover) {
        if (!context.negotiated() || context.pending() || context.carried() || context.quickCraft()
                || context.modal() || context.viewerConsumed() || context.creativeCatalog() || !context.visible()) {
            return Target.NONE;
        }
        return switch (hover) {
            case MAIN, HOTBAR -> context.mainSortable() ? Target.MAIN : Target.NONE;
            case STORAGE -> context.storageSortable() ? Target.STORAGE : Target.NONE;
            case OTHER -> Target.NONE;
        };
    }
}
