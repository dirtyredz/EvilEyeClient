package io.github.dirtyredz.evileyeclient.warnings.mixin;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Choosing data packs with experimental features in the create-world screen normally asks for
 * confirmation first. With the warning suppressed the packs apply directly; the selection, its feature
 * flags and the world created from it are unchanged.
 */
@Mixin(CreateWorldScreen.class)
abstract class CreateWorldScreenMixin {
    @ModifyVariable(method = "tryApplyNewDataPacks", at = @At("HEAD"), argsOnly = true)
    private boolean evileye_client$skipExperimentalPackConfirmation(boolean confirm) {
        return confirm && !ClientConfig.warnings().suppressExperimentalWarnings();
    }
}
