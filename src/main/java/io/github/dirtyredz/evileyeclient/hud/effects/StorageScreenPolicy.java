package io.github.dirtyredz.evileyeclient.hud.effects;

import java.util.List;

/**
 * Storage screens that draw their own side panels and tabs (Sophisticated Backpacks/Storage, Dank Storage, EnderChests
 * and its Ender Bag): effect widgets are never drawn over them, even with {@code effectsEverywhere} on. Pure.
 */
public final class StorageScreenPolicy {
    /** Screen class-name prefixes of those mods. */
    private static final List<String> SCREEN_PACKAGES = List.of(
            "net.p3pp3rf1y.sophisticated", "tfar.dankstorage.", "shetiphian.enderchests.");

    private StorageScreenPolicy() {
    }

    /** Whether the screen with this class name hides the effect widgets (both beside it and the in-world ones). */
    public static boolean hidesEffects(String screenClassName) {
        return SCREEN_PACKAGES.stream().anyMatch(screenClassName::startsWith);
    }
}
