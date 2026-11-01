package io.github.dirtyredz.evileyeclient.hud.food;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/**
 * The food the player could eat right now (main hand, else off hand when enabled), looked up once per GUI
 * tick and shared by every overlay.
 */
final class HeldFood {
    private static int lastTick = Integer.MIN_VALUE;
    private static Result result;

    private HeldFood() {
    }

    /**
     * @param stack the food stack
     * @param food  its food properties for this player
     */
    record Result(ItemStack stack, FoodProperties food) {
        boolean rotten() {
            return isRotten(food);
        }

        int regenTicks() {
            for (FoodProperties.PossibleEffect effect : food.effects()) {
                if (effect.effect().is(MobEffects.REGENERATION)) {
                    return effect.effect().getDuration();
                }
            }
            return 0;
        }

        int regenAmplifier() {
            for (FoodProperties.PossibleEffect effect : food.effects()) {
                if (effect.effect().is(MobEffects.REGENERATION)) {
                    return effect.effect().getAmplifier();
                }
            }
            return 0;
        }
    }

    static Result get(Player player, int guiTick, boolean offhand) {
        if (guiTick != lastTick) {
            lastTick = guiTick;
            result = query(player, player.getMainHandItem());
            if (result == null && offhand) {
                result = query(player, player.getOffhandItem());
            }
        }
        return result;
    }

    private static Result query(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        FoodProperties food = stack.getFoodProperties(player);
        if (food == null || !player.canEat(food.canAlwaysEat())) {
            return null;
        }
        return new Result(stack, food);
    }

    /** Food with any harmful effect draws the hunger-tinted icons. */
    static boolean isRotten(FoodProperties food) {
        for (FoodProperties.PossibleEffect effect : food.effects()) {
            MobEffectInstance instance = effect.effect();
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                return true;
            }
        }
        return false;
    }
}
