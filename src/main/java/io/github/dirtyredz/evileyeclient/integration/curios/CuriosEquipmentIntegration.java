package io.github.dirtyredz.evileyeclient.integration.curios;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Entry routing for Curios's own openers (its key, normally G, and its inventory button). Called by the Curios
 * mixins before Curios sends its opening request or touches the cursor: when the panel is enabled, Evil Eye Tweaks'
 * contract is present, the server negotiated the menu and the window is large enough, the equipment panel opens and
 * Curios's request is skipped; otherwise Curios proceeds exactly as before. Names no Curios type.
 */
public final class CuriosEquipmentIntegration {
    private static boolean explainedSize;

    private CuriosEquipmentIntegration() {
    }

    /** True when the equipment panel was requested in place of Curios's screen. */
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
        if (!EquipmentEntry.fits(width, height)) {
            if (!explainedSize) {
                explainedSize = true;
                minecraft.player.displayClientMessage(Component.translatable("evileye_client.equipment.too_small"), false);
            }
            return false;
        }
        return EquipmentTweaksBridge.requestOpen();
    }
}
