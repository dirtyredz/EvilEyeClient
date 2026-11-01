package io.github.dirtyredz.evileyeclient.screens.advancements;

import net.minecraft.client.gui.GuiGraphics;

/** Colour multiplier for the sprites drawn next, so one vanilla sprite serves every configured colour. */
final class Tint {
    private Tint() {
    }

    static void apply(GuiGraphics graphics, int rgb) {
        graphics.setColor(((rgb >> 16) & 0xFF) / 255F, ((rgb >> 8) & 0xFF) / 255F, (rgb & 0xFF) / 255F, 1F);
    }

    static void reset(GuiGraphics graphics) {
        graphics.setColor(1F, 1F, 1F, 1F);
    }
}
