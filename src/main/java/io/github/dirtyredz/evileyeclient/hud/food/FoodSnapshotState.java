package io.github.dirtyredz.evileyeclient.hud.food;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/**
 * The latest saturation and exhaustion the server reported (through Evil Eye Tweaks). Fallback without
 * it: saturation comes from what vanilla syncs (it can lag, vanilla only resends it with health or hunger
 * changes) and exhaustion is unknown, so its bar and F3 value are hidden. Client food data is never written.
 */
public final class FoodSnapshotState {
    private static volatile boolean known;
    private static volatile float saturation;
    private static volatile float exhaustion;

    private FoodSnapshotState() {
    }

    /** Sink for Tweaks' food snapshots (main thread). */
    public static void accept(Float newSaturation, Float newExhaustion) {
        saturation = newSaturation;
        exhaustion = newExhaustion;
        known = true;
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        known = false;
    }

    /** Whether the server reported values this session. */
    public static boolean known() {
        return known;
    }

    public static float saturation(Player player) {
        return known ? saturation : player.getFoodData().getSaturationLevel();
    }

    /** Only meaningful when {@link #known()}. */
    public static float exhaustion() {
        return exhaustion;
    }
}
