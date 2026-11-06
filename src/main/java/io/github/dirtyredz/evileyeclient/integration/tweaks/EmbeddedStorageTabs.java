package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.integration.storage.enderchests.PouchOpener;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.BackpackOpener;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.StorageTabSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The panel's {@link StorageTabSource}: availability and requests come from the Tweaks storage contract
 * ({@link EquipmentStorageTweaksBridge}), the tab icons from the reflective backpack and pouch finders (neither names a
 * Sophisticated or EnderChests type). Registered by the bridge when Evil Eye Tweaks is loaded.
 */
final class EmbeddedStorageTabs implements StorageTabSource {
    @Override
    public boolean available() {
        return EquipmentStorageTweaksBridge.available();
    }

    @Override
    public ItemStack icon(PanelTab tab, Player player) {
        return switch (tab) {
            case BACKPACK -> BackpackOpener.find(player).orElse(ItemStack.EMPTY);
            case ENDER -> PouchOpener.findEnder(player).map(PouchOpener.Hit::stack).orElse(ItemStack.EMPTY);
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public boolean request(String target) {
        return EquipmentStorageTweaksBridge.request(target);
    }
}
