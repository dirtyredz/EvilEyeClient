package io.github.dirtyredz.evileyeclient.screens.controls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Swaps vanilla's Key Binds screen for the searchable one whenever vanilla opens it. */
public final class ControlsScreens {
    private ControlsScreens() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, ControlsScreens::onOpening);
    }

    private static void onOpening(ScreenEvent.Opening event) {
        // Exact class match: another mod's own subclass of KeyBindsScreen is left alone.
        if (event.getNewScreen().getClass() != KeyBindsScreen.class) {
            return;
        }
        Screen parent = event.getCurrentScreen();
        if (parent == null) {
            return;
        }
        event.setNewScreen(new SearchableKeyBindsScreen(parent, Minecraft.getInstance().options));
    }
}
