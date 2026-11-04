package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup.Corner;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws {@link SlotGroup}s from the active theme's {@code container/inventory.png}, using 256x256 logical UVs so
 * higher-resolution replacements (CozyUI's is 1024) work. The sampled regions are the inventory's own slot grid:
 * a light and a dark cell, the four corners of the 9x3 grid (light cells) and of the hotbar (dark cells), and one
 * pixel of each straight edge. A vanilla texture yields vanilla slots (an invisible panel-coloured outline plus the
 * bottom bevel line), so the fallback needs no separate path.
 */
public final class SlotGroupPainter {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
    private static final int TEX = 256;
    /** Row 0 of the inventory grid; columns alternate light, dark. */
    private static final int[] LIGHT_CELL = {7, 83};
    private static final int[] DARK_CELL = {25, 83};
    /** Outer outline of the 9x3 grid: x 6..169, y 82..136; of the hotbar: y 140..158. */
    private static final int LEFT = 6;
    private static final int RIGHT = 169;
    private static final int GRID_TOP = 82;
    private static final int GRID_BOTTOM = 136;
    private static final int HOTBAR_TOP = 140;
    private static final int HOTBAR_BOTTOM = 158;
    /** The crafting arrow in the inventory art: logical x 137..148, y 31..40. */
    private static final int[] ARROW = {137, 31};
    private static final int[] EDGE_TOP = {20, GRID_TOP};
    private static final int[] EDGE_BOTTOM = {20, GRID_BOTTOM};
    private static final int[] EDGE_LEFT = {LEFT, 90};
    private static final int[] EDGE_RIGHT = {RIGHT, 90};

    private SlotGroupPainter() {
    }

    /** One 18x18 cell of {@code group} at panel offset ({@code left},{@code top}). */
    public static void cell(GuiGraphics g, int left, int top, SlotGroup group, int column, int row) {
        Rect r = group.cell(column, row);
        int[] uv = group.light(column, row) ? LIGHT_CELL : DARK_CELL;
        g.blit(TEXTURE, left + r.x(), top + r.y(), uv[0], uv[1], SlotGroup.CELL, SlotGroup.CELL, TEX, TEX);
    }

    /** All cells of {@code group}. */
    public static void cells(GuiGraphics g, int left, int top, SlotGroup group) {
        for (int row = 0; row < group.rows(); row++) {
            for (int column = 0; column < group.columns(); column++) {
                cell(g, left, top, group, column, row);
            }
        }
    }

    /** The crafting arrow between the grid and the result slot, themed like the cells. */
    public static void arrow(GuiGraphics g, int left, int top, Rect resultCell) {
        Rect r = SlotGroup.craftingArrow(resultCell);
        g.blit(TEXTURE, left + r.x(), top + r.y(), ARROW[0], ARROW[1], r.width(), r.height(), TEX, TEX);
    }

    /** The rounded outline; draw after the cells (and any overlay) so it clips the corner cells. */
    public static void outline(GuiGraphics g, int left, int top, SlotGroup group) {
        for (Corner c : Corner.values()) {
            Rect r = group.corner(c);
            int[] uv = cornerUv(c, group.lightCorner(c));
            g.blit(TEXTURE, left + r.x(), top + r.y(), uv[0], uv[1], r.width(), r.height(), TEX, TEX);
        }
        edge(g, left, top, group.top(), EDGE_TOP);
        edge(g, left, top, group.bottom(), EDGE_BOTTOM);
        edge(g, left, top, group.left(), EDGE_LEFT);
        edge(g, left, top, group.right(), EDGE_RIGHT);
    }

    /** Source UV of {@code corner}: the 9x3 grid's (light cells) or the hotbar's (dark cells). */
    public static int[] cornerUv(Corner corner, boolean light) {
        boolean leftSide = corner == Corner.TOP_LEFT || corner == Corner.BOTTOM_LEFT;
        boolean topSide = corner == Corner.TOP_LEFT || corner == Corner.TOP_RIGHT;
        int top = light ? GRID_TOP : HOTBAR_TOP;
        int bottom = light ? GRID_BOTTOM : HOTBAR_BOTTOM;
        return new int[]{leftSide ? LEFT : RIGHT + 1 - SlotGroup.CORNER,
                topSide ? top : bottom + 1 - SlotGroup.CORNER};
    }

    private static void edge(GuiGraphics g, int left, int top, Rect r, int[] uv) {
        if (r.width() > 0 && r.height() > 0) {
            g.blit(TEXTURE, left + r.x(), top + r.y(), r.width(), r.height(), uv[0], uv[1], 1, 1, TEX, TEX);
        }
    }
}
