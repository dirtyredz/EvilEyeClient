package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
public final class ToggleControl extends SettingRow {
    private boolean value;
    public ToggleControl(int x, int y, int w, boolean initial, Consumer<Boolean> change) {
        super(x,y,w,20, initial ? "ON" : "OFF", () -> {}); value = initial; this.change = change;
    }
    private final Consumer<Boolean> change;
    @Override public void onPress() { value = !value; setMessage(Component.literal(value ? "ON" : "OFF")); change.accept(value); }
}

