package io.github.dirtyredz.evileyeclient.screens.settings.render;
import net.minecraft.client.gui.GuiGraphics;
public final class SettingsPainter {
    public static final int ACCENT = 0xffb1eee1, TEXT = 0xffe5eeed, MUTED = 0xffa8b5b3;
    private SettingsPainter() {}
    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w < 8 || h < 8) return;
        g.fill(x,y,x+w,y+h,color);
    }
}
