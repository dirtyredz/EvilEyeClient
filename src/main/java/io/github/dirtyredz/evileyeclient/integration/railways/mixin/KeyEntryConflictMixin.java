package io.github.dirtyredz.evileyeclient.integration.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.dirtyredz.evileyeclient.integration.railways.NonConflictingKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Steam 'n' Rails 0.3.0-beta.2 targets the pre-1.21 {@code screens.controls.KeyBindsList$KeyEntry}, so its own fix never
 * applies on 1.21.1. This is the same behaviour on the real class: Railways bindings that it lists as non-conflicting
 * are not reported as conflicting with each other on the Controls screen. Applied only with Railways installed.
 */
@Mixin(KeyBindsList.KeyEntry.class)
abstract class KeyEntryConflictMixin {
    @WrapOperation(method = "refreshEntry", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;same(Lnet/minecraft/client/KeyMapping;)Z"))
    private boolean evileye_client$railwaysKeysDoNotConflict(KeyMapping key, KeyMapping other, Operation<Boolean> original) {
        return !NonConflictingKeys.exempt(key, other) && original.call(key, other);
    }
}
