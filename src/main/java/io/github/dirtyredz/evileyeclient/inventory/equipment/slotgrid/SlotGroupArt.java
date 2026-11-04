package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup.Corner;

import java.util.ArrayList;
import java.util.List;

/**
 * Where each piece of a {@link SlotGroup} comes from in the inventory texture (256x256 logical UVs; CozyUI's
 * 1024px file is the same layout at 4x). Pure: it returns {@link Blit} lists that {@link SlotGroupPainter} draws.
 *
 * <p>CozyUI's inventory background, in logical pixels: the 9x3 grid's outline is x 6..169, y 82..136 with a
 * rounded arc of about three pixels; its cells start at (7,83), are 18 wide, 17 tall plus a one pixel darker
 * separator row, and alternate light/dark by column and row. Row 0 and column 0 carry the arc, so cells are
 * sampled from the interior row 1, where column 0 is dark and column 1 light. The art is opaque (the panel
 * colour surrounds the outline), so anything with a transparent surround is painted from a {@link PixelMask}.
 */
public final class SlotGroupArt {
    private static final int[] LIGHT_CELL = {25, 101};
    private static final int[] DARK_CELL = {7, 101};
    private static final int[] EDGE_TOP = {20, 82};
    private static final int[] EDGE_BOTTOM = {20, 136};
    /** A 1x34 run of the straight left/right outline (it is a vertical gradient), stretched to the edge length. */
    private static final int[] EDGE_LEFT = {6, 90};
    private static final int[] EDGE_RIGHT = {169, 90};
    private static final int EDGE_RUN = 34;
    /** The crafting arrow in the inventory art: logical x 137..148, y 31..40, silhouette only. */
    private static final int[] ARROW = {137, 31};
    static final PixelMask ARROW_MASK = new PixelMask(
            ".......#....",
            ".......##...",
            ".......###..",
            "###########.",
            "############",
            "############",
            "###########.",
            ".......###..",
            ".......##...",
            "............");
    /** Outline corner arcs at their source positions: top-left (6,82), top-right (166,82), bottom-left (6,133), bottom-right (166,133). */
    private static final PixelMask ARC_TOP_LEFT = new PixelMask("..##", ".#..", "#...", "#...");
    private static final PixelMask ARC_TOP_RIGHT = new PixelMask("##..", "..#.", "...#", "...#");
    private static final PixelMask ARC_BOTTOM_LEFT = new PixelMask("#...", "#...", ".#..", "..##");
    private static final PixelMask ARC_BOTTOM_RIGHT = new PixelMask("...#", "..##", ".##.", "##..");

    private SlotGroupArt() {
    }

    /** One cell: a flat square of the interior cell art, with the separator row except in the group's last row. */
    public static Blit cell(SlotGroup group, int column, int row) {
        Rect r = group.cell(column, row);
        int[] uv = group.light(column, row) ? LIGHT_CELL : DARK_CELL;
        return Blit.copy(r.x(), r.y(), r.width(), r.height(), uv[0], uv[1]);
    }

    public static List<Blit> cells(SlotGroup group) {
        List<Blit> out = new ArrayList<>();
        for (int row = 0; row < group.rows(); row++) {
            for (int column = 0; column < group.columns(); column++) {
                out.add(cell(group, column, row));
            }
        }
        return out;
    }

    /** The outline: straight edges plus the rounded arcs, which paint only their curve (outside stays clear). */
    public static List<Blit> outline(SlotGroup group) {
        List<Blit> out = new ArrayList<>();
        stretched(out, group.top(), EDGE_TOP, 1, 1);
        stretched(out, group.bottom(), EDGE_BOTTOM, 1, 1);
        stretched(out, group.left(), EDGE_LEFT, 1, EDGE_RUN);
        stretched(out, group.right(), EDGE_RIGHT, 1, EDGE_RUN);
        for (Corner c : Corner.values()) {
            Rect r = group.corner(c);
            out.addAll(arc(c).blits(r.x(), r.y(), arcU(c), arcV(c)));
        }
        return out;
    }

    /** The crafting arrow between the grid and {@code resultCell}: just the arrow, no background. */
    public static List<Blit> arrow(Rect resultCell) {
        Rect r = SlotGroup.craftingArrow(resultCell);
        return ARROW_MASK.blits(r.x(), r.y(), ARROW[0], ARROW[1]);
    }

    /** Source top-left of {@code corner}'s arc in the texture. */
    public static int[] arcOrigin(Corner corner) {
        return new int[]{arcU(corner), arcV(corner)};
    }

    private static PixelMask arc(Corner c) {
        return switch (c) {
            case TOP_LEFT -> ARC_TOP_LEFT;
            case TOP_RIGHT -> ARC_TOP_RIGHT;
            case BOTTOM_LEFT -> ARC_BOTTOM_LEFT;
            case BOTTOM_RIGHT -> ARC_BOTTOM_RIGHT;
        };
    }

    private static int arcU(Corner c) {
        return c == Corner.TOP_LEFT || c == Corner.BOTTOM_LEFT ? 6 : 166;
    }

    private static int arcV(Corner c) {
        return c == Corner.TOP_LEFT || c == Corner.TOP_RIGHT ? 82 : 133;
    }

    private static void stretched(List<Blit> out, Rect r, int[] uv, int uw, int vh) {
        if (r.width() > 0 && r.height() > 0) {
            out.add(new Blit(r.x(), r.y(), r.width(), r.height(), uv[0], uv[1], uw, vh));
        }
    }
}
