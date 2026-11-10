package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackScreen;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackSettingsScreen;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackSettingsScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;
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
    /** Settings leaving for the inventory; {@link #RETURN_KEY} stands in for the (by then closed) settings screen. */
    private static final BackpackSettingsTransition RETURN = new BackpackSettingsTransition();
    private static final Object RETURN_KEY = new Object();
    private static boolean registered;

    private EmbeddedBackpackScreens() {
    }

    /** The embedded backpack screen for {@code menu}, or null when it is not a backpack menu (or has no storage). */
    public static Screen create(AbstractContainerMenu menu) {
        if (!registered) {
            registered = true;
            NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, EmbeddedBackpackScreens::opening);
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> { SETTINGS.reset(); RETURN.reset(); });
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

    /**
     * The panel's settings screen asks the server to reopen the backpack. Evil Eye Tweaks answers that with a native
     * menu first and the embedded one a server task later, so the native screen's opening is swapped in {@link #opening}.
     */
    public static void settingsLeaving(UUID backpack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            RETURN.reset();
            RETURN.begin(RETURN_KEY, mc.getConnection(), backpack, mc.level.getGameTime());
        }
    }

    private static void opening(ScreenEvent.Opening event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getNewScreen() instanceof BackpackScreen screen && screen.getMenu().getClass() == BackpackContainer.class
                && mc.player != null && mc.level != null
                && RETURN.consume(RETURN_KEY, mc.getConnection(),
                screen.getMenu().getStorageWrapper().getContentsUuid().orElse(null), mc.level.getGameTime())) {
            // Settings -> back: the native menu is a one-tick stand-in the server replaces with the embedded one.
            // Show the panel over it from the first frame instead of the native screen.
            event.setNewScreen(new PanelBackpackScreen(screen.getMenu(), mc.player.getInventory(), screen.getTitle()));
        } else if (event.getNewScreen() instanceof BackpackSettingsScreen screen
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
