package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * The panel's tab strip (the top {@link EquipmentTab#FRAME_TOP} pixels): where each visible tab sits, where the tabs
 * end and which slots are free to their right. Tabs are placed by their position in the visible order, never by enum
 * ordinal, so storage tabs follow the equipment views whichever are present. Other features that want a place in the
 * strip ask here instead of re-deriving the geometry. Pure.
 */
public final class EquipmentStrip {
    private EquipmentStrip() {
    }

    /** Tab {@code visibleIndex} relative to the panel; a selected tab is taller and joins the frame below. */
    public static Rect tab(int visibleIndex, boolean selected) {
        int y = selected ? 0 : 4;
        return new Rect(EquipmentTab.MARGIN + visibleIndex * EquipmentTab.PITCH, y, EquipmentTab.WIDTH, EquipmentTab.FRAME_TOP + 1 - y);
    }

    /** X (relative to the panel) where {@code count} tabs end. */
    public static int tabsEnd(int count) {
        return EquipmentTab.MARGIN + count * EquipmentTab.PITCH;
    }

    /** X (relative to the panel) where the equipment views' own tabs end. */
    public static int tabsEnd() {
        return tabsEnd(EquipmentTab.values().length);
    }

    /** True when {@code count} tabs fit a panel {@code panelWidth} wide. */
    public static boolean fits(int count, int panelWidth) {
        return tabsEnd(count) - 2 + EquipmentTab.MARGIN <= panelWidth;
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
