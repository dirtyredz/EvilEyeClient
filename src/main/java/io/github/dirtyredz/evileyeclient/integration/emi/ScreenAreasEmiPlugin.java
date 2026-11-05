package io.github.dirtyredz.evileyeclient.integration.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;
import io.github.dirtyredz.evileyeclient.hud.effects.ScreenEffects;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.InventorySidebar;
import net.minecraft.client.renderer.Rect2i;

/**
 * EMI keeps its item list clear of the effect widgets and the inventory sidebar. Discovered by EMI's
 * entrypoint scan only when EMI is installed; nothing else references this class.
 */
@EmiEntrypoint
public final class ScreenAreasEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, consumer) -> {
            for (Rect2i area : ScreenEffects.areas(screen)) {
                consumer.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
            }
            for (Rect2i area : io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRail.areas(screen)) {
                consumer.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
            }
            for (Rect2i area : io.github.dirtyredz.evileyeclient.inventory.storagetabs.StorageTabs.areas(screen)) {
                consumer.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
            }
            for (Rect2i area : InventorySidebar.areas(screen)) {
                consumer.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
            }
        });
    }
}
