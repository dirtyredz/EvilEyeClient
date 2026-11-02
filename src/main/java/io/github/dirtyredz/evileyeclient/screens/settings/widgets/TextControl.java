package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
public final class TextControl extends EditBox {
    public TextControl(Font font, int x, int y, int width, String label, String value, Consumer<String> change) {
        super(font,x,y,width,20,Component.literal(label)); setBordered(false); setMaxLength(4096); setValue(value); setResponder(change);
    }
    @Override public void renderWidget(net.minecraft.client.gui.GuiGraphics graphics,int mouseX,int mouseY,float partial){
        io.github.dirtyredz.evileyeclient.screens.settings.render.SettingsPainter.panel(graphics,getX()-2,getY(),width+4,height,0xff141617);
        if(isFocused())graphics.renderOutline(getX()-2,getY(),width+4,height,0xffdfad70);
        super.renderWidget(graphics,mouseX,mouseY,partial);
    }
}
