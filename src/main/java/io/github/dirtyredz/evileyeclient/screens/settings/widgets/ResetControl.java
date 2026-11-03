package io.github.dirtyredz.evileyeclient.screens.settings.widgets;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphics;

/** A quiet reset affordance, revealed by hover/focus or an edited draft. */
public final class ResetControl extends SettingRow {
    private final BooleanSupplier changed;
    public ResetControl(int x,int y,BooleanSupplier changed,Runnable action){super(x,y,18,20,"↺",action);this.changed=changed;}
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
        if(changed.getAsBoolean()||isHoveredOrFocused())super.renderWidget(g,mx,my,dt);
    }
}
