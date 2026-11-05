package io.github.dirtyredz.evileyeclient.integration.storage;

import java.util.List;

/** The one home for which screens belong to the storage mods this client special-cases. Pure. */
public final class StorageScreens {
    /** Sophisticated Backpacks, Storage and Core. */
    public static final String SOPHISTICATED = "net.p3pp3rf1y.sophisticated";
    private static final List<String> KNOWN = List.of(SOPHISTICATED, "tfar.dankstorage.", "shetiphian.enderchests.");

    private StorageScreens() {
    }

    /** Whether the class name is a Sophisticated family screen. */
    public static boolean isSophisticated(String screenClassName) {
        return screenClassName.startsWith(SOPHISTICATED);
    }

    /** Whether the class name is a Sophisticated, Dank Storage or EnderChests (incl. Ender Bag) screen. */
    public static boolean isKnownStorage(String screenClassName) {
        return KNOWN.stream().anyMatch(screenClassName::startsWith);
    }
}
