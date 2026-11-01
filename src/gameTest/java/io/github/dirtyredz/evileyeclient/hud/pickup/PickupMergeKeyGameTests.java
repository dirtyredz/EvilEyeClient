package io.github.dirtyredz.evileyeclient.hud.pickup;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.CombineMode;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Objects;

import static io.github.dirtyredz.evileyeclient.GameTestFixtures.EMPTY;
import static io.github.dirtyredz.evileyeclient.GameTestFixtures.check;

/** Which real stacks share a pick-up log line under each combine mode (Pick Up Notifier's rules). */
@GameTestHolder(EvilEyeClient.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PickupMergeKeyGameTests {
    private PickupMergeKeyGameTests() {
    }

    private static ItemStack named(ItemStack stack, String name) {
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    @GameTest(template = EMPTY)
    public static void excludeNamedKeepsRenamedItemsApart(GameTestHelper helper) {
        Object plain = PickupMergeKeys.item(new ItemStack(Items.DIAMOND, 3), CombineMode.EXCLUDE_NAMED);
        Object plainAgain = PickupMergeKeys.item(new ItemStack(Items.DIAMOND, 1), CombineMode.EXCLUDE_NAMED);
        Object renamed = PickupMergeKeys.item(named(new ItemStack(Items.DIAMOND), "Shiny"), CombineMode.EXCLUDE_NAMED);
        Object renamedAgain = PickupMergeKeys.item(named(new ItemStack(Items.DIAMOND), "Shiny"), CombineMode.EXCLUDE_NAMED);
        check(Objects.equals(plain, plainAgain), "same item, same name: one line");
        check(!Objects.equals(plain, renamed), "a renamed item gets its own line");
        check(Objects.equals(renamed, renamedAgain), "equal custom names merge");
        check(!Objects.equals(plain, PickupMergeKeys.item(new ItemStack(Items.EMERALD), CombineMode.EXCLUDE_NAMED)),
                "different items never merge");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void excludeNamedAlsoSeparatesRarity(GameTestHelper helper) {
        ItemStack rare = new ItemStack(Items.DIAMOND);
        rare.set(DataComponents.RARITY, Rarity.EPIC);
        check(!Objects.equals(PickupMergeKeys.item(rare, CombineMode.EXCLUDE_NAMED),
                PickupMergeKeys.item(new ItemStack(Items.DIAMOND), CombineMode.EXCLUDE_NAMED)), "rarity is part of the key");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void alwaysMergesRenamedItems(GameTestHelper helper) {
        check(Objects.equals(PickupMergeKeys.item(named(new ItemStack(Items.DIAMOND), "Shiny"), CombineMode.ALWAYS),
                PickupMergeKeys.item(new ItemStack(Items.DIAMOND), CombineMode.ALWAYS)), "ALWAYS ignores custom names");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void neverAndExperience(GameTestHelper helper) {
        check(PickupMergeKeys.item(new ItemStack(Items.DIAMOND), CombineMode.NEVER) == null, "NEVER has no key");
        check(PickupMergeKeys.experience(CombineMode.EXCLUDE_NAMED) == PickupMergeKeys.experience(CombineMode.ALWAYS),
                "experience shares one line");
        check(PickupMergeKeys.experience(CombineMode.NEVER) == null, "unless nothing merges");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void keysFeedTheLogIndex(GameTestHelper helper) {
        PickupLog log = new PickupLog();
        log.add(PickupMergeKeys.item(new ItemStack(Items.DIAMOND), CombineMode.EXCLUDE_NAMED), "a", 2, 80, 10);
        log.add(PickupMergeKeys.item(new ItemStack(Items.EMERALD), CombineMode.EXCLUDE_NAMED), "b", 1, 80, 10);
        log.add(PickupMergeKeys.item(new ItemStack(Items.DIAMOND, 64), CombineMode.EXCLUDE_NAMED), "c", 5, 80, 10);
        check(log.size() == 2, "diamonds merge, emeralds stay separate: " + log.size());
        check(log.entries().get(1).amount() == 7, "merged diamond amount is 7");
        helper.succeed();
    }
}
