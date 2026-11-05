package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.integration.storage.enderchests.PouchOpener;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.BackpackOpener;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** The two {@link StorageTarget}s, each delegating to its reflective adapter in {@code integration/storage/}. */
final class StorageTargets {
    static final StorageTarget BACKPACK = new StorageTarget() {
        @Override
        public Optional<ItemStack> find(Player player) {
            return BackpackOpener.find(player);
        }

        @Override
        public void open(Player player) {
            if (BackpackOpener.find(player).isPresent()) {
                BackpackOpener.open();
            }
        }
    };

    static final StorageTarget POUCH = new StorageTarget() {
        @Override
        public Optional<ItemStack> find(Player player) {
            return PouchOpener.find(player).map(PouchOpener.Hit::stack);
        }

        @Override
        public void open(Player player) {
            PouchOpener.find(player).ifPresent(hit -> PouchOpener.open(player, hit));
        }
    };

    private StorageTargets() {
    }
}
