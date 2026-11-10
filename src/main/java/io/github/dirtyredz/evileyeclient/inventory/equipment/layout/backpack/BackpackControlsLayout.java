package io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import java.util.List;

/**
 * Pure full-height Backpack dock geometry; widgets, slots, painting and input share these rectangles. The dock is every
 * upgrade installation slot of the page as one contiguous 18 px column (the same pitch as the storage grid, empty slots
 * included), starting at y 50 (below the frame top and the old button row). The settings button is not in the column: it sits left of the storage grid,
 * level with the grid's top. Each slot's enable switch and tab launcher are a 6 px strip attached to the
 * slot's right edge, on the slot's own row (the switch on top, the launcher below it), so a row never grows taller than
 * its slot. The page arrows sit at the bottom, and only when the slots overflow one page.
 */
public record BackpackControlsLayout(int width, int height, int upgradeSlots) {
    public static final int SIZE = 18;
    /**
     * The slot column's x. The column's outline starts one pixel left of it, {@value #SCROLLBAR_GAP} pixels clear of the
     * storage scrollbar (ends at 284); the strip ends {@value #STRIP_RIGHT} pixels right of it, early enough that the
     * action rail (x 317, {@link PanelActionLayout#RIGHT_MARGIN} from the frame) keeps its own gap.
     */
    public static final int X = 289;
    /** Clear pixels between the storage scrollbar and the slot column's outline. */
    public static final int SCROLLBAR_GAP = 4;
    public static final int SWITCH_WIDTH = 6;
    public static final int SWITCH_HEIGHT = 12;
    public static final int TAB_EDGE = 3;
    /** From {@link #X}: the right end of the switch and launcher strip. */
    public static final int STRIP_RIGHT = SIZE + SWITCH_WIDTH;
    private static final int GAP = 4;
    private static final int MARGIN = PanelActionLayout.MARGIN;
    private static final int TOP = EquipmentTab.FRAME_TOP + GAP;
    /** Where the slot column starts: unchanged since 0.15.6 (it used to sit under the settings button). */
    private static final int SLOTS_TOP = TOP + SIZE + GAP;
    /** The upgrade tab stage's right edge: unchanged by the dock's x. */
    private static final int STAGE_RIGHT = 282;
    private static final int PAGER_HEIGHT = SIZE * 2 + GAP;

    /** The settings button: left of the storage grid, its top level with the grid's top. */
    public Rect settings() {
        return new Rect(EquipmentStorageLayout.GRID_X - GAP - SIZE, EquipmentStorageLayout.GRID_Y, SIZE, SIZE);
    }

    private int slotsTop() {
        return SLOTS_TOP;
    }

    /**
     * Slots per page. When every slot fits one page the pager is not reserved; otherwise the pager is reserved before
     * counting rows so adding the first overflow slot cannot cause an overlap.
     */
    public int rows() {
        int room = height - MARGIN - slotsTop();
        int all = Math.max(1, room / SIZE);
        return upgradeSlots <= all ? all : Math.max(1, (room - PAGER_HEIGHT - GAP) / SIZE);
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
        return slotsTop() + row * SIZE;
    }

    /** How many slots {@code page} shows. */
    public int visibleSlots(int page) {
        return Math.clamp(upgradeSlots - clampPage(page) * rows(), 0, rows());
    }

    public Rect slotCell(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X, rowY(row), SIZE, SIZE);
    }

    /** Bounds of the page's contiguous slot block (null when the page shows none): one cell wide, {@link #SIZE} per slot. */
    public Rect slotBlock(int page) {
        int count = visibleSlots(page);
        return count == 0 ? null : new Rect(X, slotsTop(), SIZE, count * SIZE);
    }

    /** The slot's enable switch: a small tab on the slot's right edge, top of its row. */
    public Rect toggle(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X + SIZE, rowY(row), SWITCH_WIDTH, SWITCH_HEIGHT);
    }

    /** The slot's upgrade-tab launcher: the rest of the strip below its switch. */
    public Rect launcher(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X + SIZE, rowY(row) + SWITCH_HEIGHT, SWITCH_WIDTH, SIZE - SWITCH_HEIGHT);
    }

    public Rect previous() {
        return pages() > 1 ? new Rect(X, height - MARGIN - PAGER_HEIGHT, SIZE, SIZE) : null;
    }

    public Rect next() {
        return pages() > 1 ? new Rect(X, height - MARGIN - SIZE, SIZE, SIZE) : null;
    }

    /** The slot column's full height, including the slot outlines and the strip; the wheel pages anywhere in it. */
    public Rect dock() {
        return new Rect(X - 1, SLOTS_TOP, STRIP_RIGHT + 1, height - MARGIN - SLOTS_TOP);
    }

    public List<Rect> reserved() {
        return List.of(dock(), settings());
    }

    /** The independent action rail stays to the right of the full-height dock. */
    public Rect rail(int contentRight) {
        return PanelActionLayout.rail(width, height, EquipmentStorageLayout.GRID_Y, Math.max(contentRight, dock().right()));
    }
    /** The area an open upgrade tab may cover: inside the frame, left of the dock. */
    public Rect stage() {
        int top = EquipmentTab.FRAME_TOP + GAP;
        return new Rect(MARGIN, top, STAGE_RIGHT - MARGIN, height - MARGIN - top);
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
