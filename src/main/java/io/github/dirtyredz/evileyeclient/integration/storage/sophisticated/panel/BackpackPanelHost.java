package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

/**
 * Marks the equipment panel's Backpack tab screen, a real {@code StorageScreenBase}, for the scoped seams in
 * {@code integration/storage/sophisticated/mixin}: only a screen implementing this loses Sophisticated's transfer
 * buttons, storage scroll panel and inventory-column controls, and draws the upgrade tabs itself after the panel frame.
 * Native Sophisticated screens never implement it.
 */
public interface BackpackPanelHost {
}
