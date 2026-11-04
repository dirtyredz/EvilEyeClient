package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

public enum EquipmentTab {
    EQUIPMENT("Equipment"), COSMETICS("Cosmetics"), INFO("Attributes & Effects");
    public final String label;
    public static final int FRAME_TOP=24;
    EquipmentTab(String label){this.label=label;}
    public EquipmentLayout.Rect bounds(int panelWidth){
        return bounds(panelWidth,true);
    }
    public EquipmentLayout.Rect bounds(int panelWidth,boolean selected){
        int w=(panelWidth-16)/4;
        int y=selected?0:4;
        return new EquipmentLayout.Rect(8+ordinal()*w,y,(this==INFO?panelWidth-16-2*w:w)-2,FRAME_TOP+1-y);
    }
}
