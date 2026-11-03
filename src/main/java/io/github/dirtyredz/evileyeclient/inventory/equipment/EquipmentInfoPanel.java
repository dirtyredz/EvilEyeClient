package io.github.dirtyredz.evileyeclient.inventory.equipment;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import java.util.List;

/** Registry-driven attributes and active effects include optional mods without class dependencies. */
final class EquipmentInfoPanel {
    private List<String> rows=List.of();
    void refresh(Player player){
        List<String> next=new ArrayList<>();next.add("Attributes (client-known values)");
        next.add("Health: "+EquipmentInfoFormat.attribute(player.getHealth())+" / "+EquipmentInfoFormat.attribute(player.getMaxHealth()));
        BuiltInRegistries.ATTRIBUTE.holders().forEach(holder->{
            if(player.getAttributes().hasAttribute(holder))next.add(Component.translatable(holder.value().getDescriptionId()).getString()
                +": "+EquipmentInfoFormat.attribute(player.getAttributeValue(holder)));
        });
        next.add("Active effects");
        player.getActiveEffects().stream().sorted(java.util.Comparator.comparing(e->e.getDescriptionId())).forEach(e->
            next.add(EquipmentInfoFormat.effect(Component.translatable(e.getDescriptionId()).getString(),e.getAmplifier(),e.getDuration())));
        rows=List.copyOf(next);
    }
    int capacity(int height){return Math.max(1,(height-154)/12)*2;}
    int pages(int height){return Math.max(1,(rows.size()+capacity(height)-1)/capacity(height));}
    void render(GuiGraphics g,Font font,int left,int top,int width,int height,int page){
        int count=capacity(height),perColumn=count/2,columnWidth=(width-16)/2;
        for(int i=page*count;i<Math.min(rows.size(),(page+1)*count);i++){
            int local=i-page*count,x=left+8+local/perColumn*columnWidth,y=top+50+local%perColumn*12;
            g.drawString(font,font.plainSubstrByWidth(rows.get(i),columnWidth-6),x,y,0xffe4eceb,false);
        }
    }
    void tooltip(GuiGraphics g,Font font,int left,int top,int width,int height,int page,int mx,int my){
        int perColumn=capacity(height)/2,columnWidth=(width-16)/2;
        int x=mx-left-8,y=my-top-50;
        if(x<0||x>=columnWidth*2||y<0||y>=perColumn*12)return;
        int index=page*capacity(height)+(x/columnWidth)*perColumn+y/12;
        if(index<rows.size())g.renderTooltip(font,Component.literal(rows.get(index)),mx,my);
    }
}
