package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;

/**
 * Loader-gated factory for the Backpack tab's screen: touched only after {@code sophisticatedbackpacks} is known to
 * be loaded, so this mod runs without it. Evil Eye Tweaks' embedded backpack menu is a {@link BackpackContainer}
 * subclass; the tab is {@link PanelBackpackScreen}, a Sophisticated storage screen laid out as the panel (storage,
 * inventory, and the upgrade dock right of the inventory).
 */
public final class EmbeddedBackpackScreens {
    public static final String MOD_ID = "sophisticatedbackpacks";

    private EmbeddedBackpackScreens() {
    }

    /** The embedded backpack screen for {@code menu}, or null when it is not a backpack menu (or has no storage). */
    public static Screen create(AbstractContainerMenu menu) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(menu instanceof BackpackContainer backpack) || minecraft.player == null || backpack.getNumberOfStorageInventorySlots() < 1) {
            return null;
        }
        Component title = BackpackOpener.find(minecraft.player).map(ItemStack::getHoverName)
                .orElse(Component.translatable("evileye_client.storage_tab.backpack"));
        return new PanelBackpackScreen(backpack, minecraft.player.getInventory(), title);
    }
}
