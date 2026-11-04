package io.github.dirtyredz.evileyeclient.inventory.equipment.info;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

/** Two independent lists share page controls; a shorter list stays on its final page. No scrolling. */
public record EquipmentInfoLayout(int width,int height) {
    public static final int CONTENT_TOP=54;
    public static final int ATTRIBUTE_HEIGHT=12;
    public static final int EFFECT_HEIGHT=24;
    public int columnWidth(){return (width-24)/2;}
    public int capacity(boolean effects){return Math.max(1,(height-CONTENT_TOP-30)/(effects?EFFECT_HEIGHT:ATTRIBUTE_HEIGHT));}
    public int pages(int count,boolean effects){return Math.max(1,(count+capacity(effects)-1)/capacity(effects));}
    public int pages(int attributes,int effects){return Math.max(pages(attributes,false),pages(effects,true));}
    public int first(int page,int count,boolean effects){return Math.clamp(page,0,pages(count,effects)-1)*capacity(effects);}
    public Rect row(int local,boolean effects){
        int rowHeight=effects?EFFECT_HEIGHT:ATTRIBUTE_HEIGHT;
        return new Rect(8+(effects?columnWidth()+8:0),CONTENT_TOP+local*rowHeight,columnWidth(),rowHeight);
    }
    public int hit(int x,int y,boolean effects){
        Rect first=row(0,effects);
        int rowHeight=effects?EFFECT_HEIGHT:ATTRIBUTE_HEIGHT;
        if(x<first.x()||x>=first.right()||y<CONTENT_TOP||y>=CONTENT_TOP+capacity(effects)*rowHeight)return -1;
        return (y-CONTENT_TOP)/rowHeight;
    }
}
