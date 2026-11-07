package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import java.util.List;
import java.util.Set;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies the Sophisticated Core seams (the Backpack tab host's hooks and the tab accessors) only on the physical
 * client and only with Sophisticated Core installed, so the mod still loads without it. The seams act only on
 * {@code BackpackPanelHost} screens; every native Sophisticated screen keeps its own behaviour.
 */
public final class SophisticatedMixinGate implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        LoadingModList mods = FMLLoader.getLoadingModList();
        return FMLLoader.getDist() == Dist.CLIENT && mods != null && mods.getModFileById("sophisticatedcore") != null;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
