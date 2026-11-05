package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Which storage tabs show: only those whose target exists, never while a modal editor holds input. Pure. */
public final class StorageTabPolicy {
    private StorageTabPolicy() {
    }

    /**
     * @param available tabs whose target the mod's own key would find right now
     * @param modal     whether a modal editor (the equipment visibility editor) holds input
     * @return the tabs to show, in {@link StorageTab} order
     */
    public static List<StorageTab> visible(Set<StorageTab> available, boolean modal) {
        List<StorageTab> out = new ArrayList<>(StorageTab.values().length);
        if (modal) {
            return out;
        }
        for (StorageTab tab : StorageTab.values()) {
            if (available.contains(tab)) {
                out.add(tab);
            }
        }
        return out;
    }
}
