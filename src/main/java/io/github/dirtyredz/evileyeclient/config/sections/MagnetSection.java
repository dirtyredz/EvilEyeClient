package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetSettings;
import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetSettings.Anchor;
import net.neoforged.neoforge.common.ModConfigSpec;

/** {@code [magnet]}: the Ender IO Electromagnet charge widget. */
public final class MagnetSection {
    private final ModConfigSpec.BooleanValue enabled;
    private final StringChoice<Anchor> anchor;
    private final ModConfigSpec.IntValue offsetX;
    private final ModConfigSpec.IntValue offsetY;
    private final ModConfigSpec.DoubleValue scale;

    public MagnetSection(ModConfigSpec.Builder builder) {
        MagnetSettings d = MagnetSettings.DEFAULT;
        builder.comment("Charge of an active Ender IO Electromagnet; hidden when none is switched on.").push("magnet");
        enabled = builder.comment("Show the widget.").define("enabled", d.enabled());
        anchor = StringChoice.define(builder.comment("HOTBAR_RIGHT (just right of the hotbar, clear of the offhand slot) or a screen corner."),
                "anchor", d.anchor());
        offsetX = builder.comment("Corners: distance from the side edge. HOTBAR_RIGHT: extra shift to the right.")
                .defineInRange("offsetX", d.offsetX(), -512, 512);
        offsetY = builder.comment("Corners: distance from the top or bottom edge. HOTBAR_RIGHT: extra shift upwards.")
                .defineInRange("offsetY", d.offsetY(), -512, 512);
        scale = builder.comment("Widget size as a multiple of the GUI scale.")
                .defineInRange("scale", d.scale(), 0.5, 3.0);
        builder.pop();
    }

    public MagnetSettings read() {
        return new MagnetSettings(enabled.get(), anchor.get(), offsetX.get(), offsetY.get(), scale.get());
    }
}
