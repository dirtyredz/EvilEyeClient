package io.github.dirtyredz.evileyeclient.hud.food;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static io.github.dirtyredz.evileyeclient.GameTestFixtures.EMPTY;
import static io.github.dirtyredz.evileyeclient.GameTestFixtures.check;
import static io.github.dirtyredz.evileyeclient.GameTestFixtures.player;

/** Real items and players: which food the previews pick and what it is estimated to restore. */
@GameTestHolder(EvilEyeClient.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodValueGameTests {
    private FoodValueGameTests() {
    }

    @GameTest(template = EMPTY)
    public static void fullPlayerCanStillPreviewAlwaysEdibleFood(GameTestHelper helper) {
        ServerPlayer player = player(helper, "food_golden");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_APPLE));
        HeldFood.Result food = HeldFood.get(player, 1, true);
        check(food != null && food.stack().is(Items.GOLDEN_APPLE), "a golden apple can always be eaten");
        check(food.regenTicks() == 100 && food.regenAmplifier() == 1, "golden apple regeneration read from its food data");
        float health = FoodMath.healthFromFood(20, 5F, 0F, food.food().nutrition(), food.food().saturation(), false,
                food.regenTicks(), food.regenAmplifier());
        check(health == 4F, "Regeneration II for 5 seconds is estimated at 4 health, got " + health);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void fullPlayerHasNoBreadPreviewButOffhandIsChecked(GameTestHelper helper) {
        ServerPlayer player = player(helper, "food_bread");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD));
        check(HeldFood.get(player, 2, true) == null, "bread cannot be eaten at full hunger");
        player.getFoodData().setFoodLevel(10);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BREAD));
        check(HeldFood.get(player, 3, true) != null, "off-hand food is used when enabled");
        check(HeldFood.get(player, 4, false) == null, "and ignored when disabled");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void rottenFoodUsesHungerIcons(GameTestHelper helper) {
        FoodProperties flesh = new ItemStack(Items.ROTTEN_FLESH).getFoodProperties(null);
        FoodProperties steak = new ItemStack(Items.COOKED_BEEF).getFoodProperties(null);
        check(flesh != null && HeldFood.isRotten(flesh), "rotten flesh can cause Hunger");
        check(steak != null && !HeldFood.isRotten(steak), "steak is wholesome");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void saturationGainMatchesWhatEatingDoes(GameTestHelper helper) {
        ServerPlayer player = player(helper, "food_eat");
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(2F);
        FoodProperties steak = new ItemStack(Items.COOKED_BEEF).getFoodProperties(player);
        float predicted = FoodMath.saturationGain(10, 2F, steak.nutrition(), steak.saturation());
        player.getFoodData().eat(steak);
        float actual = player.getFoodData().getSaturationLevel() - 2F;
        check(Math.abs(predicted - actual) < 1e-4, "predicted " + predicted + " but eating gave " + actual);
        helper.succeed();
    }
}
