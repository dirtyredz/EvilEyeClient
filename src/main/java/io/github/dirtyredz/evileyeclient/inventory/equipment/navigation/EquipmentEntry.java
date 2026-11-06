package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentScreen;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * The one way into the equipment panel, shared by every entry point (the inventory key, Curios's key and button): the
 * panel opens only when it is enabled, Evil Eye Tweaks' contract is present, the server negotiated the menu and the
 * window is large enough. Otherwise the caller keeps its own screen.
 */
public final class EquipmentEntry {
    private static boolean explainedSize;

    private EquipmentEntry() {
    }

    /** Whether the panel can be placed on a GUI-scaled screen of this size, clear of the sidebar. */
    public static boolean fits(int width, int height) {
        return EquipmentGridLayout.of(width,height,0).place(width,height,EquipmentScreen.reservations(width,height)).isPresent();
    }

    /** True when the equipment panel was requested (the caller then skips its own screen). */
    public static boolean tryOpen() {
        if (!ClientConfig.equipment().enabled() || !EquipmentTweaksBridge.available()) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return false;
        }
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        if (!fits(width, height)) {
            if (!explainedSize) {
                explainedSize = true;
                minecraft.player.displayClientMessage(Component.translatable("evileye_client.equipment.too_small"), false);
            }
            return false;
        }
        return EquipmentTweaksBridge.requestOpen();
    }
}
