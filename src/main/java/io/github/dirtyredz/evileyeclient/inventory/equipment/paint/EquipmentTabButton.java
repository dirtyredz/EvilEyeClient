package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Tab silhouette matches the owned panel; the selected tab opens directly into its frame. Icon-only; the name is the tooltip. */
public final class EquipmentTabButton extends Button {
    private static final int PANEL=EquipmentPanelStyle.PANEL;
    private static final int BORDER=EquipmentPanelStyle.BORDER;
    private final boolean selected;
    private final ItemStack icon;

    public EquipmentTabButton(int left,int top,int panelWidth,EquipmentTab tab,boolean selected,Runnable action){
        super(left+tab.bounds(panelWidth,selected).x(),top+tab.bounds(panelWidth,selected).y(),
                tab.bounds(panelWidth,selected).width(),tab.bounds(panelWidth,selected).height(),
                Component.literal(tab.label),button->action.run(),DEFAULT_NARRATION);
        this.selected=selected;
        this.icon=new ItemStack(iconItem(tab));
        setTooltip(Tooltip.create(Component.literal(tab.label)));
    }

    private static Item iconItem(EquipmentTab tab){
        return switch(tab){
            case EQUIPMENT->Items.IRON_CHESTPLATE;
            case COSMETICS->Items.LEATHER_CHESTPLATE;
            case INFO->Items.ENCHANTED_BOOK;
        };
    }

    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
        int x=getX(),y=getY(),right=x+width,bottom=y+height;
        g.fill(x+1,y+1,right-1,bottom-1,selected?PANEL:0xf0121b1f);
        int border=isHoveredOrFocused()?EquipmentPanelStyle.BORDER_HOVER:BORDER;
        g.fill(x+2,y,right-2,y+1,border);
        g.fill(x+1,y+1,x+2,y+2,border);
        g.fill(right-2,y+1,right-1,y+2,border);
        g.fill(x,y+2,x+1,bottom,border);
        g.fill(right-1,y+2,right,bottom,border);
        if(!selected)g.fill(x,bottom-1,right,bottom,BORDER);
        g.renderItem(icon,x+(width-16)/2,bottom-4-16);
        if(isFocused())g.fill(x+5,y+height-5,right-5,y+height-4,0xffe4eceb);
    }
}
