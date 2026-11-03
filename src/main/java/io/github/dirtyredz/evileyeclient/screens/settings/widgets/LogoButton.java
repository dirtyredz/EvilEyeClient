package io.github.dirtyredz.evileyeclient.screens.settings.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Shared original logo, also declared as the mod-list icon. */
public final class LogoButton extends SettingRow {
    public static final ResourceLocation LOGO=ResourceLocation.fromNamespaceAndPath("evileye_client","textures/gui/logo.png");
    public LogoButton(int x,int y,Runnable action){super(x,y,20,20,"Evil Eye settings",action);}
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
        g.fill(getX(),getY(),getX()+20,getY()+20,isHoveredOrFocused()?0xff53615f:0xff242a2a);
        g.blit(LOGO,getX()+2,getY()+2,0,0,16,16,16,16);
        if(isFocused())g.renderOutline(getX(),getY(),20,20,0xffb1eee1);
    }
}
