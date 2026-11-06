package io.github.dirtyredz.evileyeclient.inventory.actionrail.refill;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.integration.tweaks.RefillTweaksBridge;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Observes GUI/connection lifecycle only; the server observes and mutates both hands. */
public final class AutoRefillClient {
    private static final AutoRefillClientState STATE = new AutoRefillClientState();
    private static Object player;
    private static Object connection;

    private AutoRefillClient() { }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> update(Minecraft.getInstance().screen != null));
        // Suspend before an inventory screen can emit clicks, including the player inventory (no server menu open packet).
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, event -> {
            if (event.getNewScreen() != null) update(true);
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> {
            STATE.reset();
            player = null;
            connection = null;
        });
    }

    private static void update(boolean screenOpen) {
        Minecraft minecraft = Minecraft.getInstance();
        if (player != minecraft.player || connection != minecraft.getConnection()) {
            STATE.reset();
            player = minecraft.player;
            connection = minecraft.getConnection();
        }
        STATE.update(player != null && RefillTweaksBridge.available(), ClientConfig.autoRefill(), screenOpen)
                .ifPresent(value -> RefillTweaksBridge.send(value.enabled(), value.suspended()));
    }
}
