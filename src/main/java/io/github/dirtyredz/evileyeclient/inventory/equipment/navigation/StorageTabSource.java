package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * What the panel's tab strip needs from embedded storage, owned here so {@code navigation/} imports no integration
 * code: whether embedded storage is negotiated with the server, the actual backpack, pouch or bag to show as a
 * storage tab's icon, and the request that asks the server for a storage menu. The integration bridge registers the
 * implementation through {@link EquipmentPanel#useStorage}; until then ({@link #NONE}) storage is unavailable.
 */
public interface StorageTabSource {
    /** Embedded storage is unavailable: no storage tabs, no requests. */
    StorageTabSource NONE = new StorageTabSource() {
        @Override
        public boolean available() {
            return false;
        }

        @Override
        public ItemStack icon(PanelTab tab, Player player) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean request(String target) {
            return false;
        }
    };

    /** True when the server and this client negotiated the whole embedded storage contract. */
    boolean available();

    /** The player's carried item for a storage tab ({@link PanelTab#BACKPACK}, {@link PanelTab#ENDER}), else empty. */
    ItemStack icon(PanelTab tab, Player player);

    /** Asks the server to switch the open panel menu to {@code target}; true when the request went out. */
    boolean request(String target);
}
