package io.github.dirtyredz.evileyeclient.options.defaults.mixin;

import io.github.dirtyredz.evileyeclient.options.defaults.FirstInstallDefaults;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

/**
 * Both options loads (the full one at start-up and NeoForge's key reload after mods registered their
 * mappings): copy first-install files before the first read, apply key defaults after each.
 */
@Mixin(Options.class)
abstract class OptionsDefaultsMixin {
    @Shadow
    @Final
    private File optionsFile;
    @Shadow
    public KeyMapping[] keyMappings;

    @Inject(method = "load(Z)V", at = @At("HEAD"), remap = false)
    private void evileye$copyFirstInstallFiles(boolean limited, CallbackInfo callback) {
        File file = this.optionsFile;
        FirstInstallDefaults.beforeFirstLoad(file.getAbsoluteFile().getParentFile().toPath(), file.toPath());
    }

    @Inject(method = "load(Z)V", at = @At("RETURN"), remap = false)
    private void evileye$applyKeyDefaults(boolean limited, CallbackInfo callback) {
        FirstInstallDefaults.afterLoad(this.keyMappings);
    }
}
