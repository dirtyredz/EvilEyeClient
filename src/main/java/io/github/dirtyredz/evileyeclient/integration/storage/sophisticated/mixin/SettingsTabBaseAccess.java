package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin;

import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/**
 * A native settings tab's widgets that are not its children while it is closed (they must move with the tab), and its
 * own icon click (the panel's dock launcher opens and closes the tab exactly as the tab's icon would).
 */
@Mixin(value = SettingsTabBase.class, remap = false)
public interface SettingsTabBaseAccess {
    @Accessor("openTabDimension")
    Dimension evileye$openDimension();

    @Accessor("hideableChildren")
    List<WidgetBase> evileye$hideableChildren();

    @Invoker("onTabIconClicked")
    void evileye$clickIcon(int button);
}
