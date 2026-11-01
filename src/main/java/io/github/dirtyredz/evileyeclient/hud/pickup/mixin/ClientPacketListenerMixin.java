package io.github.dirtyredz.evileyeclient.hud.pickup.mixin;

import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSources;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reads the take packet on the main thread, right after the thread hop and before the client shrinks
 * or removes the picked-up entity, so the entity's item and orb value are still there.
 */
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Inject(method = "handleTakeItemEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
            shift = At.Shift.AFTER))
    private void evileye_client$logPickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        PickupSources.onTake(packet.getItemId(), packet.getPlayerId(), packet.getAmount());
    }
}
