package io.github.dirtyredz.evileyeclient.tooltips.enchantments;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Finds and styles enchantment descriptions. Which key (if any) describes an enchantment at a level is
 * resolved once and cached until the next resource reload (a language or resource-pack change), instead
 * of probing translation keys on every tooltip frame.
 */
public final class EnchantmentDescriptions {
    private static final Map<ResourceKey<Enchantment>, Map<Integer, Optional<String>>> KEYS = new HashMap<>();
    /** The stack whose tooltip is being built, or empty. Render thread only. */
    private static ItemStack current = ItemStack.EMPTY;

    private EnchantmentDescriptions() {
    }

    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> KEYS.clear());
    }

    /** Sets the stack whose tooltip is being built; returns the previous one for nesting. */
    public static ItemStack enter(ItemStack stack) {
        ItemStack previous = current;
        current = stack;
        return previous;
    }

    public static void leave(ItemStack previous) {
        current = previous;
    }

    /** Whether descriptions go into the current tooltip at all (settings, stack, screen and Shift). */
    public static boolean active() {
        EnchantmentSettings settings = ClientConfig.enchantments();
        return settings.enabled() && !current.isEmpty() && hasEnchantments(current)
                && (!settings.onlyBooks() || current.is(Items.ENCHANTED_BOOK))
                && (!settings.onlyEnchantingTable() || Minecraft.getInstance().screen instanceof EnchantmentScreen)
                && (!settings.requireShift() || Screen.hasShiftDown());
    }

    /** Whether the "hold Shift" hint belongs under the current tooltip's enchantments. */
    public static boolean wantsShiftHint(ItemStack stack) {
        EnchantmentSettings settings = ClientConfig.enchantments();
        return settings.enabled() && settings.requireShift() && !Screen.hasShiftDown() && hasEnchantments(stack)
                && (!settings.onlyBooks() || stack.is(Items.ENCHANTED_BOOK))
                && (!settings.onlyEnchantingTable() || Minecraft.getInstance().screen instanceof EnchantmentScreen);
    }

    public static Component shiftHint() {
        return Component.translatable("evileye_client.enchantments.hold_shift").withColor(ClientConfig.enchantments().color());
    }

    /** The styled description line for an enchantment at a level, if any translation provides one. */
    public static Optional<Component> describe(Holder<Enchantment> enchantment, int level) {
        Optional<ResourceKey<Enchantment>> key = enchantment.unwrapKey();
        if (key.isEmpty()) {
            return Optional.empty();
        }
        Optional<String> translation = KEYS.computeIfAbsent(key.get(), k -> new HashMap<>())
                .computeIfAbsent(level, l -> resolve(key.get(), enchantment.value(), l));
        if (translation.isEmpty()) {
            return Optional.empty();
        }
        MutableComponent line = Component.translatable(translation.get());
        return Optional.of(line.withStyle(Style.EMPTY.withColor(ClientConfig.enchantments().color())));
    }

    private static Optional<String> resolve(ResourceKey<Enchantment> key, Enchantment enchantment, int level) {
        ComponentContents contents = enchantment.description().getContents();
        String nameKey = contents instanceof TranslatableContents translatable ? translatable.getKey() : null;
        for (String candidate : DescriptionKeys.candidates(key.location().getNamespace(), key.location().getPath(), nameKey, level)) {
            if (I18n.exists(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private static boolean hasEnchantments(ItemStack stack) {
        return !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()
                || !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }
}
