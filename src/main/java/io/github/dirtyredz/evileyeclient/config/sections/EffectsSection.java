package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.config.ConfigColors;
import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.AmplifierCorner;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.Renderer;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.ScreenOptions;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.WidgetStyle;
import io.github.dirtyredz.evileyeclient.hud.effects.WidgetType;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** {@code [effects]}: status-effect widgets on the HUD and beside container screens. */
public final class EffectsSection {
    private final RendererValues hud;
    private final RendererValues inventory;
    private final ModConfigSpec.BooleanValue everywhere;
    private final ModConfigSpec.ConfigValue<List<? extends String>> menuBlacklist;
    private final ModConfigSpec.BooleanValue hoverTooltip;
    private final ModConfigSpec.BooleanValue tooltipDuration;
    private final StyleValues compact;
    private final StyleValues small;

    public EffectsSection(ModConfigSpec.Builder builder) {
        EffectSettings d = EffectSettings.DEFAULT;
        builder.comment("Status-effect widgets.").push("effects");
        builder.comment("In-world widgets.").push("hud");
        hud = new RendererValues(builder, d.hud(), true);
        builder.pop();
        builder.comment("Widgets beside container screens.").push("inventory");
        inventory = new RendererValues(builder, d.inventory(), false);
        everywhere = builder.comment("Show widgets beside every container screen, not only the inventory.")
                .define("effectsEverywhere", d.screens().everywhere());
        menuBlacklist = builder.comment("Menu types that never show widgets: namespace:path, or namespace:* for a whole mod.")
                .defineListAllowEmpty("menuBlacklist", d.screens().menuBlacklist(), () -> "minecraft:generic_9x3",
                        value -> value instanceof String s && s.contains(":"));
        hoverTooltip = builder.comment("Hovering a widget shows the effect name and description.")
                .define("hoveringTooltip", d.screens().hoverTooltip());
        tooltipDuration = builder.comment("The tooltip includes the remaining time.").define("tooltipDuration", d.screens().tooltipDuration());
        builder.pop();
        builder.comment("Compact widget (29x24, full duration).").push("compactWidget");
        compact = new StyleValues(builder, d.compact(), true);
        builder.pop();
        builder.comment("Small widget (24x24, short duration).").push("smallWidget");
        small = new StyleValues(builder, d.small(), false);
        builder.pop();
        builder.pop();
    }

    public EffectSettings read() {
        return new EffectSettings(hud.read(), inventory.read(),
                new ScreenOptions(everywhere.get(), List.copyOf(menuBlacklist.get()), hoverTooltip.get(), tooltipDuration.get()),
                compact.read(), small.read());
    }

    private static final class RendererValues {
        private final StringChoice<WidgetType> type;
        private final ModConfigSpec.BooleanValue right;
        private final ModConfigSpec.IntValue offsetX;
        private final ModConfigSpec.IntValue offsetY;
        private final ModConfigSpec.IntValue maxColumns;
        private final ModConfigSpec.IntValue maxRows;
        private final ModConfigSpec.IntValue spaceX;
        private final ModConfigSpec.IntValue spaceY;
        private final ModConfigSpec.DoubleValue alpha;
        private final ModConfigSpec.DoubleValue scale;
        private final ModConfigSpec.BooleanValue respectHideParticles;
        private final ModConfigSpec.BooleanValue hideInfinite;
        private final ModConfigSpec.BooleanValue allowFallback;

        RendererValues(ModConfigSpec.Builder builder, Renderer d, boolean hud) {
            type = StringChoice.define(builder.comment("NONE, GUI_SMALL or GUI_COMPACT."),"rendererType", d.type());
            right = builder.comment(hud ? "Widgets grow from the right edge." : "Widgets sit right of the menu (left when false).")
                    .define("screenSideRight", d.right());
            offsetX = hud
                    ? builder.comment("Distance from the side edge.").defineInRange("offsetX", d.offsetX(), 0, 1024)
                    : builder.comment("Minimum distance from the screen border.").defineInRange("screenBorderDistance", d.offsetX(), 0, 1024);
            offsetY = hud
                    ? builder.comment("Distance from the top edge.").defineInRange("offsetY", d.offsetY(), 0, 1024)
                    : null;
            maxColumns = builder.comment("Widgets per row.").defineInRange("maxColumns", d.maxColumns(), 1, 255);
            maxRows = builder.comment("Rows before widgets start to overlap.").defineInRange("maxRows", d.maxRows(), 1, 255);
            spaceX = builder.comment("Horizontal gap between widgets.").defineInRange("widgetSpaceX", d.spaceX(), 0, 64);
            spaceY = builder.comment("Vertical gap between rows.").defineInRange("widgetSpaceY", d.spaceY(), 0, 64);
            alpha = builder.comment("Widget opacity.").defineInRange("widgetAlpha", d.alpha(), 0.0, 1.0);
            scale = builder.comment("Widget size; 4 is unscaled.").defineInRange("scale", d.scale(), 1.0, 12.0);
            respectHideParticles = builder.comment("Hide effects applied without particles or icon (for example by commands).")
                    .define("respectHideParticles", d.respectHideParticles());
            hideInfinite = builder.comment("Hide effects with infinite duration.").define("hideInfiniteEffects", d.hideInfinite());
            allowFallback = builder.comment("Use the small widget when the compact one does not fit.")
                    .define("allowFallback", d.allowFallback());
        }

        Renderer read() {
            return new Renderer(type.get(), right.get(), offsetX.get(), offsetY == null ? 0 : offsetY.get(),
                    maxColumns.get(), maxRows.get(), spaceX.get(), spaceY.get(), alpha.get(), scale.get(),
                    respectHideParticles.get(), hideInfinite.get(), allowFallback.get());
        }
    }

    private static final class StyleValues {
        private final ModConfigSpec.ConfigValue<String> amplifierColor;
        private final ModConfigSpec.BooleanValue blinking;
        private final ModConfigSpec.BooleanValue compactDuration;
        private final ModConfigSpec.BooleanValue qualityBorder;
        private final ModConfigSpec.BooleanValue ambientDuration;
        private final StringChoice<AmplifierCorner> amplifier;
        private final ModConfigSpec.BooleanValue ambientBorder;
        private final ModConfigSpec.BooleanValue separateEffects;
        private final ModConfigSpec.ConfigValue<String> durationColor;
        private final ModConfigSpec.BooleanValue hideInfiniteDuration;

        StyleValues(ModConfigSpec.Builder builder, WidgetStyle d, boolean hasCompactDuration) {
            amplifierColor = builder.comment("Amplifier digit colour: a Minecraft colour name, #RRGGBB, or EFFECT.")
                    .define("amplifierColor", colorName(d.amplifierColor()), ConfigColors::isEffectOrNamed);
            blinking = builder.comment("The icon blinks during the last 10 seconds.").define("blinkingAlpha", d.blinking());
            compactDuration = hasCompactDuration
                    ? builder.comment("Durations like 5m instead of 4:59.").define("compactDuration", d.compactDuration())
                    : null;
            qualityBorder = builder.comment("Blue border for beneficial, red for harmful effects.").define("qualityBorder", d.qualityBorder());
            ambientDuration = builder.comment("Show the duration of ambient (beacon) effects.").define("ambientDuration", d.ambientDuration());
            amplifier = StringChoice.define(builder.comment("Corner for the amplifier digit: NONE, TOP_LEFT, TOP_RIGHT."),"effectAmplifier", d.amplifier());
            ambientBorder = builder.comment("Cyan border for ambient effects.").define("ambientBorder", d.ambientBorder());
            separateEffects = builder.comment("Harmful effects start a new row.").define("separateEffects", d.separateEffects());
            durationColor = builder.comment("Duration colour: a Minecraft colour name, #RRGGBB, or EFFECT.")
                    .define("durationColor", colorName(d.durationColor()), ConfigColors::isEffectOrNamed);
            hideInfiniteDuration = builder.comment("No symbol for infinite durations.").define("hideInfiniteDuration", d.hideInfiniteDuration());
        }

        private static String colorName(int rgb) {
            return switch (rgb) {
                case EffectSettings.EFFECT_COLOR -> ConfigColors.EFFECT;
                case EffectSettings.WHITE -> "WHITE";
                case EffectSettings.GRAY -> "GRAY";
                default -> ConfigColors.toHex(rgb);
            };
        }

        WidgetStyle read() {
            return new WidgetStyle(ConfigColors.parseEffectOrNamed(amplifierColor.get(), EffectSettings.EFFECT_COLOR),
                    blinking.get(), compactDuration != null && compactDuration.get(), qualityBorder.get(),
                    ambientDuration.get(), amplifier.get(), ambientBorder.get(), separateEffects.get(),
                    ConfigColors.parseEffectOrNamed(durationColor.get(), EffectSettings.EFFECT_COLOR),
                    hideInfiniteDuration.get());
        }
    }
}
