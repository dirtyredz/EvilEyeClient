package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

/**
 * The equipment menu's own views, always the first three strip tabs ({@link PanelTab} adds the storage tabs). Icon-only
 * (the name is the hover tooltip).
 */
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
    /** The equipment views lead the strip, so their visible index is their ordinal. */
    public EquipmentLayout.Rect bounds(int panelWidth,boolean selected){
        return EquipmentStrip.tab(ordinal(),selected);
    }
}
