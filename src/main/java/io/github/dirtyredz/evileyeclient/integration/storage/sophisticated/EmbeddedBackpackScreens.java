package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.inventory.equipment.PanelStorageScreen;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.StorageSlots;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;

/**
 * Loader-gated factory for the Backpack tab's screen: touched only after {@code sophisticatedbackpacks} is known to
 * be loaded, so this mod runs without it. Evil Eye Tweaks' embedded backpack menu is a {@link BackpackContainer}
 * subclass; this reads which of its slots are storage and which are the player's, and hands that to the same panel
 * screen the Ender tab uses. Sophisticated's own screen is never created (upgrades are not shown on the panel).
 */
public final class EmbeddedBackpackScreens {
    public static final String MOD_ID = "sophisticatedbackpacks";

    private EmbeddedBackpackScreens() {
    }

    /** The embedded backpack screen for {@code menu}, or null when it is not a backpack menu. */
    public static Screen create(AbstractContainerMenu menu) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(menu instanceof BackpackContainer backpack) || minecraft.player == null) {
            return null;
        }
        Component title = BackpackOpener.find(minecraft.player).map(ItemStack::getHoverName)
                .orElse(Component.translatable("evileye_client.storage_tab.backpack"));
        int size = menu.slots.size();
        int[] storage = new int[size];
        int[] player = new int[size];
        int capacity = 0;
        for (int i = 0; i < size; i++) {
            player[i] = -1;
            storage[i] = -1;
            if (backpack.isStorageInventorySlot(i)) {
                storage[i] = capacity++;
            } else if (menu.slots.get(i).container instanceof Inventory) {
                player[i] = StorageSlots.playerPosition(menu.slots.get(i).getContainerSlot());
            }
        }
        return PanelStorageScreen.create(menu, PanelTab.BACKPACK, title, new StorageSlots(capacity, storage, player), -1);
    }
}
