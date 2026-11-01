package io.github.dirtyredz.evileyeclient.options.resourcepacks.mixin;

import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.dirtyredz.evileyeclient.options.resourcepacks.PackOverrides;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

/**
 * The client resource-pack repository only: overrides go onto freshly discovered packs before the
 * selection is rebuilt, and the built-in "vanilla" pack is kept below every other bottom-positioned pack.
 */
@Mixin(PackRepository.class)
abstract class PackRepositoryMixin {
    @Shadow
    private Map<String, Pack> available;

    private boolean evileye$isClientRepository() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft != null && (Object) this == minecraft.getResourcePackRepository();
    }

    @Inject(method = "reload", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/repository/PackRepository;rebuildSelected(Ljava/util/Collection;)Ljava/util/List;"))
    private void evileye$applyOverrides(CallbackInfo callback) {
        if (evileye$isClientRepository()) {
            PackOverrides.applyAll(this.available.values());
        }
    }

    @ModifyReturnValue(method = "rebuildSelected", at = @At("TAIL"))
    private List<Pack> evileye$vanillaAtTheBottom(List<Pack> packs) {
        if (!evileye$isClientRepository()) {
            return packs;
        }
        int i = 0;
        for (; i < packs.size(); i++) {
            if (packs.get(i).getDefaultPosition() != Pack.Position.BOTTOM) {
                return packs;
            }
            if (packs.get(i).getId().equals("vanilla")) {
                break;
            }
        }
        if (i == 0 || i == packs.size()) {
            return packs;
        }
        List<Pack> moved = Lists.newArrayList(packs);
        moved.add(0, moved.remove(i));
        return moved;
    }
}
