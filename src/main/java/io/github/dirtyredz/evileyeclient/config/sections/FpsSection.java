package io.github.dirtyredz.evileyeclient.config.sections;
import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import io.github.dirtyredz.evileyeclient.hud.fps.FpsSettings;
import net.neoforged.neoforge.common.ModConfigSpec;
public final class FpsSection {
    private final ModConfigSpec.BooleanValue enabled,min,average;
    private final StringChoice<ScreenCorner> corner;
    private final ModConfigSpec.IntValue x,y;
    public FpsSection(ModConfigSpec.Builder b){
        var d=FpsSettings.DEFAULT;b.comment("Small FPS HUD; hidden with the GUI or debug overlay.").push("fps");
        enabled=b.comment("Show FPS.").define("enabled",d.enabled());
        corner=StringChoice.define(b.comment("Screen corner: TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT or BOTTOM_RIGHT."),"corner",d.corner());
        x=b.comment("Horizontal inset in GUI pixels.").defineInRange("offsetX",d.offsetX(),0,512);
        y=b.comment("Vertical inset in GUI pixels.").defineInRange("offsetY",d.offsetY(),0,512);
        min=b.comment("Minimum of up to 60 one-second samples while visible.").define("showMin",d.showMin());
        average=b.comment("Average of up to 60 one-second samples while visible.").define("showAverage",d.showAverage());b.pop();
    }
    public FpsSettings read(){return new FpsSettings(enabled.get(),corner.get(),x.get(),y.get(),min.get(),average.get());}
}
