package io.github.dirtyredz.evileyeclient.integration.tweaks;

import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorState;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * Registers the cosmetic armour display sink with Evil Eye Tweaks (contract {@value #COSMETIC_ARMOR_DISPLAY},
 * version 1; Tweaks' {@code integration/ClientSinks}): {@code BiConsumer<UUID, CompoundTag>} receiving
 * {@code {Removed, SkinMask, Items: [{Slot 0..3 feet..head, ...stack}]}} on the client thread. Kept apart from the
 * food and pick-up hand-off in {@link TweaksBridge}.
 */
public final class CosmeticArmorTweaksBridge {
    public static final String COSMETIC_ARMOR_DISPLAY = "cosmetic_armor_display_v1";

    private CosmeticArmorTweaksBridge() {
    }

    public static void enqueue(InterModEnqueueEvent event) {
        if (!ModList.get().isLoaded(TweaksBridge.TWEAKS)) {
            return;
        }
        BiConsumer<UUID, CompoundTag> sink = CosmeticArmorState::accept;
        InterModComms.sendTo(TweaksBridge.TWEAKS, COSMETIC_ARMOR_DISPLAY, () -> sink);
    }
}
