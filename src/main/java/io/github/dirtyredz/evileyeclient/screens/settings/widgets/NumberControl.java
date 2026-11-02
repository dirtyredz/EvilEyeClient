package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.NumericValueMath;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
public final class NumberControl extends AbstractSliderButton {
    private final double min, max;
    private final String type;
    private final Consumer<Object> change;
    public NumberControl(int x, int y, int width, double current, double min, double max, String type, Consumer<Object> change) {
        super(x,y,width,20,Component.literal("Adjust value"),NumericValueMath.fraction(current,min,max));
        this.min=min; this.max=max; this.type=type; this.change=change;
    }
    @Override protected void updateMessage() { setMessage(Component.literal("Adjust")); }
    public void reflect(Number number) {
        if(Double.isFinite(number.doubleValue()))value=NumericValueMath.fraction(number.doubleValue(),min,max);
    }
    @Override public void renderWidget(net.minecraft.client.gui.GuiGraphics graphics,int mouseX,int mouseY,float partial){
        io.github.dirtyredz.evileyeclient.screens.settings.render.SettingsPainter.panel(graphics,getX(),getY(),width,height,0xff373631);
        int start=getX()+6,end=getX()+width-6,y=getY()+height/2;
        graphics.fill(start,y-1,end,y+1,0xff66635b);
        int thumb=start+(int)Math.round(value*(end-start));
        graphics.fill(thumb-2,getY()+4,thumb+2,getY()+height-4,active?0xffdfad70:0xff77736c);
        if(isFocused())graphics.renderOutline(getX(),getY(),width,height,0xffdfad70);
    }
    @Override protected void applyValue() {
        double next=NumericValueMath.value(value,min,max,!type.equals("double"));
        Object result;
        if (type.equals("integer")) result=(int)next;
        else if (type.equals("long")) result=(long)next;
        else result=next;
        change.accept(result);
    }
}
