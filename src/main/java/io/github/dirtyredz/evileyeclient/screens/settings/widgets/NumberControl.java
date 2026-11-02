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
    @Override protected void applyValue() {
        double next=NumericValueMath.value(value,min,max,!type.equals("double"));
        Object result;
        if (type.equals("integer")) result=(int)next;
        else if (type.equals("long")) result=(long)next;
        else result=next;
        change.accept(result);
    }
}

