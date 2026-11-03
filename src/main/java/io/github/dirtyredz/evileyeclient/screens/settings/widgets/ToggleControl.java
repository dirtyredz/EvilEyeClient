package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
public final class ToggleControl extends SettingRow {
    private boolean value;
    public ToggleControl(int x, int y, int w, boolean initial, Consumer<Boolean> change) {
        super(x,y,w,20, initial ? "ON" : "OFF", () -> {}); value = initial; this.change = change;
    }
    private final Consumer<Boolean> change;
    @Override public void onPress() { value = !value; setMessage(buttonText(value ? "ON" : "OFF")); change.accept(value); }
    @Override protected void renderWidget(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float dt){
        int x=getX()+getWidth()-18,y=getY()+3;
        g.renderOutline(x,y,14,14,active?0xffb1eee1:0xff697574);
        if(value)g.fill(x+3,y+3,x+11,y+11,active?0xffb1eee1:0xff697574);
        if(isHoveredOrFocused())g.renderOutline(x-2,y-2,18,18,0xffe4ffff);
    }
}
