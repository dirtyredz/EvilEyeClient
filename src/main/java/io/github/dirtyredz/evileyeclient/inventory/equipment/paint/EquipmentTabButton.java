package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Tab silhouette matches the owned panel; the selected tab opens directly into its frame. */
public final class EquipmentTabButton extends Button {
    static final int PANEL=0xf01b2428;
    static final int BORDER=0xff8bc7bd;
    private final boolean selected;

    public EquipmentTabButton(int left,int top,int panelWidth,EquipmentTab tab,boolean selected,Runnable action){
        super(left+tab.bounds(panelWidth,selected).x(),top+tab.bounds(panelWidth,selected).y(),
                tab.bounds(panelWidth,selected).width(),tab.bounds(panelWidth,selected).height(),
                Component.literal(tab.label),button->action.run(),DEFAULT_NARRATION);
        this.selected=selected;
    }

    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
        int x=getX(),y=getY(),right=x+width,bottom=y+height;
        g.fill(x+1,y+1,right-1,bottom-1,selected?PANEL:0xf0121b1f);
        int border=isHoveredOrFocused()?0xffd2fff4:BORDER;
        g.fill(x+2,y,right-2,y+1,border);
        g.fill(x+1,y+1,x+2,y+2,border);
        g.fill(right-2,y+1,right-1,y+2,border);
        g.fill(x,y+2,x+1,bottom,border);
        g.fill(right-1,y+2,right,bottom,border);
        if(!selected)g.fill(x,bottom-1,right,bottom,BORDER);
        var font=Minecraft.getInstance().font;
        renderScrollingString(g,font,4,selected?0xffe4eceb:0xffa0b9b5);
        if(isFocused())g.fill(x+5,y+height-5,right-5,y+height-4,0xffe4eceb);
    }
}
