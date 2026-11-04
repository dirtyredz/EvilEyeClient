package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentGridLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup.Corner;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Offline preview, not a test and not shipped: composites the exact blit list the painter would issue from a
 * real inventory.png onto a flat panel colour and writes a PNG at 4x logical size.
 *
 * <p>Usage: {@code java -cp build/classes/java/main:build/classes/java/test ...SlotGroupPreview <inventory.png>
 * <out.png> [current|legacy]}. {@code legacy} reproduces Client 0.10.2's sampling to show its defects.
 */
public final class SlotGroupPreview {
    private static final int SCALE = 4;
    private static final int PANEL = 0xff2b2b2b;

    public static void main(String[] args) throws Exception {
        BufferedImage tex = ImageIO.read(new File(args[0]));
        boolean legacy = args.length > 2 && args[2].equals("legacy");
        EquipmentGridLayout layout = EquipmentGridLayout.of(640, 360, 20);
        BufferedImage out = new BufferedImage(layout.width() * SCALE, layout.height() * SCALE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < out.getHeight(); y++) {
            for (int x = 0; x < out.getWidth(); x++) {
                out.setRGB(x, y, PANEL);
            }
        }
        List<SlotGroup> groups = SlotGroups.fixed(layout, EquipmentTab.EQUIPMENT);
        List<Blit> blits = new ArrayList<>();
        for (SlotGroup g : groups) {
            blits.addAll(legacy ? legacyCells(g) : SlotGroupArt.cells(g));
        }
        Rect result = layout.fixed(0, EquipmentTab.EQUIPMENT);
        blits.addAll(legacy ? legacyArrow(result) : SlotGroupArt.arrow(result));
        for (SlotGroup g : groups) {
            blits.addAll(legacy ? legacyOutline(g) : SlotGroupArt.outline(g));
        }
        int scale = tex.getWidth() / 256;
        for (Blit b : blits) {
            draw(out, tex, scale, b);
        }
        ImageIO.write(out, "png", new File(args[1]));
        System.out.println("wrote " + args[1] + " with " + blits.size() + " blits");
    }

    /** Nearest-neighbour blit; the output is SCALE px per logical pixel, the texture {@code scale} texels. */
    private static void draw(BufferedImage out, BufferedImage tex, int scale, Blit b) {
        for (int dy = 0; dy < b.h() * SCALE; dy++) {
            for (int dx = 0; dx < b.w() * SCALE; dx++) {
                int tx = (int) ((b.u() + (dx + 0.5) / SCALE * b.uw() / b.w()) * scale);
                int ty = (int) ((b.v() + (dy + 0.5) / SCALE * b.vh() / b.h()) * scale);
                int px = b.x() * SCALE + dx;
                int py = b.y() * SCALE + dy;
                if (px >= 0 && py >= 0 && px < out.getWidth() && py < out.getHeight()) {
                    out.setRGB(px, py, tex.getRGB(tx, ty));
                }
            }
        }
    }

    // --- Client 0.10.2's blit list, reproduced for comparison -------------------------------------------------
    private static List<Blit> legacyCells(SlotGroup g) {
        List<Blit> out = new ArrayList<>();
        for (int row = 0; row < g.rows(); row++) {
            for (int col = 0; col < g.columns(); col++) {
                int[] uv = g.light(col, row) ? new int[]{7, 83} : new int[]{25, 83};
                out.add(Blit.copy(g.x() + col * 18, g.y() + row * 18, 18, 18, uv[0], uv[1]));
            }
        }
        return out;
    }

    private static List<Blit> legacyArrow(Rect result) {
        Rect r = SlotGroup.craftingArrow(result);
        return List.of(Blit.copy(r.x(), r.y(), 12, 10, 137, 31));
    }

    private static List<Blit> legacyOutline(SlotGroup g) {
        List<Blit> out = new ArrayList<>();
        Rect b = g.border();
        for (Corner c : Corner.values()) {
            boolean left = c == Corner.TOP_LEFT || c == Corner.BOTTOM_LEFT;
            boolean top = c == Corner.TOP_LEFT || c == Corner.TOP_RIGHT;
            boolean light = ((left ? 0 : g.columns() - 1) + (top ? 0 : g.rows() - 1) + g.phase()) % 2 == 0;
            int u = left ? 6 : 169 + 1 - 5;
            int v = top ? (light ? 82 : 140) : (light ? 136 : 158) + 1 - 5;
            out.add(Blit.copy(left ? b.x() : b.right() - 5, top ? b.y() : b.bottom() - 5, 5, 5, u, v));
        }
        out.add(new Blit(b.x() + 5, b.y(), b.width() - 10, 1, 20, 82, 1, 1));
        out.add(new Blit(b.x() + 5, b.bottom() - 1, b.width() - 10, 1, 20, 136, 1, 1));
        out.add(new Blit(b.x(), b.y() + 5, 1, b.height() - 10, 6, 90, 1, 1));
        out.add(new Blit(b.right() - 1, b.y() + 5, 1, b.height() - 10, 169, 90, 1, 1));
        return out;
    }
}
