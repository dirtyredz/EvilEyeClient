package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.hud.food.FoodSnapshotState;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSources;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    private static final Logger LOGGER = LoggerFactory.getLogger(EvilEyeClient.MOD_ID);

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
        Consumer<String> recipeFill = RecipeFillTweaksBridge.statusSink();
        InterModComms.sendTo(TWEAKS, RecipeFillTweaksBridge.STATUS, () -> recipeFill);
    }

    /** Receives everything Tweaks sent this mod, offering each message to the feature bridges in turn. */
    public static void process(InterModProcessEvent event) {
        InterModComms.getMessages(EvilEyeClient.MOD_ID).forEach(message -> {
            if (!message.senderModId().equals(TWEAKS)) return;
            Object value = message.messageSupplier().get();
            String method = message.method();
            boolean accepted = TweaksSettingsBridge.accept(method, value) || RefillTweaksBridge.accept(method, value)
                    || TransferTweaksBridge.accept(method, value) || SortTweaksBridge.accept(method, value)
                    || EquipmentTweaksBridge.accept(method, value) || EquipmentStorageTweaksBridge.accept(method, value)
                    || RecipeFillTweaksBridge.accept(method, value);
            if (!accepted) {
                LOGGER.warn("Ignoring inter-mod message {} from {}", method, message.senderModId());
            }
        });
    }
}
