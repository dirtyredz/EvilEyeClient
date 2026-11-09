package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

/** Marker without optional backpack types, safe when Core is installed without Backpacks. */
public interface BackpackSettingsPanelHost {
    boolean settingsDockContains(double x, double y);
}
