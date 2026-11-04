package io.github.dirtyredz.evileyeclient.inventory.equipment.info;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Registry-driven attributes and every active MobEffect, including mods and effects hidden from the HUD. */
public final class EquipmentInfoPanel {
    private List<String> attributes=List.of();
    private List<MobEffectInstance> effects=List.of();

    public void refresh(Player player){
        List<String> next=new ArrayList<>();
        next.add("Health: "+EquipmentInfoFormat.attribute(player.getHealth())+" / "+EquipmentInfoFormat.attribute(player.getMaxHealth()));
        BuiltInRegistries.ATTRIBUTE.holders().forEach(holder->{
            if(player.getAttributes().hasAttribute(holder))next.add(Component.translatable(holder.value().getDescriptionId()).getString()
                    +": "+EquipmentInfoFormat.attribute(player.getAttributeValue(holder)));
        });
        attributes=List.copyOf(next);
        // Stable registry order: countdowns never reorder the list beneath the pointer.
        effects=player.getActiveEffects().stream().sorted(Comparator.comparing(
                e->BuiltInRegistries.MOB_EFFECT.getKey(e.getEffect().value()).toString())).toList();
    }

    public int pages(int height){return new EquipmentInfoLayout(340,height).pages(attributes.size(),effects.size());}

    public void render(GuiGraphics g,Font font,int left,int top,int width,int height,int page){
        var layout=new EquipmentInfoLayout(width,height);
        int right=left+layout.row(0,true).x();
        g.drawString(font,"Attributes",left+8,top+38,0xffb1eee1,false);
        g.drawString(font,"Active effects",right,top+38,0xffb1eee1,false);
        int first=layout.first(page,attributes.size(),false);
        for(int local=0;local<layout.capacity(false)&&first+local<attributes.size();local++){
            var r=layout.row(local,false);
            g.drawString(font,font.plainSubstrByWidth(attributes.get(first+local),r.width()-4),left+r.x(),top+r.y(),0xffe4eceb,false);
        }
        first=layout.first(page,effects.size(),true);
        for(int local=0;local<layout.capacity(true)&&first+local<effects.size();local++){
            var effect=effects.get(first+local);
            var r=layout.row(local,true);
            int x=left+r.x(),y=top+r.y();
            g.blit(x,y+2,0,18,18,Minecraft.getInstance().getMobEffectTextures().get(effect.getEffect()));
            String level=" "+(effect.getAmplifier()+1);
            String name=font.plainSubstrByWidth(effect.getEffect().value().getDisplayName().getString(),r.width()-26-font.width(level));
            g.drawString(font,name+level,x+24,y+2,0xffe4eceb,false);
            g.drawString(font,EquipmentInfoFormat.duration(effect.getDuration()),x+24,y+12,0xffb1eee1,false);
        }
        if(effects.isEmpty())g.drawString(font,"No active effects",right,top+EquipmentInfoLayout.CONTENT_TOP,0xffa0b9b5,false);
        g.drawString(font,"Client-known values",left+8,top+height-19,0xffa0b9b5,false);
    }

    public void tooltip(GuiGraphics g,Font font,int left,int top,int width,int height,int page,int mx,int my){
        var layout=new EquipmentInfoLayout(width,height);
        int local=layout.hit(mx-left,my-top,false);
        if(local>=0){
            int index=layout.first(page,attributes.size(),false)+local;
            if(index<attributes.size())g.renderTooltip(font,Component.literal(attributes.get(index)),mx,my);
        }
        local=layout.hit(mx-left,my-top,true);
        if(local>=0){
            int index=layout.first(page,effects.size(),true)+local;
            if(index<effects.size()){
                var effect=effects.get(index);
                g.renderTooltip(font,Component.literal(EquipmentInfoFormat.effect(
                        effect.getEffect().value().getDisplayName().getString(),effect.getAmplifier(),effect.getDuration())),mx,my);
            }
        }
    }

}
