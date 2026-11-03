package io.github.dirtyredz.evileyeclient.hud.fps;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
public final class FpsHud {
    private static final FpsMath HISTORY=new FpsMath();
    private static long sampled;
    private static Object level;
    private FpsHud(){}
    public static void registerLayer(RegisterGuiLayersEvent event){event.registerAboveAll(EvilEyeClient.id("fps"),FpsHud::render);}
    private static void render(GuiGraphics graphics,DeltaTracker delta){
        var mc=Minecraft.getInstance();var settings=ClientConfig.fps();
        if(!settings.visible(mc.options.hideGui,mc.getDebugOverlay().showDebugScreen(),mc.player!=null)){
            HISTORY.clear();sampled=0;level=null;return;
        }
        long now=System.nanoTime();
        if(level!=mc.level){HISTORY.clear();sampled=0;level=mc.level;}
        if(sampled==0||now-sampled>=1_000_000_000L){HISTORY.add(mc.getFps());sampled=now;}
        String text=HISTORY.format(mc.getFps(),settings);
        int[] at=FpsMath.position(settings,graphics.guiWidth(),graphics.guiHeight(),mc.font.width(text),mc.font.lineHeight);
        graphics.drawString(mc.font,text,at[0],at[1],0xFFFFFF,true);
    }
}
