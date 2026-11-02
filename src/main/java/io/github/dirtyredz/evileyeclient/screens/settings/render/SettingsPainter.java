package io.github.dirtyredz.evileyeclient.screens.settings.render;
import net.minecraft.client.gui.GuiGraphics;
public final class SettingsPainter {
    public static final int ACCENT = 0xffdfad70, TEXT = 0xffe5e3df, MUTED = 0xffa8a5a1;
    private SettingsPainter() {}
    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w < 8 || h < 8) return;
        g.fill(x + 4, y, x + w - 4, y + h, color);
        g.fill(x + 2, y + 1, x + w - 2, y + h - 1, color);
        g.fill(x, y + 4, x + w, y + h - 4, color);
    }
}

