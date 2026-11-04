package io.github.dirtyredz.evileyeclient.hud.fps;
import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
public record FpsSettings(boolean enabled, ScreenCorner corner, int offsetX, int offsetY, boolean showMin, boolean showAverage) {
    public static final FpsSettings DEFAULT=new FpsSettings(false,ScreenCorner.TOP_LEFT,4,4,false,false);
    public FpsSettings {
        if (corner==null) corner=ScreenCorner.TOP_LEFT;
        offsetX=Math.clamp(offsetX,0,512);offsetY=Math.clamp(offsetY,0,512);
    }
    public boolean visible(boolean hidden,boolean debug,boolean inWorld) { return enabled && !hidden && !debug && inWorld; }
}
