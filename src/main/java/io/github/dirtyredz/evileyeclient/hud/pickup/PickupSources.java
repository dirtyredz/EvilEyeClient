package io.github.dirtyredz.evileyeclient.hud.pickup;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

/**
 * Turns pick-up notifications into log entries. Two sources, never overlapping:
 *
 * <ul>
 *   <li>the vanilla take packet, for everything that reached the player inventory (NeoForge reports the
 *       real amount, partial pick-ups included), plus arrows and experience orbs;</li>
 *   <li>Evil Eye Tweaks' receipts, for what another mod (a backpack) absorbed during the pick-up. Without
 *       Tweaks on the server those simply never arrive.</li>
 * </ul>
 */
public final class PickupSources {
    private PickupSources() {
    }

    /** From the take packet, before the client removes or shrinks the entity. */
    public static void onTake(int entityId, int playerId, int amount) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(minecraft.level.getEntity(playerId) instanceof LocalPlayer)) {
            return;
        }
        Entity entity = minecraft.level.getEntity(entityId);
        PickupSettings settings = ClientConfig.pickup();
        if (entity instanceof ItemEntity item) {
            if (settings.includeItems()) {
                addItem(item.getItem(), amount, settings);
            }
        } else if (entity instanceof AbstractArrow arrow) {
            if (settings.includeArrows()) {
                addItem(arrow.getPickupItemStackOrigin(), amount, settings);
            }
        } else if (entity instanceof ExperienceOrb orb && settings.includeExperience() && orb.getValue() > 0) {
            add(PickupMergeKeys.experience(settings.combine()), new PickupVisual.Experience(orb.getName()),
                    settings.experienceValue() ? orb.getValue() : amount, settings);
        }
    }

    /** From a Tweaks receipt: {@code stack}'s count is the amount absorbed outside the inventory. */
    public static void onReceipt(ItemStack stack) {
        PickupSettings settings = ClientConfig.pickup();
        if (settings.includeItems()) {
            addItem(stack, stack.getCount(), settings);
        }
    }

    private static void addItem(ItemStack stack, int amount, PickupSettings settings) {
        if (stack == null || stack.isEmpty() || amount <= 0) {
            return;
        }
        ItemStack copy = stack.copyWithCount(1);
        if (settings.combine() == PickupSettings.CombineMode.ALWAYS) {
            // One line per item: drop the glint so enchanted and plain copies look alike.
            copy.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
        }
        add(PickupMergeKeys.item(copy, settings.combine()), new PickupVisual.Item(copy), amount, settings);
    }

    private static void add(Object key, PickupVisual visual, int amount, PickupSettings settings) {
        Minecraft minecraft = Minecraft.getInstance();
        if (settings.disableInCreative() && minecraft.player != null && minecraft.player.getAbilities().instabuild) {
            return;
        }
        int capacity = PickupLayout.capacity(minecraft.getWindow().getGuiScaledHeight(), settings.scale(), settings.maxHeight());
        PickupHud.log().add(key, visual, amount, settings.displayTime(), capacity);
    }
}
