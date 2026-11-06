package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The inventory key (and anything else that opens the vanilla inventory in survival) opens the equipment panel
 * instead. The vanilla {@link InventoryScreen} opening is cancelled and the panel is requested; if no panel screen has
 * opened {@value #FALLBACK_TICKS} ticks later (a slow or refusing server), the vanilla inventory opens once after all.
 * Creative and spectators keep their own screens; with the panel disabled, unavailable or too large for the window,
 * nothing is intercepted. Closing works as in vanilla: the inventory key and Esc close any container screen.
 */
public final class InventoryKeyInterceptor {
    static final int FALLBACK_TICKS = 10;

    private static boolean passThrough;
    private static int waiting = -1;

    private InventoryKeyInterceptor() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, InventoryKeyInterceptor::onOpening);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, InventoryKeyInterceptor::onClientTick);
    }

    private static void onOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() == null || event.getNewScreen().getClass() != InventoryScreen.class) {
            return;
        }
        if (passThrough) {
            passThrough = false;
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (waiting >= 0) {
            event.setCanceled(true); // a second press while the panel is on its way
            return;
        }
        if (player == null || player.isSpectator() || minecraft.gameMode == null || minecraft.gameMode.hasInfiniteItems()) {
            return;
        }
        if (EquipmentEntry.tryOpen()) {
            event.setCanceled(true);
            waiting = FALLBACK_TICKS;
        }
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        if (waiting < 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || EquipmentView.of(minecraft.screen) != null) {
            waiting = -1;
            return;
        }
        if (--waiting < 0 && minecraft.screen == null) {
            passThrough = true;
            minecraft.setScreen(new InventoryScreen(minecraft.player));
        }
    }
}
