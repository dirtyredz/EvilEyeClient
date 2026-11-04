package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.AmountDisplay;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.CombineMode;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.EntryBackground;
import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import net.minecraft.ChatFormatting;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Arrays;

/** {@code [pickup]}: the pick-up log. */
public final class PickupSection {
    private final ModConfigSpec.BooleanValue includeItems;
    private final ModConfigSpec.BooleanValue includeExperience;
    private final ModConfigSpec.BooleanValue includeArrows;
    private final ModConfigSpec.BooleanValue experienceValue;
    private final ModConfigSpec.BooleanValue disableInCreative;
    private final StringChoice<CombineMode> combine;
    private final ModConfigSpec.IntValue displayTime;
    private final ModConfigSpec.BooleanValue move;
    private final ModConfigSpec.IntValue moveTime;
    private final ModConfigSpec.BooleanValue fadeAway;
    private final ModConfigSpec.BooleanValue drawSprites;
    private final StringChoice<ChatFormatting> textColor;
    private final ModConfigSpec.BooleanValue ignoreRarity;
    private final StringChoice<ScreenCorner> corner;
    private final ModConfigSpec.IntValue offsetX;
    private final ModConfigSpec.IntValue offsetY;
    private final ModConfigSpec.DoubleValue maxHeight;
    private final ModConfigSpec.DoubleValue scale;
    private final StringChoice<AmountDisplay> amount;
    private final ModConfigSpec.BooleanValue inventoryCount;
    private final ModConfigSpec.BooleanValue singleCount;
    private final StringChoice<EntryBackground> background;
    private final ModConfigSpec.BooleanValue itemName;

    public PickupSection(ModConfigSpec.Builder builder) {
        PickupSettings d = PickupSettings.DEFAULT;
        builder.comment("Pick-up log: what you picked up, in a screen corner.").push("pickup");
        includeItems = builder.comment("Log items.").define("includeItems", d.includeItems());
        includeExperience = builder.comment("Log experience orbs.").define("includeExperience", d.includeExperience());
        includeArrows = builder.comment("Log arrows picked back up.").define("includeArrows", d.includeArrows());
        experienceValue = builder.comment("Show experience points gained instead of the number of orbs.")
                .define("experienceValue", d.experienceValue());
        disableInCreative = builder.comment("Log nothing in creative mode.").define("disableInCreative", d.disableInCreative());
        combine = StringChoice.define(builder.comment("ALWAYS: same item merges; EXCLUDE_NAMED: also needs the same name and rarity; NEVER: one line per pick-up."),
                "combineEntries", d.combine());
        displayTime = builder.comment("Ticks an entry stays. 0 keeps entries until newer ones push them out.")
                .defineInRange("displayTime", d.displayTime(), 0, Integer.MAX_VALUE);
        move = builder.comment("Outdated entries slide off the screen edge instead of vanishing in place.")
                .define("moveOutOfScreen", d.move());
        moveTime = builder.comment("Ticks the slide takes (never longer than displayTime).")
                .defineInRange("moveTime", d.moveTime(), 0, Integer.MAX_VALUE);
        fadeAway = builder.comment("Text fades while it slides away.").define("fadeAway", d.fadeAway());
        drawSprites = builder.comment("Draw the item or orb next to the text.").define("drawSprites", d.drawSprites());
        textColor = StringChoice.define(builder.comment("Text colour for common items, and for all items when rarity is ignored."),
                "textColor", d.textColor(), Arrays.stream(ChatFormatting.values()).filter(ChatFormatting::isColor).toList());
        ignoreRarity = builder.comment("Never colour entries by item rarity.").define("ignoreRarity", d.ignoreRarity());
        corner = StringChoice.define(builder.comment("Screen corner the log grows from."),"screenCorner", d.corner());
        offsetX = builder.comment("Distance from the side edge.").defineInRange("offsetX", d.offsetX(), 0, Integer.MAX_VALUE);
        offsetY = builder.comment("Distance from the top or bottom edge.").defineInRange("offsetY", d.offsetY(), 0, Integer.MAX_VALUE);
        maxHeight = builder.comment("Share of the screen height the log may fill.").defineInRange("maxHeight", d.maxHeight(), 0.0, 1.0);
        scale = builder.comment("Entry size as a multiple of the GUI scale: 1.0 matches it, larger is bigger, smaller fits more rows.")
                .defineInRange("scale", d.scale(), 0.5, 3.0);
        amount = StringChoice.define(builder.comment("Where the amount shows: OFF, SPRITE (on the icon), TEXT (\"x3\"), BOTH."),
                "displayAmount", d.amount());
        inventoryCount = builder.comment("Add how many you now hold in total.").define("inventoryCount", d.inventoryCount());
        singleCount = builder.comment("Show the amount for single items too.").define("displaySingleCount", d.singleCount());
        background = StringChoice.define(builder.comment("Backdrop: NONE, CHAT (like chat lines) or TOOLTIP."),"entryBackground", d.background());
        itemName = builder.comment("Show the item name.").define("displayItemName", d.itemName());
        builder.pop();
    }

    public PickupSettings read() {
        return new PickupSettings(includeItems.get(), includeExperience.get(), includeArrows.get(), experienceValue.get(),
                disableInCreative.get(), combine.get(), displayTime.get(), move.get(), moveTime.get(), fadeAway.get(),
                drawSprites.get(), textColor.get(), ignoreRarity.get(), corner.get(), offsetX.get(), offsetY.get(),
                maxHeight.get(), scale.get(), amount.get(), inventoryCount.get(), singleCount.get(), background.get(),
                itemName.get());
    }
}
