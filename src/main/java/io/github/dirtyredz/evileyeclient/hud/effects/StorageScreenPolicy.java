package io.github.dirtyredz.evileyeclient.hud.effects;

import io.github.dirtyredz.evileyeclient.integration.storage.StorageScreens;

/**
 * Storage screens that draw their own side panels and tabs (Sophisticated Backpacks/Storage, Dank Storage, EnderChests
 * and its Ender Bag): effect widgets are never drawn over them, even with {@code effectsEverywhere} on. Pure.
 */
public final class StorageScreenPolicy {
    private StorageScreenPolicy() {
    }

    /** Whether the screen with this class name hides the effect widgets (both beside it and the in-world ones). */
    public static boolean hidesEffects(String screenClassName) {
        return StorageScreens.isKnownStorage(screenClassName);
    }
}
