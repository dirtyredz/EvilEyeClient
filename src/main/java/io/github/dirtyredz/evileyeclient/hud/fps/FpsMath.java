package io.github.dirtyredz.evileyeclient.hud.fps;
/** Last 60 one-second FPS samples; bounded memory and no frame-weighted average. */
public final class FpsMath {
    private final int[] samples=new int[60];
    private int size,next;
    public void add(int fps){samples[next]=Math.max(0,fps);next=(next+1)%samples.length;size=Math.min(size+1,samples.length);}
    public void clear(){size=0;next=0;}
    public int minimum(){int min=Integer.MAX_VALUE;for(int i=0;i<size;i++)min=Math.min(min,samples[i]);return size==0?0:min;}
    public int average(){long sum=0;for(int i=0;i<size;i++)sum+=samples[i];return size==0?0:(int)Math.round((double)sum/size);}
    public String format(int fps,FpsSettings settings){return Math.max(0,fps)+" FPS"+(settings.showMin()?" | min "+minimum():"")+(settings.showAverage()?" | avg "+average():"");}
    public static int[] position(FpsSettings s,int width,int height,int textWidth,int textHeight){
        boolean right=s.corner()==FpsSettings.Corner.TOP_RIGHT||s.corner()==FpsSettings.Corner.BOTTOM_RIGHT;
        boolean bottom=s.corner()==FpsSettings.Corner.BOTTOM_LEFT||s.corner()==FpsSettings.Corner.BOTTOM_RIGHT;
        return new int[]{Math.clamp(right?width-textWidth-s.offsetX():s.offsetX(),0,Math.max(0,width-textWidth)),
            Math.clamp(bottom?height-textHeight-s.offsetY():s.offsetY(),0,Math.max(0,height-textHeight))};
    }
}
