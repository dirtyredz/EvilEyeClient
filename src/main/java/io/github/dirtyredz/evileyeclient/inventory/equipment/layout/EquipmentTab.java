package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

/** The panel's tabs. Icon-only (the name is the hover tooltip) so the strip's right side stays free for storage tabs. */
public enum EquipmentTab {
    EQUIPMENT("Equipment"), COSMETICS("Cosmetics"), INFO("Attributes & Effects");
    public final String label;
    public static final int FRAME_TOP=24;
    /** Width of one tab and the distance between tab starts (two pixels apart). */
    public static final int WIDTH=28;
    public static final int PITCH=WIDTH+2;
    /** Space between the panel edge and the first tab, and between the last storage slot and the right edge. */
    public static final int MARGIN=8;
    EquipmentTab(String label){this.label=label;}
    public EquipmentLayout.Rect bounds(int panelWidth){
        return bounds(panelWidth,true);
    }
    public EquipmentLayout.Rect bounds(int panelWidth,boolean selected){
        int y=selected?0:4;
        return new EquipmentLayout.Rect(MARGIN+ordinal()*PITCH,y,WIDTH,FRAME_TOP+1-y);
    }
}
