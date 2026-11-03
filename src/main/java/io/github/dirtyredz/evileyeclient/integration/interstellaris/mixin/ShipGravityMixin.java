package io.github.dirtyredz.evileyeclient.integration.interstellaris.mixin;
import io.github.dirtyredz.evileyeclient.integration.interstellaris.ShipOrientationPolicy;
import net.minecraft.world.entity.Entity;
import org.joml.Quaterniondc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo
@Mixin(targets="com.interstellaris.mod.ship.ShipGravity", remap=false)
public abstract class ShipGravityMixin {
    @Inject(method="orientation(Lnet/minecraft/world/entity/Entity;F)Lorg/joml/Quaterniondc;", at=@At("HEAD"), cancellable=true)
    private static void evileye$sceneCamera(Entity entity, float partialTick, CallbackInfoReturnable<Quaterniondc> cir) {
        if (ShipOrientationPolicy.skipCustomOrientation(entity)) cir.setReturnValue(null);
    }
}
