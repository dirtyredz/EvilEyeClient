package io.github.dirtyredz.evileyeclient.integration.curios.mixin;

import io.github.dirtyredz.evileyeclient.integration.curios.CuriosEquipmentIntegration;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Curios's inventory button. Its press handler first clears the cursor and the recipe book, then asks for Curios's
 * screen; on the player inventory this routes to the equipment panel before any of that happens (the server moves a
 * carried stack itself). On Curios's own screen the button keeps returning to the inventory. Skipped when Curios is
 * absent.
 */
@Pseudo
@Mixin(targets = "top.theillusivec4.curios.client.gui.CuriosButton")
abstract class CuriosButtonMixin {
    @Inject(method = "lambda$new$0", at = @At("HEAD"), cancellable = true)
    private static void evileye$openEquipmentPanel(AbstractContainerScreen<?> screen, Button button, CallbackInfo ci) {
        if ((screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)
                && CuriosEquipmentIntegration.tryOpen()) {
            ci.cancel();
        }
    }
}
