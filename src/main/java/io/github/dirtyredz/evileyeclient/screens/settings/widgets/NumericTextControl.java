package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import java.util.function.Consumer;

/** Editable scalar with a non-editable unit suffix. */
public final class NumericTextControl extends TextControl {
    private final Font font;
    private final String unit;
    public NumericTextControl(Font font,int x,int y,int width,String label,String value,String unit,Consumer<String> change){
        super(font,x,y,Math.max(24,width-(unit.isEmpty()?0:font.width(unit)+6)),label,value,change);
        this.font=font;this.unit=unit;
    }
    @Override public void renderWidget(GuiGraphics g,int mx,int my,float dt){
        super.renderWidget(g,mx,my,dt);
        if(!unit.isEmpty())g.drawString(font,unit,getX()+getWidth()+4,getY()+6,0xffa8b5b3,false);
    }
}
