package io.github.dirtyredz.evileyeclient.integration.jei;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.integration.ViewerExclusions;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.runtime.IJeiFeatures;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * JEI (and EMI through its JEI bridge) keeps its panels clear of the effect widgets and the inventory
 * sidebar. Discovered by JEI's annotation scan only when JEI is installed; nothing else references this class.
 */
@JeiPlugin
public final class ScreenAreasJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return EvilEyeClient.id("screen_areas");
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(AbstractContainerScreen.class, new IGuiContainerHandler<AbstractContainerScreen<?>>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(AbstractContainerScreen<?> screen) {
                return ViewerExclusions.areas(screen);
            }
        });
    }

    @Override
    public void configureJei(IJeiFeatures features) {
        // Vanilla's inventory effect list is hidden; JEI must not reserve room for it.
        features.disableInventoryEffectRendererGuiHandler();
    }
}
