package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.gui.GuiGraphics;
import io.github.dirtyredz.evileyeclient.screens.settings.render.SettingsPainter;
/** Focusable inspection target remains available when a value is read-only. */
public final class SettingLabel extends SettingRow {
    public SettingLabel(int x,int y,int width,String label,Runnable inspect){super(x,y,width,18,label,inspect);}
    @Override protected void renderWidget(GuiGraphics graphics,int mouseX,int mouseY,float partial){
        if(isFocused())graphics.renderOutline(getX()-2,getY()-2,width+4,height+2,SettingsPainter.ACCENT);
    }
}
