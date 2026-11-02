package io.github.dirtyredz.evileyeclient.config;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailSettings;
import net.neoforged.neoforge.common.ModConfigSpec;

final class ActionRailSection {
    private final ModConfigSpec.BooleanValue enabled;
    private final ModConfigSpec.EnumValue<ActionRailSettings.Side> side;
    private final ModConfigSpec.IntValue offsetX, offsetY;
    ActionRailSection(ModConfigSpec.Builder builder) {
        builder.comment("One column of actions outside the panel; hidden when it cannot fit safely.").push("actionRail");
        enabled = builder.comment("Show applicable move-all, sort and trash buttons.").define("enabled", true);
        side = builder.comment("Panel side: RIGHT or LEFT. Occupied or clipped rails are hidden.").defineEnum("side", ActionRailSettings.Side.RIGHT);
        offsetX = builder.comment("Extra outward distance from the panel in GUI pixels.").defineInRange("offsetX", 0, 0, 1024);
        offsetY = builder.comment("Vertical offset from the panel top in GUI pixels.").defineInRange("offsetY", 0, -1024, 1024);
        builder.pop();
    }
    ActionRailSettings read() { return new ActionRailSettings(enabled.get(), side.get(), offsetX.get(), offsetY.get()); }
}
