package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

/** The storage tabs beside the inventory and equipment screens, in display order. Pure. */
public enum StorageTab {
    /** Opens the equipped Sophisticated Backpack, as that mod's open-backpack key does. */
    BACKPACK("sophisticatedbackpacks", "evileye_client.storage_tab.backpack"),
    /** Opens the carried EnderChests Ender Pouch, as that mod's open-pouch key does. */
    POUCH("enderchests", "evileye_client.storage_tab.pouch");

    private final String modId;
    private final String translationKey;

    StorageTab(String modId, String translationKey) {
        this.modId = modId;
        this.translationKey = translationKey;
    }

    /** Mod that owns the target; the tab never shows without it. */
    public String modId() {
        return modId;
    }

    public String translationKey() {
        return translationKey;
    }
}
