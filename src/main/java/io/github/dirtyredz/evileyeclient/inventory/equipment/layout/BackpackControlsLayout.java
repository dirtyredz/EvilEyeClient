package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * Geometry of the Backpack tab's own controls, relative to a panel laid out by {@link EquipmentStorageLayout}. Pure.
 *
 * <ul>
 *   <li>The <b>dock</b> sits in the empty space right of the player inventory, inside the frame, whatever the backpack's
 *       size: the settings button on top (level with the gap above the inventory heading), then one row per upgrade
 *       slot level with the inventory rows: the slot's enable switch, the upgrade slot itself and the launcher of its
 *       upgrade tab. {@value #ROWS} rows show at a time; more upgrade slots page, with the page arrows in the hotbar row
 *       left of the trash button (the trash keeps its corner and clearance).</li>
 *   <li>The <b>rail</b> column keeps the right edge beside the storage grid and ends above the dock.</li>
 *   <li>The <b>viewport</b> is where an open upgrade tab shows: anchored top-left inside the frame, over the player model
 *       first and the storage grid when it is wider, never over the dock; a tab taller than the frame scrolls.</li>
 * </ul>
 */
public record BackpackControlsLayout(int width, int height, int upgradeSlots) {
    public static final int SIZE = 18;
    /** Upgrade rows on one dock page (the three inventory rows). */
    public static final int ROWS = 3;
    /** Left edge of the dock: four pixels right of the player inventory. */
    public static final int X = EquipmentStorageLayout.GRID_X + EquipmentStorageLayout.COLUMNS * EquipmentStorageLayout.SLOT + 4;
    public static final int SWITCH_WIDTH = 6;
    public static final int SWITCH_HEIGHT = 12;
    public static final int SLOT_X = X + SWITCH_WIDTH + 1;
    public static final int LAUNCHER_X = SLOT_X + SIZE + 2;
    public static final int PAGER_WIDTH = 14;
    /** Width of the attached-tab edge Sophisticated draws left of a tab. */
    public static final int TAB_EDGE = 3;
    private static final int GAP = 4;
    private static final int MARGIN = PanelActionLayout.MARGIN;

    /** The settings button, pinned above the upgrade rows. */
    public Rect settings() {
        return new Rect(X, height - 100, SIZE, SIZE);
    }

    public int pages() {
        return Math.max(1, (Math.max(upgradeSlots, 0) + ROWS - 1) / ROWS);
    }

    public int clampPage(int page) {
        return Math.clamp(page, 0, pages() - 1);
    }

    /** Dock row of upgrade slot {@code slot} on {@code page}, or -1 when it is on another page. */
    public int row(int slot, int page) {
        int row = slot - clampPage(page) * ROWS;
        return slot < 0 || slot >= upgradeSlots || row < 0 || row >= ROWS ? -1 : row;
    }

    private int rowY(int row) {
        return height - 82 + row * SIZE;
    }

    /** The cell of upgrade slot {@code slot} (its item draws one pixel in), or null off this page. */
    public Rect slotCell(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(SLOT_X, rowY(row), SIZE, SIZE);
    }

    /** The launcher of upgrade slot {@code slot}'s tab, or null off this page. */
    public Rect launcher(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(LAUNCHER_X, rowY(row), SIZE, SIZE);
    }

    /** The enable switch of upgrade slot {@code slot} (Sophisticated's 6 x 12 toggle), or null off this page. */
    public Rect toggle(int slot, int page) {
        int row = row(slot, page);
        return row < 0 ? null : new Rect(X, rowY(row) + (SIZE - SWITCH_HEIGHT) / 2, SWITCH_WIDTH, SWITCH_HEIGHT);
    }

    /** The previous-page arrow, or null when everything fits one page. */
    public Rect previous() {
        return pages() > 1 ? new Rect(X, height - MARGIN - SIZE, PAGER_WIDTH, SIZE) : null;
    }

    /** The next-page arrow, or null when everything fits one page. */
    public Rect next() {
        return pages() > 1 ? new Rect(X + PAGER_WIDTH + 2, height - MARGIN - SIZE, PAGER_WIDTH, SIZE) : null;
    }

    /** Settings and upgrade rows: the area the dock reserves (the wheel pages the dock anywhere inside it). */
    public Rect dock() {
        int top = settings().y();
        return new Rect(X, top, LAUNCHER_X + SIZE - X, rowY(ROWS) - top);
    }

    /** What the dock reserves inside the panel: {@link #dock()} and, with several pages, the arrows. */
    public List<Rect> reserved() {
        List<Rect> out = new ArrayList<>();
        out.add(dock());
        if (pages() > 1) {
            out.add(new Rect(X, previous().y(), next().right() - X, SIZE));
        }
        return out;
    }

    /**
     * The action rail's column on a panel whose content ends at {@code contentRight}: the right edge from the storage
     * grid's top down to above the dock; null when that leaves no room for a button (the rail then hides, never moving
     * outside the panel).
     */
    public Rect rail(int contentRight) {
        Rect column = PanelActionLayout.rail(width, height, EquipmentStorageLayout.GRID_Y, contentRight);
        if (column == null) {
            return null;
        }
        int bottom = settings().y() - GAP;
        return bottom - column.y() < SIZE ? null : new Rect(column.x(), column.y(), column.width(), bottom - column.y());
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
