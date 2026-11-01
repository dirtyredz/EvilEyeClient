package io.github.dirtyredz.evileyeclient.options.resourcepacks.mixin;

import io.github.dirtyredz.evileyeclient.options.resourcepacks.PackOverrides;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackRepository;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * After a failed resource reload vanilla clears the selection; select the pack's defaults instead while
 * this session's failure budget lasts.
 */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow
    @Final
    private PackRepository resourcePackRepository;

    @Inject(method = "clearResourcePacksOnError", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/repository/PackRepository;setSelected(Ljava/util/Collection;)V",
            shift = At.Shift.AFTER))
    private void evileye$fallBackToDefaults(Throwable error, @Nullable Component message, @Coerce @Nullable Object cookie,
                                            CallbackInfo callback) {
        this.resourcePackRepository.setSelected(PackOverrides.afterFailedReload());
    }
}
