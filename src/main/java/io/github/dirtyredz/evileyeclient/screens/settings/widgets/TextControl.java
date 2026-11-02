package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
public final class TextControl extends EditBox {
    public TextControl(Font font, int x, int y, int width, String label, String value, Consumer<String> change) {
        super(font,x,y,width,20,Component.literal(label)); setMaxLength(4096); setValue(value); setResponder(change);
    }
}

