package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import java.util.List;

/** Pure full-height Backpack dock geometry; widgets, slots, painting and input share these rectangles. */
public record BackpackControlsLayout(int width, int height, int upgradeSlots) {
    public static final int SIZE = 18;
    /** Clear of the storage scrollbar (ends at 284), including the slot's one-pixel outline. */
    public static final int X = 289;
    public static final int SWITCH_WIDTH = 6;
    public static final int SWITCH_HEIGHT = 12;
    public static final int TAB_EDGE = 3;
    private static final int GAP = 4;
    private static final int MARGIN = PanelActionLayout.MARGIN;
    private static final int TOP = EquipmentTab.FRAME_TOP + GAP;
    private static final int UPGRADE_HEIGHT = SIZE + GAP + SWITCH_HEIGHT + GAP + SIZE + GAP;
    private static final int PAGER_HEIGHT = SIZE * 2 + GAP;

    public Rect settings() {
        return new Rect(X, TOP, SIZE, SIZE);
    }

    /** Reserve the pager before counting groups so adding the first overflow slot cannot cause an overlap. */
    public int rows() {
        return Math.max(1, (height - MARGIN - TOP - SIZE - GAP - PAGER_HEIGHT - GAP) / UPGRADE_HEIGHT);
    }

    public int pages() {
        return Math.max(1, (Math.max(upgradeSlots, 0) + rows() - 1) / rows());
    }

    public int clampPage(int page) {
        return Math.clamp(page, 0, pages() - 1);
    }

    public int row(int slot, int page) {
        int row = slot - clampPage(page) * rows();
        return slot < 0 || slot >= upgradeSlots || row < 0 || row >= rows() ? -1 : row;
    }

    private int rowY(int row) {
        return settings().bottom() + GAP + row * UPGRADE_HEIGHT;
    }

    public Rect slotCell(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X, rowY(row), SIZE, SIZE);
    }

    public Rect toggle(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X + (SIZE - SWITCH_WIDTH) / 2,
                rowY(row) + SIZE + GAP, SWITCH_WIDTH, SWITCH_HEIGHT);
    }

    public Rect launcher(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X, rowY(row) + SIZE + GAP + SWITCH_HEIGHT + GAP, SIZE, SIZE);
    }

    public Rect previous() {
        return pages() > 1 ? new Rect(X, height - MARGIN - PAGER_HEIGHT, SIZE, SIZE) : null;
    }

    public Rect next() {
        return pages() > 1 ? new Rect(X, height - MARGIN - SIZE, SIZE, SIZE) : null;
    }

    /** Full frame height, including the slot outlines; the wheel pages anywhere in this column. */
    public Rect dock() {
        return new Rect(X - 1, TOP, SIZE + 2, height - MARGIN - TOP);
    }

    public List<Rect> reserved() {
        return List.of(dock());
    }

    /** The independent action rail stays to the right of the full-height dock. */
    public Rect rail(int contentRight) {
        return PanelActionLayout.rail(width, height, EquipmentStorageLayout.GRID_Y, Math.max(contentRight, dock().right()));
    }
    /** The area an open upgrade tab may cover: inside the frame, left of the dock. */
    public Rect stage() {
        int top = EquipmentTab.FRAME_TOP + GAP;
        return new Rect(MARGIN, top, X - GAP - MARGIN, height - MARGIN - top);
    }

    /**
     * Where an open tab of {@code tabWidth} x {@code tabHeight} goes, scrolled {@code scroll} pixels down (clamped).
     *
     * @param clip     the visible part (the tab's attached edge included); only what lies inside it is drawn or reachable
     * @param tabX     the tab's x (its attached edge is drawn {@value #TAB_EDGE} pixels left of it)
     * @param tabY     the tab's y, above the clip by the scroll
     * @param scroll   the clamped scroll
     * @param maxScroll how far the tab can scroll (0 when it fits)
     */
    public record Viewport(Rect clip, int tabX, int tabY, int scroll, int maxScroll) {
        /** True when {@code cell} (an 18 x 18 slot frame) lies wholly inside the visible part. */
        public boolean shows(Rect cell) {
            return cell.x() >= clip.x() && cell.y() >= clip.y() && cell.right() <= clip.right() && cell.bottom() <= clip.bottom();
        }

        /** True when {@code cell} is at least partly under the visible part (so it cannot be reached). */
        public boolean covers(Rect cell) {
            return clip.intersects(cell);
        }
    }

    public Viewport viewport(int tabWidth, int tabHeight, int scroll) {
        Rect stage = stage();
        int maxScroll = Math.max(0, tabHeight - stage.height());
        int clamped = Math.clamp(scroll, 0, maxScroll);
        Rect clip = new Rect(stage.x(), stage.y(), Math.min(Math.max(tabWidth, 0) + TAB_EDGE, stage.width()),
                Math.min(Math.max(tabHeight, 0), stage.height()));
        return new Viewport(clip, stage.x() + TAB_EDGE, stage.y() - clamped, clamped, maxScroll);
    }
}
