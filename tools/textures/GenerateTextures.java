// Generates the Evil Eye Client textures. All art is original: it is drawn pixel by pixel by this
// program (no existing mod or resource-pack texture was opened or copied). Re-run to regenerate.
//
// Usage: java GenerateTextures.java <resources root>   (e.g. .../src/main/resources)

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;

public class GenerateTextures {
    static final int WHITE = 0xFFFFFFFF;

    // 9x9 hunger shank silhouette: meat bulb top-left, bone end bottom-right.
    static final String[] SHANK = {
        "..XXXX...",
        ".XXXXXX..",
        ".XXXXXX..",
        ".XXXXXX..",
        "..XXXXX..",
        "...XXX...",
        "....XXX..",
        ".....XXX.",
        "......XX.",
    };

    // 7x7 gem used by the tooltip icons.
    static final String[] GEM = {
        "..XXX..",
        ".XXXXX.",
        "XXXXXXX",
        "XXXXXXX",
        "XXXXXXX",
        ".XXXXX.",
        "..XXX..",
    };

    // 16x16 sidebar trash can: '#' outline, L light, M mid, D dark.
    static final String[] TRASH_CAN = {
        "......####......",
        "......#LL#......",
        "..############..",
        "..#LLLLLLLLLL#..",
        "..#MMMMMMMMMM#..",
        "...##########...",
        "...#LMDMMDMD#...",
        "...#LMDMMDMD#...",
        "...#LMDMMDMD#...",
        "...#LMDMMDMD#...",
        "...#LMDMMDMD#...",
        "...#LMDMMDMD#...",
        "...#LMDMMDMD#...",
        "....#LMDMMD#....",
        "....########....",
        "................",
    };

    // Classic 3x5 digits, rows top to bottom.
    static final String[][] DIGITS = {
        {"111", "101", "101", "101", "111"},
        {"010", "110", "010", "010", "111"},
        {"111", "001", "111", "100", "111"},
        {"111", "001", "111", "001", "111"},
        {"101", "101", "111", "001", "001"},
        {"111", "100", "111", "001", "111"},
        {"111", "100", "111", "101", "111"},
        {"111", "001", "001", "010", "010"},
        {"111", "101", "111", "101", "111"},
        {"111", "101", "111", "001", "111"},
    };

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("usage: GenerateTextures <resources root>");
            System.exit(2);
        }
        File root = new File(args[0]);
        List<File> written = new ArrayList<>();
        written.add(save(root, "assets/evileye_client/textures/gui/logo.png", logo()));
        written.add(save(root, "assets/evileye_client/textures/gui/effect_widgets.png", effectWidgets()));
        written.add(save(root, "assets/evileye_client/textures/gui/tiny_numbers.png", tinyNumbers()));
        written.add(save(root, "assets/appleskin/textures/icons.png", appleskinIcons()));
        written.add(save(root, "assets/appleskin/textures/gui/sprites/tooltip_hunger_outline.png", hungerOutline()));
        written.add(save(root, "assets/evileye_client/textures/gui/sidebar/trash_can.png", trashCan()));
        for (File f : written) {
            BufferedImage img = ImageIO.read(f);
            System.out.println("verified " + img.getWidth() + "x" + img.getHeight() + "  " + f.getPath());
        }
    }

    static File save(File root, String rel, BufferedImage img) throws IOException {
        File out = new File(root, rel);
        out.getParentFile().mkdirs();
        ImageIO.write(img, "png", out);
        System.out.println("wrote " + out.getPath());
        return out;
    }

    static BufferedImage logo() {
        BufferedImage img = blank(16,16);
        for (int y=0;y<16;y++) for (int x=0;x<16;x++) {
            double dx=(x-7.5)/7.5, dy=(y-7.5)/4.5;
            if (Math.abs(dx)+dy*dy <= 1) {
                int color=0xffb1eee1;
                if ((x-7.5)*(x-7.5)+(y-7.5)*(y-7.5)<12) color=0xffae394c;
                if (Math.abs(x-7.5)<1.5 && Math.abs(y-7.5)<3.5) color=0xff141920;
                img.setRGB(x,y,color);
            }
        }
        img.setRGB(6,6,0xfff5ffff);
        return img;
    }

    static BufferedImage blank(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    static int argb(int a, int rgb) {
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    static void rect(BufferedImage img, int x, int y, int w, int h, int c) {
        for (int j = y; j < y + h; j++) for (int i = x; i < x + w; i++) img.setRGB(i, j, c);
    }

    /** One-pixel rectangular ring inset by {@code inset} from the box. */
    static void ring(BufferedImage img, int x, int y, int w, int h, int inset, int c) {
        int rx = x + inset, ry = y + inset, rw = w - 2 * inset, rh = h - 2 * inset;
        for (int i = rx; i < rx + rw; i++) { img.setRGB(i, ry, c); img.setRGB(i, ry + rh - 1, c); }
        for (int j = ry; j < ry + rh; j++) { img.setRGB(rx, j, c); img.setRGB(rx + rw - 1, j, c); }
    }

    // ---- 1. effect widgets -------------------------------------------------------------

    static BufferedImage effectWidgets() {
        BufferedImage img = blank(256, 256);
        int[] borders = {0, 0x5BC8E8, 0x4A6BE0, 0xD04545}; // normal, ambient, beneficial, harmful
        for (int v = 0; v < 4; v++) {
            panel(img, 0, v * 24, 29, 24, v == 0 ? -1 : borders[v]);
            panel(img, 32, v * 24, 24, 24, v == 0 ? -1 : borders[v]);
        }
        return img;
    }

    /** Vanilla-inventory-style panel: outline, light top-left bevel, dark bottom-right bevel, grey face. */
    static void panel(BufferedImage img, int x, int y, int w, int h, int innerBorder) {
        int outline = argb(153, 0x000000);   // black at ~0.6 alpha
        int light = argb(217, 0xFFFFFF);
        int shadow = argb(217, 0x555555);
        int face = argb(217, 0x8B8B8B);      // ~0.85 alpha
        rect(img, x + 1, y + 1, w - 2, h - 2, face);
        ring(img, x, y, w, h, 0, outline);
        for (int i = x + 1; i < x + w - 1; i++) { img.setRGB(i, y + 1, light); img.setRGB(i, y + h - 2, shadow); }
        for (int j = y + 1; j < y + h - 1; j++) { img.setRGB(x + 1, j, light); img.setRGB(x + w - 2, j, shadow); }
        img.setRGB(x + w - 2, y + 1, face);  // bevel corner pixels where the two bevels meet
        img.setRGB(x + 1, y + h - 2, face);
        if (innerBorder >= 0) ring(img, x, y, w, h, 2, argb(255, innerBorder));
    }

    // ---- 2. tiny numbers ---------------------------------------------------------------

    static BufferedImage tinyNumbers() {
        BufferedImage img = blank(64, 8);
        for (int d = 0; d < 10; d++)
            for (int row = 0; row < 5; row++)
                for (int col = 0; col < 3; col++)
                    if (DIGITS[d][row].charAt(col) == '1') img.setRGB(4 * d + col, row, WHITE);
        return img;
    }

    // ---- 3. appleskin icons ------------------------------------------------------------

    static BufferedImage appleskinIcons() {
        BufferedImage img = blank(256, 256);
        double[] fractions = {0.25, 0.5, 0.75, 1.0};
        for (int i = 0; i < 4; i++) saturationOverlay(img, 9 * i, 0, fractions[i]);
        exhaustionBar(img, 0, 18);
        for (int i = 0; i < 4; i++) {
            tooltipGem(img, 7 * i, 27, fractions[i], 0xF2C94C, 0xB8860B);
            tooltipGem(img, 7 * i, 34, fractions[i], 0x8E6C9E, 0x5A4466);
        }
        tooltipGem(img, 28, 27, 0, 0xF2C94C, 0xB8860B);
        tooltipGem(img, 28, 34, 0, 0x8E6C9E, 0x5A4466);
        return img;
    }

    static boolean inMask(String[] m, int x, int y) {
        return y >= 0 && y < m.length && x >= 0 && x < m[y].length() && m[y].charAt(x) == 'X';
    }

    static boolean touchesOutside(String[] m, int x, int y) {
        return !inMask(m, x + 1, y) || !inMask(m, x - 1, y) || !inMask(m, x, y + 1) || !inMask(m, x, y - 1);
    }

    /** Gold rim around the shank silhouette, filled from bottom-right towards top-left. */
    static void saturationOverlay(BufferedImage img, int ox, int oy, double fraction) {
        List<int[]> rim = new ArrayList<>();   // inside pixels on the silhouette edge
        List<int[]> glow = new ArrayList<>();  // outside pixels hugging the silhouette
        for (int y = 0; y < 9; y++)
            for (int x = 0; x < 9; x++) {
                if (inMask(SHANK, x, y)) {
                    if (touchesOutside(SHANK, x, y)) rim.add(new int[] {x, y});
                } else if (inMask(SHANK, x + 1, y) || inMask(SHANK, x - 1, y)
                        || inMask(SHANK, x, y + 1) || inMask(SHANK, x, y - 1)) {
                    glow.add(new int[] {x, y});
                }
            }
        paintFraction(img, ox, oy, rim, fraction, argb(255, 0xF2C94C));
        paintFraction(img, ox, oy, glow, fraction, argb(200, 0xB8860B));
    }

    static void paintFraction(BufferedImage img, int ox, int oy, List<int[]> px, double fraction, int c) {
        px.sort(Comparator.<int[]>comparingInt(p -> -(p[0] + p[1])).thenComparingInt(p -> -p[1]));
        int n = (int) Math.round(px.size() * fraction);
        for (int i = 0; i < n; i++) img.setRGB(ox + px.get(i)[0], oy + px.get(i)[1], c);
    }

    /** 81x9 soft white-grey bar with a lighter top edge and a darker bottom edge. */
    static void exhaustionBar(BufferedImage img, int ox, int oy) {
        rect(img, ox, oy, 81, 9, argb(140, 0xFFFFFF));   // ~0.55 alpha
        rect(img, ox, oy, 81, 1, argb(255, 0xCFCFCF));
        rect(img, ox, oy + 8, 81, 1, argb(255, 0x9A9A9A));
    }

    /** 7x7 gem: dark outline always, bright fill rising from the bottom by fraction. */
    static void tooltipGem(BufferedImage img, int ox, int oy, double fraction, int fill, int edge) {
        List<int[]> interior = new ArrayList<>();
        for (int y = 0; y < 7; y++)
            for (int x = 0; x < 7; x++) {
                if (!inMask(GEM, x, y)) continue;
                if (touchesOutside(GEM, x, y)) img.setRGB(ox + x, oy + y, argb(255, edge));
                else interior.add(new int[] {x, y});
            }
        interior.sort(Comparator.<int[]>comparingInt(p -> -p[1]).thenComparingInt(p -> p[0]));
        int n = (int) Math.round(interior.size() * fraction);
        for (int i = 0; i < n; i++) img.setRGB(ox + interior.get(i)[0], oy + interior.get(i)[1], argb(255, fill));
        // Brighten the outline once any fill is present so partial gems read as "lit".
        if (n > 0)
            for (int y = 0; y < 7; y++)
                for (int x = 0; x < 7; x++)
                    if (inMask(GEM, x, y) && touchesOutside(GEM, x, y)) img.setRGB(ox + x, oy + y, argb(255, edge));
    }

    // ---- 4. tooltip hunger outline -----------------------------------------------------

    static BufferedImage hungerOutline() {
        BufferedImage img = blank(9, 9);
        for (int y = 0; y < 9; y++)
            for (int x = 0; x < 9; x++)
                if (inMask(SHANK, x, y) && touchesOutside(SHANK, x, y)) img.setRGB(x, y, WHITE);
        return img;
    }

    // ---- 5. sidebar trash can ----------------------------------------------------------

    static BufferedImage trashCan() {
        BufferedImage img = blank(16, 16);
        for (int y = 0; y < 16; y++)
            for (int x = 0; x < 16; x++) {
                int c = switch (TRASH_CAN[y].charAt(x)) {
                    case '#' -> argb(255, 0x2B2B2B);
                    case 'L' -> argb(255, 0xC6C6C6);
                    case 'M' -> argb(255, 0x8B8B8B);
                    case 'D' -> argb(255, 0x5E5E5E);
                    default -> 0;
                };
                if (c != 0) img.setRGB(x, y, c);
            }
        return img;
    }
}
