package io.github.dirtyredz.evileyeclient.screens.settings.layout;

public record SettingsLayout(Rect rail, Rect tabs, Rect list, Rect description, int footer, boolean compact) {
    public record Row(Rect label,Rect control,Rect reset,int height) {}
    public int tabCapacity(){return Math.max(1,rail.height()/20);}
    public int rowHeight(boolean searching){return compact?44:searching?40:26;}
    public Row row(int y,boolean searching){
        int x=list.x()+8,w=list.width()-16;
        int label=compact?w:Math.max(80,w/2);
        int cy=compact?y+20:y;
        int cx=compact?x:x+label+4;
        return new Row(new Rect(x,y,label,18),new Rect(cx,cy,x+w-22-cx,20),new Rect(x+w-18,cy,18,20),rowHeight(searching));
    }
    public record Rect(int x,int y,int width,int height){
        public boolean contains(double px,double py){return px>=x&&py>=y&&px<x+width&&py<y+height;}
        public boolean intersects(Rect b){return width>0&&height>0&&b.width>0&&b.height>0&&x<b.x+b.width&&x+width>b.x&&y<b.y+b.height&&y+height>b.y;}
    }
    public static SettingsLayout of(int width,int height){
        int sidebar=width<480?104:148,footer=height-36;
        int description=width>=620?Math.min(220,width/4):0;
        int x=sidebar+16,w=width-x-description-16;
        return new SettingsLayout(new Rect(8,40,sidebar,footer-48),new Rect(x,40,w,26),
            new Rect(x,70,w,footer-78),new Rect(width-description-8,40,description,description==0?0:footer-48),footer,width<480);
    }
}
