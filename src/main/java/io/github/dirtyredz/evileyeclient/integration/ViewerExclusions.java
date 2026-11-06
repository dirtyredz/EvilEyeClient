package io.github.dirtyredz.evileyeclient.integration;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRail;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.obstacles.ScreenObstacles;
import io.github.dirtyredz.evileyeclient.inventory.storagetabs.StorageTabs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;

import java.util.ArrayList;
import java.util.List;

/** Every rectangle of ours a recipe viewer (EMI, JEI) must keep its panels out of; both adapters read only this. */
public final class ViewerExclusions {
    private ViewerExclusions() {
    }

    public static List<Rect2i> areas(Screen screen) {
        List<Rect2i> out = new ArrayList<>(ScreenObstacles.fixedAreas(screen));
        out.addAll(ActionRail.areas(screen));
        out.addAll(StorageTabs.areas(screen));
        return out;
    }
}
