package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cosmetic armour display snapshots received from the server (through Evil Eye Tweaks), keyed by player UUID. Each
 * snapshot is immutable; a new one replaces the old. Cleared on disconnect (which covers world changes); a departed
 * player's entry is removed when the server says so. Without Tweaks nothing arrives and every player shows real armour.
 */
public final class CosmeticArmorState {
    public static final int SLOTS = 4;

    /** One player's display: stacks in storage order (feet, legs, chest, head) and the skin mask. */
    public record Display(ItemStack[] stacks, int skinMask) {
        public Display {
            stacks = stacks.clone();
        }

        public ItemStack stack(int slot) {
            return stacks[slot];
        }

        public boolean skin(int slot) {
            return (skinMask & (1 << slot)) != 0;
        }
    }

    private static final Map<UUID, Display> DISPLAYS = new ConcurrentHashMap<>();

    private CosmeticArmorState() {
    }

    /** The inter-mod sink: decodes the display document (on the client thread). */
    public static void accept(UUID player, CompoundTag document) {
        if (document.getBoolean("Removed")) {
            DISPLAYS.remove(player);
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        HolderLookup.Provider registries = minecraft.level != null ? minecraft.level.registryAccess() : null;
        if (registries == null) {
            return;
        }
        ItemStack[] stacks = emptyStacks();
        ListTag items = document.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag entry = items.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < SLOTS) {
                stacks[slot] = ItemStack.parse(registries, entry).orElse(ItemStack.EMPTY);
            }
        }
        DISPLAYS.put(player, new Display(stacks, document.getInt("SkinMask") & 0xF));
    }

    public static Display get(UUID player) {
        return DISPLAYS.get(player);
    }

    /** Applies a local, optimistic skin change until the server's snapshot confirms it. */
    public static void previewSkinMask(UUID player, int mask) {
        Display display = DISPLAYS.get(player);
        DISPLAYS.put(player, new Display(display != null ? display.stacks() : emptyStacks(), mask & 0xF));
    }

    private static ItemStack[] emptyStacks() {
        ItemStack[] stacks = new ItemStack[SLOTS];
        Arrays.fill(stacks, ItemStack.EMPTY);
        return stacks;
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        DISPLAYS.clear();
    }
}
