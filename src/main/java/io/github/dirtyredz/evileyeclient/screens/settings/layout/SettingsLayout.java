package io.github.dirtyredz.evileyeclient.screens.settings.layout;

public record SettingsLayout(Rect rail, Rect tabs, Rect list, Rect description, int footer, boolean compact) {
    public record Row(Rect label,Rect control,Rect reset,int height) {}
    public int tabCapacity(){return Math.max(1,(tabs.width()-44)/88);}
    public int rowHeight(boolean searching){return compact?48:searching?44:28;}
    public Row row(int y,boolean searching){
        int x=list.x()+8,w=list.width()-16;
        int cx=compact?x:x+w/2,cy=compact||searching?y+20:y;
        int cw=compact?w-32:w-w/2-32;
        return new Row(new Rect(x,y,compact||searching?w:w/2-8,18),
            new Rect(cx,cy,cw,20),new Rect(x+w-26,cy,26,20),rowHeight(searching));
    }
    public record Rect(int x, int y, int width, int height) {
        public boolean contains(double px, double py) { return px >= x && py >= y && px < x + width && py < y + height; }
        public boolean intersects(Rect b) { return x < b.x + b.width && x + width > b.x && y < b.y + b.height && y + height > b.y; }
    }
    public static SettingsLayout of(int width, int height) {
        int footer = height - 40;
        boolean compact = width < 560;
        int content = Math.max(160, width - 76);
        int listWidth = compact ? content : content - 200;
        int descriptionHeight = compact ? (height < 300 ? 0 : 64) : height - 100;
        int listHeight = Math.max(48, height - 132 - (compact && descriptionHeight > 0 ? descriptionHeight + 8 : 0));
        return new SettingsLayout(new Rect(16, 52, 36, height - 100),
                new Rect(60, 52, listWidth, 24), new Rect(60, 84, listWidth, listHeight),
                compact ? new Rect(60, 84 + listHeight + 8, listWidth, descriptionHeight)
                        : new Rect(width - 208, 52, 192, height - 100), footer, compact);
    }
}
