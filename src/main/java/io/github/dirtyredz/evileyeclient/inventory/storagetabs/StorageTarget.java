package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** What one storage tab opens: finds the target its mod's own key would open, and sends that key's request. */
public interface StorageTarget {
    /** The stack the key would open now (also the tab icon), or empty when there is none. */
    Optional<ItemStack> find(Player player);

    /** Sends the request the key sends; does nothing when {@link #find} is empty. */
    void open(Player player);
}
