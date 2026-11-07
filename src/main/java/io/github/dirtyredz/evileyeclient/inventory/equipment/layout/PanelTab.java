package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

/**
 * Every destination the panel can show. The first three are views of the one equipment menu ({@link EquipmentTab});
 * the storage tabs each open their own server menu, so switching to or from one is a server transition. {@link #TRASH}
 * is a destination but never a strip tab: it is reached from the panel's trash button, and while it is open no strip
 * tab is selected.
 */
public enum PanelTab {
    EQUIPMENT(EquipmentTab.EQUIPMENT, "equipment"),
    COSMETICS(EquipmentTab.COSMETICS, "equipment"),
    INFO(EquipmentTab.INFO, "equipment"),
    BACKPACK(null, "backpack"),
    ENDER(null, "ender"),
    TRASH(null, "trash");

    private final EquipmentTab equipmentTab;
    private final String target;

    PanelTab(EquipmentTab equipmentTab, String target) {
        this.equipmentTab = equipmentTab;
        this.target = target;
    }

    /** The equipment view this tab shows, or null for a storage tab. */
    public EquipmentTab equipmentTab() {
        return equipmentTab;
    }

    public boolean storage() {
        return equipmentTab == null;
    }

    /** True for the tabs that may appear on the strip (every destination but the trash). */
    public boolean strip() {
        return this != TRASH;
    }

    /** The server menu this tab lives in, as Evil Eye Tweaks' storage request token. */
    public String target() {
        return target;
    }

    /** True when switching between the two tabs needs a different server menu. */
    public boolean needsTransition(PanelTab to) {
        return !target.equals(to.target);
    }

    public static PanelTab of(EquipmentTab tab) {
        return switch (tab) {
            case EQUIPMENT -> EQUIPMENT;
            case COSMETICS -> COSMETICS;
            case INFO -> INFO;
        };
    }
}
