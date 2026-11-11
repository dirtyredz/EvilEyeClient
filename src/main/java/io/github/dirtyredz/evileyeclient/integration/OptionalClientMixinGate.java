package io.github.dirtyredz.evileyeclient.integration;

import java.util.List;
import java.util.Set;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Shared {@link IMixinConfigPlugin} for the optional-mod mixin configs: a mixin applies only on the physical client and
 * only when the required mod is installed, so this mod still loads without it. A subclass names the required mod id
 * and may narrow the rule per mixin through {@link #appliesTo}; the plugin lifecycle hooks are fixed no-ops here.
 */
public abstract class OptionalClientMixinGate implements IMixinConfigPlugin {
    private final String requiredModId;

    protected OptionalClientMixinGate(String requiredModId) {
        this.requiredModId = requiredModId;
    }

    /** Extra rule for one mixin once the client and required-mod checks passed; the default accepts every mixin. */
    protected boolean appliesTo(LoadingModList mods, String mixinClassName) {
        return true;
    }

    @Override
    public final boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        LoadingModList mods = FMLLoader.getLoadingModList();
        return FMLLoader.getDist() == Dist.CLIENT && mods != null && mods.getModFileById(requiredModId) != null
                && appliesTo(mods, mixinClassName);
    }

    @Override
    public final void onLoad(String mixinPackage) {
    }

    @Override
    public final String getRefMapperConfig() {
        return null;
    }

    @Override
    public final void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public final List<String> getMixins() {
        return null;
    }

    @Override
    public final void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public final void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
