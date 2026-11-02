package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import io.github.dirtyredz.evileyeclient.screens.settings.render.SettingsPainter;

/** Original focusable button style used for actions and row controls. */
public class SettingRow extends AbstractButton {
    private final Runnable action;
    public SettingRow(int x, int y, int w, int h, String label, Runnable action) {
        super(x, y, w, h, buttonText(label)); this.action = action;
    }
    protected static Component buttonText(String label){
        if(java.util.Set.of("Apply","Undo","Done","Info","Continue","Discard","Cancel","Previous","Next","Add","Save draft","ON","OFF").contains(label))
            return Component.translatableWithFallback("evileye_client.settings."+label.toLowerCase(java.util.Locale.ROOT).replace(' ','_'),label);
        return Component.literal(label);
    }
    @Override public void onPress() { action.run(); }
    @Override protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
        SettingsPainter.panel(g, getX(), getY(), width, height, active ? isHoveredOrFocused() ? 0xff514537 : 0xff373631 : 0xff242424);
        if (isFocused()) g.renderOutline(getX(), getY(), width, height, SettingsPainter.ACCENT);
        g.drawCenteredString(Minecraft.getInstance().font, Minecraft.getInstance().font.plainSubstrByWidth(getMessage().getString(),width-6), getX() + width / 2, getY() + (height - 8) / 2,
                active ? SettingsPainter.TEXT : SettingsPainter.MUTED);
    }
    @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
