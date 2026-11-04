package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;

/** Grows columns then rows; pages only after available screen space is exhausted. */
public record EquipmentGridLayout(int width,int height,int columns,int rows) {
    public static EquipmentGridLayout of(int screenWidth,int screenHeight,int slots){
        int maxColumns=Math.max(1,(screenWidth-144)/18);
        int maxRows=Math.max(4,(screenHeight-172)/18);
        int columns=Math.min(maxColumns,Math.max(12,(slots+3)/4));
        int rows=Math.min(maxRows,Math.max(4,(slots+columns-1)/columns));
        return new EquipmentGridLayout(Math.max(340,112+columns*18),164+rows*18,columns,rows);
    }
    public int capacity(){return columns*rows;}
    public int pages(int count){return Math.max(1,(count+capacity()-1)/capacity());}
    public Rect cell(int index){return new Rect(104+(index%columns)*18,54+(index/columns)*18,18,18);}
    public Rect fixed(int index,EquipmentTab tab){
        if(tab==EquipmentTab.INFO)return null;
        if(index==0)return new Rect(64,height-65,18,18);
        if(index<5)return new Rect(8+(index-1)%2*18,height-74+(index-1)/2*18,18,18);
        if(index<9)return tab==EquipmentTab.EQUIPMENT?new Rect(8,54+(index-5)*18,18,18):null;
        if(index<36)return new Rect(112+(index-9)%9*18,height-82+(index-9)/9*18,18,18);
        if(index<45)return new Rect(112+(index-36)*18,height-24,18,18);
        if(index==45)return new Rect(8,height-24,18,18);
        if(index<50)return tab==EquipmentTab.COSMETICS?new Rect(8,54+(index-46)*18,18,18):null;
        return null;
    }
    /** The fixed slot blocks painted as grids for {@code tab}: result, crafting, armour column, inventory, hotbar, offhand. */
    public List<SlotGroup> fixedGroups(EquipmentTab tab){
        List<SlotGroup> out=new ArrayList<>();
        int[][] blocks={{0,1,1},{1,2,2},{5,1,4},{9,9,3},{36,9,1},{45,1,1},{46,1,4}};
        for(int[] b:blocks){Rect r=fixed(b[0],tab);if(r!=null)out.add(new SlotGroup(r.x(),r.y(),b[1],b[2],0));}
        return out;
    }
    /** The curio grid blocks for {@code count} cells on the current page. */
    public List<SlotGroup> curioGroups(int count){return SlotGroup.curios(cell(0),columns,count);}
    public Optional<Rect> place(int screenWidth,int screenHeight,List<Rect> reserved){
        int cx=(screenWidth-width)/2,cy=(screenHeight-height)/2;
        Rect center=new Rect(cx,cy,width,height);
        if(fits(center,screenWidth,screenHeight,reserved))return Optional.of(center);
        for(int y=4;y+height<=screenHeight-4;y++)for(int x=4;x+width<=screenWidth-4;x++){
            Rect r=new Rect(x,y,width,height);
            if(fits(r,screenWidth,screenHeight,reserved))return Optional.of(r);
        }
        return Optional.empty();
    }
    private static boolean fits(Rect r,int w,int h,List<Rect> reserved){
        return r.x()>=4&&r.y()>=4&&r.right()<=w-4&&r.bottom()<=h-4&&reserved.stream().noneMatch(r::intersects);
    }
}
