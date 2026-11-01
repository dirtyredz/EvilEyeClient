package io.github.dirtyredz.evileyeclient.config;

import io.github.dirtyredz.evileyeclient.hud.food.FoodSettings;
import io.github.dirtyredz.evileyeclient.inventory.crafting.CraftingControlSettings;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.SidebarButton;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.SidebarLayout;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.SidebarSettings;
import io.github.dirtyredz.evileyeclient.tooltips.enchantments.EnchantmentSettings;
import io.github.dirtyredz.evileyeclient.warnings.WarningSettings;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** The short sections: {@code [warnings]}, {@code [enchantments]}, {@code [food]}, {@code [crafting]} and {@code [sidebar]}. */
final class SmallSections {
    private final ModConfigSpec.BooleanValue suppressExperimental;

    private final ModConfigSpec.BooleanValue enchantEnabled;
    private final ModConfigSpec.BooleanValue enchantOnlyBooks;
    private final ModConfigSpec.BooleanValue enchantOnlyTable;
    private final ModConfigSpec.BooleanValue enchantRequireShift;
    private final ModConfigSpec.ConfigValue<String> enchantColor;

    private final ModConfigSpec.BooleanValue hungerPreview;
    private final ModConfigSpec.BooleanValue exhaustionUnderlay;
    private final ModConfigSpec.DoubleValue maxFlashAlpha;
    private final ModConfigSpec.BooleanValue vanillaAnimation;
    private final ModConfigSpec.BooleanValue debugText;
    private final ModConfigSpec.BooleanValue tooltipOnShift;
    private final ModConfigSpec.BooleanValue tooltipAlways;
    private final ModConfigSpec.BooleanValue healthPreview;
    private final ModConfigSpec.BooleanValue saturationOverlay;
    private final ModConfigSpec.BooleanValue offhand;

    private final ModConfigSpec.BooleanValue craftingHotkeys;
    private final ModConfigSpec.BooleanValue rightClickCraftsStack;
    private final ModConfigSpec.BooleanValue hideRecipeBookButton;

    private final ModConfigSpec.BooleanValue sidebarEnabled;
    private final ModConfigSpec.EnumValue<SidebarLayout.Corner> sidebarCorner;
    private final ModConfigSpec.IntValue sidebarColumns;
    private final ModConfigSpec.ConfigValue<List<? extends String>> sidebarButtons;

    SmallSections(ModConfigSpec.Builder builder) {
        builder.comment("World creation and loading prompts.").push("warnings");
        suppressExperimental = builder
                .comment("Skip the experimental-settings warnings when creating or opening a world. The world itself is unchanged.")
                .define("suppressExperimentalWarnings", WarningSettings.DEFAULT.suppressExperimentalWarnings());
        builder.pop();

        EnchantmentSettings e = EnchantmentSettings.DEFAULT;
        builder.comment("Enchantment descriptions under each enchantment in item tooltips.").push("enchantments");
        enchantEnabled = builder.comment("Show descriptions.").define("enabled", e.enabled());
        enchantOnlyBooks = builder.comment("Only on enchanted books.").define("onlyOnBooks", e.onlyBooks());
        enchantOnlyTable = builder.comment("Only while the enchanting table is open.").define("onlyInEnchantingTable", e.onlyEnchantingTable());
        enchantRequireShift = builder.comment("Only while Shift is held.").define("requireShift", e.requireShift());
        enchantColor = builder.comment("Text colour: a Minecraft colour name or #RRGGBB.")
                .define("color", "dark_gray", ConfigColors::isNamedOrHex);
        builder.pop();

        FoodSettings f = FoodSettings.DEFAULT;
        builder.comment("Food values on the HUD, in tooltips and in F3.").push("food");
        hungerPreview = builder.comment("Show the hunger (and saturation) held food would restore.").define("showFoodValuesHudOverlay", f.hungerPreview());
        exhaustionUnderlay = builder.comment("Show exhaustion as a bar behind the hunger icons.").define("showFoodExhaustionHudUnderlay", f.exhaustionUnderlay());
        maxFlashAlpha = builder.comment("Peak opacity of the flashing previews.").defineInRange("maxHudOverlayFlashAlpha", f.maxFlashAlpha(), 0.0, 1.0);
        vanillaAnimation = builder.comment("Overlays shake with the vanilla icons.").define("showVanillaAnimationsOverlay", f.vanillaAnimation());
        debugText = builder.comment("Add hunger, saturation and exhaustion to the F3 screen.").define("showFoodStatsInDebugOverlay", f.debugText());
        tooltipOnShift = builder.comment("Food values in tooltips while Shift is held.").define("showFoodValuesInTooltip", f.tooltipOnShift());
        tooltipAlways = builder.comment("Food values in tooltips always.").define("showFoodValuesInTooltipAlways", f.tooltipAlways());
        healthPreview = builder.comment("Show the health held food would restore.").define("showFoodHealthHudOverlay", f.healthPreview());
        saturationOverlay = builder.comment("Show current saturation over the hunger bar.").define("showSaturationHudOverlay", f.saturationOverlay());
        offhand = builder.comment("Previews also use food held in the off hand.").define("showFoodValuesHudOverlayWhenOffhand", f.offhand());
        builder.pop();

        CraftingControlSettings c = CraftingControlSettings.DEFAULT;
        builder.comment("Crafting-grid keys and clicks; Evil Eye Tweaks on the server performs them.").push("crafting");
        craftingHotkeys = builder.comment("The crafting keys (Controls > Key Binds > Crafting) act in crafting screens.").define("hotkeys", c.hotkeys());
        rightClickCraftsStack = builder.comment("Right-clicking a crafting result crafts a full stack onto the cursor.").define("rightClickCraftsStack", c.rightClickCraftsStack());
        hideRecipeBookButton = builder.comment("Hide the recipe-book button on crafting screens (EMI and JEI replace it).").define("hideRecipeBookButton", c.hideRecipeBookButton());
        builder.pop();

        SidebarSettings s = SidebarSettings.DEFAULT;
        builder.comment("Buttons beside the inventory (survival and creative). Each shows only while the server offers its command to you.").push("sidebar");
        sidebarEnabled = builder.comment("Show the sidebar.").define("enabled", s.enabled());
        sidebarCorner = builder.comment("Screen corner: TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT or BOTTOM_RIGHT.").defineEnum("position", s.corner());
        sidebarColumns = builder.comment("Buttons per row.").defineInRange("columns", s.columns(), 1, 16);
        sidebarButtons = builder.comment("Buttons in order, row by row: gamemode, day, night, rain (operators) and trash_can (Evil Eye Essentials).")
                .defineListAllowEmpty("buttons", SidebarButton.ids(s.buttons()), () -> "trash_can",
                        value -> value instanceof String id && !SidebarButton.parse(List.of(id)).isEmpty());
        builder.pop();
    }

    WarningSettings warnings() {
        return new WarningSettings(suppressExperimental.get());
    }

    EnchantmentSettings enchantments() {
        return new EnchantmentSettings(enchantEnabled.get(), enchantOnlyBooks.get(), enchantOnlyTable.get(),
                enchantRequireShift.get(), ConfigColors.parseNamedOrHex(enchantColor.get()));
    }

    CraftingControlSettings crafting() {
        return new CraftingControlSettings(craftingHotkeys.get(), rightClickCraftsStack.get(), hideRecipeBookButton.get());
    }

    SidebarSettings sidebar() {
        return new SidebarSettings(sidebarEnabled.get(), sidebarCorner.get(), sidebarColumns.get(),
                SidebarButton.parse(List.copyOf(sidebarButtons.get())));
    }

    FoodSettings food() {
        return new FoodSettings(hungerPreview.get(), exhaustionUnderlay.get(), maxFlashAlpha.get(), vanillaAnimation.get(),
                debugText.get(), tooltipOnShift.get(), tooltipAlways.get(), healthPreview.get(), saturationOverlay.get(),
                offhand.get());
    }
}
