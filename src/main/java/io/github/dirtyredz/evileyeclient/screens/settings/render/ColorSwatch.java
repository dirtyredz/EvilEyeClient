package io.github.dirtyredz.evileyeclient.screens.settings.render;
import io.github.dirtyredz.evileyeclient.config.ConfigColors;
import net.minecraft.client.gui.GuiGraphics;
public final class ColorSwatch {
    private ColorSwatch(){}
    public static void render(GuiGraphics graphics,int x,int y,Object value){
        if(value instanceof String text&&ConfigColors.isNamedOrHex(text)){
            graphics.fill(x,y,x+10,y+10,0xff000000|ConfigColors.parseNamedOrHex(text));
            graphics.renderOutline(x-1,y-1,12,12,SettingsPainter.MUTED);
        }
    }
}
