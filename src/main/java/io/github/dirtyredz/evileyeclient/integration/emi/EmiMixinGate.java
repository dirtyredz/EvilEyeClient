package io.github.dirtyredz.evileyeclient.integration.emi;

import io.github.dirtyredz.evileyeclient.integration.OptionalClientMixinGate;
import net.neoforged.fml.loading.LoadingModList;

/**
 * Applies the EMI mixins only on the physical client and only when their target is in use, so the mod still loads
 * without either viewer: the recipe-fill selector ({@code EmiRecipeFillerMixin}) needs EMI alone; the JEI-bridge slot
 * lookup ({@code JemiRecipeHandlerMixin}) needs EMI and JEI (EMI's JEI bridge is only used then).
 */
public final class EmiMixinGate extends OptionalClientMixinGate {
    public EmiMixinGate() {
        super("emi");
    }

    @Override
    protected boolean appliesTo(LoadingModList mods, String mixinClassName) {
        return !mixinClassName.endsWith(".JemiRecipeHandlerMixin") || mods.getModFileById("jei") != null;
    }
}
