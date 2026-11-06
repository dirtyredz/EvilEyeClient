package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The equipment panel's one client entry point: {@link #register()} installs the panel's listeners (inventory-key
 * interception, switch timeouts and reset on disconnect), and the integration seams: {@link #useOpener} (opening the panel) and the embedded-storage seam
 * ({@link #useStorage}, {@link #embeddedStorageNegotiated()}) is the single answer to "is embedded storage in play".
 */
public final class EquipmentPanel {
    private static volatile StorageTabSource storage = StorageTabSource.NONE;
    private static volatile PanelOpener opener = PanelOpener.NONE;

    private EquipmentPanel() {
    }

    /** Registers every panel listener. Called once from client bootstrap. */
    public static void register() {
        InventoryKeyInterceptor.register();
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                PanelTransitions.CLIENT.tick(player.tickCount);
            }
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> PanelTransitions.CLIENT.reset());
    }

    /** Installed by the integration bridge when it knows how to reach embedded storage. */
    public static void useStorage(StorageTabSource source) {
        storage = source;
    }

    /** Installed by the integration bridge when the server-side equipment menu can be requested. */
    public static void useOpener(PanelOpener source) {
        opener = source;
    }

    static PanelOpener opener() {
        return opener;
    }

    static StorageTabSource storage() {
        return storage;
    }

    /** True when embedded storage is negotiated: the panel has real Backpack and Ender tabs. */
    public static boolean embeddedStorageNegotiated() {
        return storage.available();
    }
}
