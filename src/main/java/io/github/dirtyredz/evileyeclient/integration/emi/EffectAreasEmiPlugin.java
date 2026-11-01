package io.github.dirtyredz.evileyeclient.integration.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;
import io.github.dirtyredz.evileyeclient.hud.effects.ScreenEffects;
import net.minecraft.client.renderer.Rect2i;

/**
 * EMI keeps its item list clear of the effect widgets. Discovered by EMI's entrypoint scan only when EMI
 * is installed; nothing else references this class.
 */
@EmiEntrypoint
public final class EffectAreasEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, consumer) -> {
            for (Rect2i area : ScreenEffects.areas(screen)) {
                consumer.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
            }
        });
    }
}
