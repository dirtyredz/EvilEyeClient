package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelOpener;

/** The panel's {@link PanelOpener}: availability and the open request come from {@link EquipmentTweaksBridge}. */
final class TweaksPanelOpener implements PanelOpener {
    @Override
    public boolean available() {
        return EquipmentTweaksBridge.available();
    }

    @Override
    public boolean request() {
        return EquipmentTweaksBridge.requestOpen();
    }
}
