package io.github.dirtyredz.evileyeclient.integration.emi;

import java.util.List;
import java.util.Set;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies the EMI mixins only on the physical client and only when their target is in use, so the mod still loads
 * without either viewer: the recipe-fill selector ({@code EmiRecipeFillerMixin}) needs EMI alone; the JEI-bridge slot
 * lookup ({@code JemiRecipeHandlerMixin}) needs EMI and JEI (EMI's JEI bridge is only used then).
 */
public final class EmiMixinGate implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        LoadingModList mods = FMLLoader.getLoadingModList();
        if (FMLLoader.getDist() != Dist.CLIENT || mods == null || mods.getModFileById("emi") == null) {
            return false;
        }
        return !mixinClassName.endsWith(".JemiRecipeHandlerMixin") || mods.getModFileById("jei") != null;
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
