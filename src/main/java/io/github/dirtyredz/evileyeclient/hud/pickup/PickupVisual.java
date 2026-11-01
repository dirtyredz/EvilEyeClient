package io.github.dirtyredz.evileyeclient.hud.pickup;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** What a log entry shows: an item stack, or experience. Immutable. */
public sealed interface PickupVisual {
    /** The entry's name before amounts are added. */
    Component name(PickupSettings settings);

    /** Rarity colour, or {@code null} for common entries. */
    ChatFormatting rarityColor();

    /** @param stack a private copy, count irrelevant */
    record Item(ItemStack stack) implements PickupVisual {
        @Override
        public Component name(PickupSettings settings) {
            return settings.combine() == PickupSettings.CombineMode.ALWAYS ? stack.getItem().getName(stack) : stack.getHoverName();
        }

        @Override
        public ChatFormatting rarityColor() {
            Rarity rarity = stack.getRarity();
            return rarity == Rarity.COMMON ? null : rarity.color();
        }
    }

    /** @param name the orb's display name */
    record Experience(Component name) implements PickupVisual {
        @Override
        public Component name(PickupSettings settings) {
            return name;
        }

        @Override
        public ChatFormatting rarityColor() {
            return Rarity.UNCOMMON.color();
        }
    }
}
