package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorRendering;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Player render boundaries: the world/inventory model and both first-person arms (which armour-aware arm renderers
 * read). Each wraps the whole method, so the cosmetic substitution covers every layer (armour, elytra, modded armour
 * renderers) and is undone when the method returns or throws.
 */
@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin {
    @WrapMethod(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void evileye$cosmeticModel(AbstractClientPlayer player, float yaw, float partialTick, PoseStack pose,
                                       MultiBufferSource buffers, int light, Operation<Void> original) {
        CosmeticArmorRendering.render(player, () -> original.call(player, yaw, partialTick, pose, buffers, light));
    }

    @WrapMethod(method = "renderRightHand")
    private void evileye$cosmeticRightArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                          Operation<Void> original) {
        CosmeticArmorRendering.render(player, () -> original.call(pose, buffers, light, player));
    }

    @WrapMethod(method = "renderLeftHand")
    private void evileye$cosmeticLeftArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                         Operation<Void> original) {
        CosmeticArmorRendering.render(player, () -> original.call(pose, buffers, light, player));
    }
}
