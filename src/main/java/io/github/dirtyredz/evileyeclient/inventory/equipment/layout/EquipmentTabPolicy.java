package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import java.util.ArrayList;
import java.util.List;

/**
 * Which tabs the strip shows and in what order: the three equipment views always, then Backpack and Ender while the
 * player carries one (and embedded storage is negotiated). Pure.
 */
public final class EquipmentTabPolicy {
    private EquipmentTabPolicy() {
    }

    public static List<PanelTab> visible(boolean backpack, boolean ender) {
        List<PanelTab> tabs = new ArrayList<>(List.of(PanelTab.EQUIPMENT, PanelTab.COSMETICS, PanelTab.INFO));
        if (backpack) {
            tabs.add(PanelTab.BACKPACK);
        }
        if (ender) {
            tabs.add(PanelTab.ENDER);
        }
        return tabs;
    }

    /** {@code selected} while it is visible; otherwise the Equipment tab (a storage item left the inventory). */
    public static PanelTab selection(PanelTab selected, List<PanelTab> visible) {
        return visible.contains(selected) ? selected : PanelTab.EQUIPMENT;
    }
}
