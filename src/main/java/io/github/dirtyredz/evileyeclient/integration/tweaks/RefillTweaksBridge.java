package io.github.dirtyredz.evileyeclient.integration.tweaks;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/** JDK-only version-1 refill transport received from Tweaks through the single IMC router. */
public final class RefillTweaksBridge {
    private static BooleanSupplier available;
    private static BiConsumer<Boolean, Boolean> preferences;

    private RefillTweaksBridge() { }

    @SuppressWarnings("unchecked")
    public static boolean accept(String method, Object value) {
        if (method.equals("refill_available_v1") && value instanceof BooleanSupplier supplier) {
            available = supplier;
            return true;
        }
        if (method.equals("refill_preferences_v1") && value instanceof BiConsumer<?, ?> consumer) {
            preferences = (BiConsumer<Boolean, Boolean>) consumer;
            return true;
        }
        return false;
    }

    public static boolean available() {
        return available != null && preferences != null && available.getAsBoolean();
    }

    public static void send(boolean enabled, boolean suspended) {
        if (available()) preferences.accept(enabled, suspended);
    }
}
