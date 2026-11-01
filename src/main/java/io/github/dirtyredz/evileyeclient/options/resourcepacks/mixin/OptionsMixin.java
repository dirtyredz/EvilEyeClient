package io.github.dirtyredz.evileyeclient.options.resourcepacks.mixin;

import io.github.dirtyredz.evileyeclient.options.resourcepacks.PackOverrides;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * First launch only: when options.txt holds no resource packs, select the policy's default packs in order,
 * and keep the ones that report an incompatible format selected (as if the player had confirmed them).
 * An options.txt that lists any pack is never touched.
 */
@Mixin(Options.class)
abstract class OptionsMixin {
    @Shadow
    public List<String> resourcePacks;
    @Shadow
    public List<String> incompatibleResourcePacks;
    @Unique
    private boolean evileye$selectedDefaults;

    @Inject(method = "load(Z)V", at = @At("RETURN"), remap = false)
    private void evileye$selectDefaultPacks(boolean limited, CallbackInfo callback) {
        if (this.resourcePacks.isEmpty()) {
            List<String> defaults = PackOverrides.defaultPacks();
            if (!defaults.isEmpty()) {
                this.evileye$selectedDefaults = true;
                this.resourcePacks.addAll(defaults);
            }
        }
    }

    @Inject(method = "loadSelectedResourcePacks", at = @At("HEAD"))
    private void evileye$keepIncompatibleDefaults(PackRepository repository, CallbackInfo callback) {
        if (!this.evileye$selectedDefaults) {
            return;
        }
        this.evileye$selectedDefaults = false;
        for (String id : PackOverrides.defaultPacks()) {
            Pack pack = PackOverrides.find(repository, id);
            if (pack != null && !pack.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains(id)) {
                this.incompatibleResourcePacks.add(id);
            }
        }
    }
}
