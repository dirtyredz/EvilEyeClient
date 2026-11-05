package io.github.dirtyredz.evileyeclient.integration.storage.dank.mixin;

import io.github.dirtyredz.evileyeclient.integration.storage.dank.DankSyncPolicy;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Preserve authoritative indices while Dank applies initial or incremental slot packets. */
@Pseudo
@Mixin(targets = "tfar.dankstorage.inventory.DankInventory", remap = false)
public abstract class DankInventoryMixin {
    @ModifyVariable(method = "setDirty(Z)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean evileye$serverOwnsAutoSort(boolean requested) {
        // The integrated server shares this class, but runs on its own thread.
        return DankSyncPolicy.autoSort(requested, Minecraft.getInstance().isSameThread());
    }
}
