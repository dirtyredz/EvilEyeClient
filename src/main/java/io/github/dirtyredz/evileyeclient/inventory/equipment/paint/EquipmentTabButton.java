package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * One strip tab, the same silhouette for every tab (equipment views and storage alike) in the screen's
 * {@link PanelTheme}; the selected tab opens directly into the frame below. Icon-only (the item that tab stands for);
 * the name is the tooltip and narration.
 */
public final class EquipmentTabButton extends Button {
    private final PanelTheme theme;
    private final boolean selected;
    private final ItemStack icon;

    /** @param rect the tab's rectangle relative to the panel at ({@code left}, {@code top}) */
    public EquipmentTabButton(PanelTheme theme,int left,int top,Rect rect,ItemStack icon,Component label,boolean selected,Runnable action){
        super(left+rect.x(),top+rect.y(),rect.width(),rect.height(),label,button->action.run(),DEFAULT_NARRATION);
        this.theme=theme;
        this.selected=selected;
        this.icon=icon.copyWithCount(1);
        setTooltip(Tooltip.create(label));
    }

    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
        int x=getX(),y=getY(),right=x+width,bottom=y+height;
        g.fill(x+1,y+1,right-1,bottom-1,selected?theme.panel():theme.tabIdle());
        int border=isHoveredOrFocused()?theme.borderHover():theme.border();
        g.fill(x+2,y,right-2,y+1,border);
        g.fill(x+1,y+1,x+2,y+2,border);
        g.fill(right-2,y+1,right-1,y+2,border);
        g.fill(x,y+2,x+1,bottom,border);
        g.fill(right-1,y+2,right,bottom,border);
        if(!selected)g.fill(x,bottom-1,right,bottom,theme.border());
        if(!active)g.fill(x+1,y+1,right-1,bottom-1,0x60000000);
        g.renderItem(icon,x+(width-16)/2,bottom-4-16);
        if(isFocused())g.fill(x+5,y+height-5,right-5,y+height-4,0xffe4eceb);
    }
}
