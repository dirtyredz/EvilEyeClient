package io.github.dirtyredz.evileyeclient.screens.settings.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Shared original logo, also declared as the mod-list icon. */
public final class LogoButton extends Button {
    public static final ResourceLocation LOGO=ResourceLocation.fromNamespaceAndPath("evileye_client","textures/gui/logo.png");
    public LogoButton(int x,int y,Runnable action){
        super(x,y,20,20,Component.literal("Evil Eye settings"),button->action.run(),DEFAULT_NARRATION);
    }
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
        super.renderWidget(g,mx,my,dt);
        g.blit(LOGO,getX()+2,getY()+2,0,0,16,16,16,16);
    }
    @Override public void renderString(GuiGraphics g,Font font,int color){
        // Icon-only visually; retain the message for narration and the existing tooltip.
    }
}
