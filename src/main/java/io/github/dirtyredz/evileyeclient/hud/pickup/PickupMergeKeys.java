package io.github.dirtyredz.evileyeclient.hud.pickup;

import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.CombineMode;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * Which pick-ups share a log line. Keys are value objects so the log merges by hash lookup. Uses only
 * common classes (GameTests exercise it on a server).
 */
public final class PickupMergeKeys {
    /** All experience merges into one line. */
    public static final Object EXPERIENCE = new Object() {
        @Override
        public String toString() {
            return "experience";
        }
    };

    private PickupMergeKeys() {
    }

    /** {@code null} when entries never merge. */
    public static Object item(ItemStack stack, CombineMode mode) {
        return switch (mode) {
            case NEVER -> null;
            case ALWAYS -> new ByItem(stack.getItem(), stack.getItem().getName(stack));
            case EXCLUDE_NAMED -> new ByName(stack.getItem(), stack.getHoverName(), stack.getRarity());
        };
    }

    public static Object experience(CombineMode mode) {
        return mode == CombineMode.NEVER ? null : EXPERIENCE;
    }

    /** Same item and same base (unrenamed) name. */
    record ByItem(Item item, Component baseName) {
    }

    /** Same item, same displayed name and same rarity, so renamed items keep their own line. */
    record ByName(Item item, Component hoverName, Rarity rarity) {
    }
}
