package io.github.dirtyredz.evileyeclient.integration.curios.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.dirtyredz.evileyeclient.integration.curios.CuriosEquipmentIntegration;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Curios's key handler (its "open" key, normally G): the key press is consumed by Curios as before, and only the
 * opening request it would send is replaced by the equipment panel's when that panel is available. The saved key
 * binding is untouched. Skipped entirely when Curios is absent.
 */
@Pseudo
@Mixin(targets = "top.theillusivec4.curios.client.ClientEventHandler")
abstract class CuriosClientEventHandlerMixin {
    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private void evileye$openEquipmentPanel(CustomPacketPayload payload, CustomPacketPayload[] more, Operation<Void> original) {
        if (!CuriosEquipmentIntegration.tryOpen()) {
            original.call(payload, more);
        }
    }
}
