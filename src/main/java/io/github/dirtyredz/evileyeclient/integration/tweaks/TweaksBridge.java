package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.hud.food.FoodSnapshotState;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSources;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Registers this mod's sinks with Evil Eye Tweaks through inter-mod messages, so neither mod compiles
 * against the other. Tweaks (when installed on the server) sends pick-up receipts and food snapshots;
 * its client half hands them to these sinks on the main thread. Contract: Tweaks'
 * {@code integration/ClientSinks}. Without Tweaks nothing is registered and both features fall back to
 * what vanilla provides.
 */
public final class TweaksBridge {
    public static final String TWEAKS = "evileye_tweaks";
    public static final String PICKUP_RECEIPTS = "pickup_receipts";
    public static final String FOOD_SNAPSHOTS = "food_snapshots";

    private TweaksBridge() {
    }

    public static void enqueue(InterModEnqueueEvent event) {
        if (!ModList.get().isLoaded(TWEAKS)) {
            return;
        }
        Consumer<ItemStack> receipts = PickupSources::onReceipt;
        BiConsumer<Float, Float> food = FoodSnapshotState::accept;
        InterModComms.sendTo(TWEAKS, PICKUP_RECEIPTS, () -> receipts);
        InterModComms.sendTo(TWEAKS, FOOD_SNAPSHOTS, () -> food);
    }
}
