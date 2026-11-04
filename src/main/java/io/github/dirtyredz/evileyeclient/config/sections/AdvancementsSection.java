package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.config.ConfigColors;
import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.screens.advancements.AdvancementSettings;
import io.github.dirtyredz.evileyeclient.screens.advancements.AdvancementSettings.CriteriaDetail;
import net.neoforged.neoforge.common.ModConfigSpec;

/** {@code [advancements]}: the full-size advancements screen. */
public final class AdvancementsSection {
    private static final String LANG = "evileye_client.configuration.advancements";

    private final ModConfigSpec.ConfigValue<String> uncompletedIconColor;
    private final ModConfigSpec.ConfigValue<String> uncompletedTitleColor;
    private final ModConfigSpec.ConfigValue<String> completedIconColor;
    private final ModConfigSpec.ConfigValue<String> completedTitleColor;
    private final ModConfigSpec.BooleanValue backgroundFade;
    private final ModConfigSpec.BooleanValue showDebugCoordinates;
    private final ModConfigSpec.BooleanValue orderTabsAlphabetically;
    private final ModConfigSpec.IntValue uiScaling;
    private final StringChoice<CriteriaDetail> criteriaDetail;
    private final ModConfigSpec.BooleanValue criteriaDetailRequiresShift;
    private final ModConfigSpec.BooleanValue drawDirectLines;
    private final ModConfigSpec.BooleanValue hideLines;
    private final ModConfigSpec.ConfigValue<String> completedLineColor;
    private final ModConfigSpec.ConfigValue<String> uncompletedLineColor;
    private final ModConfigSpec.BooleanValue colorWholeCriteriaText;
    private final ModConfigSpec.IntValue criteriaRotationSpeed;

    public AdvancementsSection(ModConfigSpec.Builder builder) {
        AdvancementSettings d = AdvancementSettings.DEFAULT;
        builder.comment("Full-size advancements screen.").translation(LANG).push("advancements");
        uncompletedIconColor = color(builder, "uncompletedIconColor",
                "Tint of the frame around the icon of an unfinished advancement (#RRGGBB).", d.uncompletedIconColor());
        uncompletedTitleColor = color(builder, "uncompletedTitleColor",
                "Tint of the unfinished part of the hover title bar (#RRGGBB).", d.uncompletedTitleColor());
        completedIconColor = color(builder, "completedIconColor",
                "Tint of the frame around the icon of a finished advancement (#RRGGBB).", d.completedIconColor());
        completedTitleColor = color(builder, "completedTitleColor",
                "Tint of the finished part of the hover title bar (#RRGGBB).", d.completedTitleColor());
        backgroundFade = bool(builder, "backgroundFade", "Dim the tree while an advancement is hovered.",
                d.backgroundFade());
        showDebugCoordinates = bool(builder, "showDebugCoordinates",
                "Show the tree coordinate under the mouse (for placing advancements).", d.showDebugCoordinates());
        orderTabsAlphabetically = bool(builder, "orderTabsAlphabetically",
                "Sort tabs by title instead of the order the server sends them.", d.orderTabsAlphabetically());
        uiScaling = builder.comment("Percent of the screen the window fills (1 to 100).")
                .translation(LANG + ".uiScaling").defineInRange("uiScaling", d.uiScaling(), 1, 100);
        criteriaDetail = StringChoice.define(builder.comment("Criteria listed in the hover tooltip of a partly finished advancement: "
                        + "OFF (vanilla), DEFAULT (the ones obtained), SPOILER (only the missing ones), ALL (both).")
                .translation(LANG + ".criteriaDetail"),"criteriaDetail", d.criteriaDetail());
        criteriaDetailRequiresShift = bool(builder, "criteriaDetailRequiresShift",
                "List criteria only while Shift is held.", d.criteriaDetailRequiresShift());
        drawDirectLines = bool(builder, "drawDirectLines",
                "Join parent and child with one straight line instead of an elbow.", d.drawDirectLines());
        hideLines = bool(builder, "hideLines", "Draw no connection lines.", d.hideLines());
        completedLineColor = color(builder, "completedLineColor",
                "Colour of lines leading to a finished advancement (#RRGGBB).", d.completedLineColor());
        uncompletedLineColor = color(builder, "uncompletedLineColor",
                "Colour of lines leading to an unfinished advancement (#RRGGBB).", d.uncompletedLineColor());
        colorWholeCriteriaText = bool(builder, "colorWholeCriteriaText",
                "Colour the whole criterion, not just its + or x marker.", d.colorWholeCriteriaText());
        criteriaRotationSpeed = builder.comment("How fast a criteria list too long for the screen pages through (1 to 10).")
                .translation(LANG + ".criteriaRotationSpeed")
                .defineInRange("criteriaRotationSpeed", d.criteriaRotationSpeed(), 1, 10);
        builder.pop();
    }

    private static ModConfigSpec.BooleanValue bool(ModConfigSpec.Builder builder, String key, String comment,
                                                   boolean value) {
        return builder.comment(comment).translation(LANG + "." + key).define(key, value);
    }

    private static ModConfigSpec.ConfigValue<String> color(ModConfigSpec.Builder builder, String key, String comment,
                                                           int rgb) {
        return builder.comment(comment).translation(LANG + "." + key)
                .define(key, ConfigColors.toHex(rgb), ConfigColors::isHex);
    }

    public AdvancementSettings read() {
        return new AdvancementSettings(ConfigColors.parseHex(uncompletedIconColor.get()),
                ConfigColors.parseHex(uncompletedTitleColor.get()), ConfigColors.parseHex(completedIconColor.get()),
                ConfigColors.parseHex(completedTitleColor.get()), backgroundFade.get(), showDebugCoordinates.get(),
                orderTabsAlphabetically.get(), uiScaling.get(), criteriaDetail.get(),
                criteriaDetailRequiresShift.get(), drawDirectLines.get(), hideLines.get(),
                ConfigColors.parseHex(completedLineColor.get()), ConfigColors.parseHex(uncompletedLineColor.get()),
                colorWholeCriteriaText.get(), criteriaRotationSpeed.get());
    }
}
