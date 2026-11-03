package io.github.dirtyredz.evileyeclient.inventory.equipment;

public enum EquipmentTab {
    EQUIPMENT("Equipment"), COSMETICS("Cosmetics"), INFO("Attributes & Effects");
    public final String label;
    EquipmentTab(String label){this.label=label;}
    public EquipmentLayout.Rect bounds(int panelWidth){
        int w=(panelWidth-16)/4;
        return new EquipmentLayout.Rect(8+ordinal()*w,8,(this==INFO?panelWidth-16-2*w:w)-2,20);
    }
}
