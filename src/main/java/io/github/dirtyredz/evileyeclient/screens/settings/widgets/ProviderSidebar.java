package io.github.dirtyredz.evileyeclient.screens.settings.widgets;

import io.github.dirtyredz.evileyeclient.screens.settings.model.SettingsSession;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SettingsMetadata;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.SidebarLayout;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.SettingsLayout.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.neoforged.fml.ModList;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Discovered providers and their sections; no hardcoded provider navigation. */
public final class ProviderSidebar {
    private int offset,count;
    public void scroll(int delta){offset=Math.clamp(offset+delta,0,Math.max(0,count-1));}
    public static String name(String id){return ModList.get().getModContainerById(id).map(c->c.getModInfo().getDisplayName()).orElse(id);}
    public static String version(String id){return ModList.get().getModContainerById(id).map(c->c.getModInfo().getVersion().toString()).orElse("Server provider");}
    public static void header(GuiGraphics g,Font font,String id,Rect r){
        g.fill(r.x(),r.y(),r.x()+r.width(),r.y()+r.height(),0xc0101516);
        g.blit(LogoButton.LOGO,r.x()+5,r.y()+5,0,0,16,16,16,16);
        g.drawString(font,font.plainSubstrByWidth(name(id),r.width()-30),r.x()+27,r.y()+9,0xffb1eee1,false);
    }
    public void build(SettingsSession session,Rect area,String selected,String section,BiConsumer<String,String> choose,Consumer<AbstractWidget> add){
        var entries=new ArrayList<SidebarLayout.Entry>();
        for(var state:session.states()){
            String id=state.provider.id();entries.add(new SidebarLayout.Entry(id,""));
            for(String part:SectionTabs.sections(state))entries.add(new SidebarLayout.Entry(id,part));
        }
        count=entries.size();offset=Math.min(offset,Math.max(0,count-1));
        for(var placed:SidebarLayout.visible(entries,area,offset)){
            var e=placed.entry();var r=placed.bounds();boolean provider=e.section().isEmpty();
            String label=provider?name(e.provider()):SettingsMetadata.label(e.section());
            add.accept(new SettingRow(r.x(),r.y(),r.width(),r.height(),label,()->choose.accept(e.provider(),e.section())){
                @Override protected void renderWidget(GuiGraphics g,int mx,int my,float dt){
                    boolean chosen=e.provider().equals(selected)&&e.section().equals(section);
                    g.fill(getX(),getY(),getX()+width,getY()+height,chosen?0xc0304442:isHoveredOrFocused()?0xb0283031:0x80101415);
                    if(chosen)g.fill(getX()+width-3,getY(),getX()+width,getY()+height,0xffb1eee1);
                    Font f=Minecraft.getInstance().font;int x=getX()+8;
                    if(provider){g.blit(LogoButton.LOGO,x,getY()+8,0,0,16,16,16,16);x+=22;}
                    g.drawString(f,f.plainSubstrByWidth(label,getX()+width-x-6),x,getY()+6,0xffb1eee1,false);
                    if(provider)g.drawString(f,f.plainSubstrByWidth(version(e.provider()),width-36),x,getY()+20,0xffa7b5b4,false);
                }
            });
        }
    }
}
