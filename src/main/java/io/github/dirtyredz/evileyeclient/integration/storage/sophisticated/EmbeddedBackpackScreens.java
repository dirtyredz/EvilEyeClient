package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackScreen;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackSettingsScreen;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackSettingsScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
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
    private static final BackpackSettingsTransition SETTINGS = new BackpackSettingsTransition();
    private static boolean registered;

    private EmbeddedBackpackScreens() {
    }

    /** The embedded backpack screen for {@code menu}, or null when it is not a backpack menu (or has no storage). */
    public static Screen create(AbstractContainerMenu menu) {
        if (!registered) {
            registered = true;
            NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, EmbeddedBackpackScreens::opening);
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> { SETTINGS.reset(); SettingsReturnSwap.reset(); });
            NeoForge.EVENT_BUS.addListener(ScreenEvent.Closing.class, event -> SettingsReturnSwap.closing(event.getScreen()));
            SettingsReturnSwap.registered();
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!(menu instanceof BackpackContainer backpack) || minecraft.player == null || backpack.getNumberOfStorageInventorySlots() < 1) {
            return null;
        }
        Component title = BackpackOpener.find(minecraft.player).map(ItemStack::getHoverName)
                .orElse(Component.translatable("evileye_client.storage_tab.backpack"));
        return new PanelBackpackScreen(backpack, minecraft.player.getInventory(), title);
    }

    public static void openSettings(StorageContainerMenuBase<?> menu) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof PanelBackpackScreen source && source.getMenu() == menu && mc.level != null
                && SETTINGS.begin(source, mc.getConnection(), menu.getStorageWrapper().getContentsUuid().orElse(null),
                mc.level.getGameTime())) {
            menu.openSettings();
        }
    }

    private static void opening(ScreenEvent.Opening event) {
        Minecraft mc = Minecraft.getInstance();
        Screen replacement = SettingsReturnSwap.opening(event.getCurrentScreen(), event.getNewScreen());
        if (replacement != event.getNewScreen()) {
            event.setNewScreen(replacement);
            return;
        }
        if (event.getNewScreen() instanceof BackpackSettingsScreen screen
                && !(screen instanceof PanelBackpackSettingsScreen)
                && screen.getMenu() instanceof BackpackSettingsContainerMenu menu
                && mc.player != null && mc.level != null
                && SETTINGS.consume(mc.screen, mc.getConnection(), menu.getStorageWrapper().getContentsUuid().orElse(null),
                mc.level.getGameTime())) {
            event.setNewScreen(new PanelBackpackSettingsScreen(menu, mc.player.getInventory(), screen.getTitle()));
        } else {
            SETTINGS.reset();
        }
    }
}
