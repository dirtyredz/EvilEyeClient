package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin;

import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * An upgrade tab's container (which upgrade slot it belongs to) and its own slot placement, re-run after the panel
 * moves or scrolls an open tab: moving a widget never moves menu slots.
 */
@Mixin(value = UpgradeSettingsTab.class, remap = false)
public interface UpgradeSettingsTabAccess {
    @Invoker("getContainer")
    UpgradeContainerBase<?, ?> evileye$container();

    @Invoker("moveSlotsToTab")
    void evileye$moveSlotsToTab();
}
