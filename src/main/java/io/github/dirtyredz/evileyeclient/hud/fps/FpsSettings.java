package io.github.dirtyredz.evileyeclient.hud.fps;
public record FpsSettings(boolean enabled, Corner corner, int offsetX, int offsetY, boolean showMin, boolean showAverage) {
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
    public static final FpsSettings DEFAULT=new FpsSettings(false,Corner.TOP_LEFT,4,4,false,false);
    public FpsSettings {
        if (corner==null) corner=Corner.TOP_LEFT;
        offsetX=Math.clamp(offsetX,0,512);offsetY=Math.clamp(offsetY,0,512);
    }
    public boolean visible(boolean hidden,boolean debug,boolean inWorld) { return enabled && !hidden && !debug && inWorld; }
}
