package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * The panel's tab strip (the top {@link EquipmentTab#FRAME_TOP} pixels): where the panel's own tabs end and which slots
 * are free to their right. Other features that want a place in the strip ask here instead of re-deriving the geometry. Pure.
 */
public final class EquipmentStrip {
    private EquipmentStrip() {
    }

    /** X (relative to the panel) where the panel's own tabs end. */
    public static int tabsEnd() {
        return EquipmentTab.MARGIN + EquipmentTab.values().length * EquipmentTab.PITCH;
    }

    /**
     * Up to {@code count} square slots of {@code size} with {@code gap} between them, packed against the panel's right
     * margin (first slot rightmost) and level with the unselected panel tabs; fewer when the strip's free part is full.
     */
    public static List<Rect> trailingSlots(Rect panel, int count, int size, int gap) {
        List<Rect> slots = new ArrayList<>(Math.max(count, 0));
        int y = panel.y() + EquipmentTab.FRAME_TOP - 1 - size;
        for (int i = 0; i < count; i++) {
            int x = panel.right() - EquipmentTab.MARGIN - size - i * (size + gap);
            if (x < panel.x() + tabsEnd() + gap) {
                break;
            }
            slots.add(new Rect(x, y, size, size));
        }
        return slots;
    }
}
