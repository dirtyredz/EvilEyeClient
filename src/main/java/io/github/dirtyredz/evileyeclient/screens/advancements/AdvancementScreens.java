package io.github.dirtyredz.evileyeclient.screens.advancements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Swaps the vanilla advancements screen, however it is opened, for {@link BigAdvancementsScreen}. */
public final class AdvancementScreens {
    private AdvancementScreens() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, AdvancementScreens::onOpening);
    }

    private static void onOpening(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof AdvancementsScreen)) {
            return;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            // The screen being left (the pause menu, or none) is where closing returns to, as in vanilla.
            event.setNewScreen(new BigAdvancementsScreen(connection.getAdvancements(), event.getCurrentScreen()));
        }
    }
}
