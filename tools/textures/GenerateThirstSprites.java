// Generates smooth droplet sprites for Thirst Was Taken that match CozyUI+'s smooth hunger and heart icons
// (4x resolution, soft anti-aliased edges, near-black outline on empty containers, vertical colour gradient).
// All art is original: it is drawn procedurally by this program (CozyUI+ and Thirst art were only measured
// for size and palette, never copied).
//
// Output: <output root>/assets/thirst/textures/gui/thirst_icons.png      (100x36 = 25x9 at 4x)
//         <output root>/assets/thirst/textures/gui/appleskin_icons.png   (1024x1024 = 256x256 at 4x)
// Thirst and Evil Eye Client draw both with absolute UVs against a 25x9 / 256x256 texture size, so a 4x
// texture works unchanged.
//
// Usage: java GenerateThirstSprites.java <output root> [preview.png]
//   <output root> is the pack-owned override folder, e.g. evil-eye-pack/resourcepacks/evil-eye-cozy-overrides

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class GenerateThirstSprites {
    static final int K = 4;
    static final int SS = 8;

    // Palette (measured against CozyUI+: heart #EC6352 -> #DC4535 top to bottom, container #53504F at 50%).
    static final int[] WATER = {0x86D6F8, 0x52B3EE, 0x3B8EDB};
    static final int[] BLOOD = {0xF08070, 0xE4503F, 0xD33F2F};
    static final int[] QUENCH = {0xD6FAFF, 0x9BEBF6, 0x62D6EE};
    static final int BACKDROP = 0x53504F;
    static final int BACKDROP_ALPHA = 0x7F;

    /**
     * Teardrop silhouette: a circle of radius r centred at (cx, cy) plus the cone from the tip at tipY
     * tangent to it, so the sides run straight into the belly.
     */
    record Drop(double cx, double tipY, double cy, double r) {
        double sinAlpha() {
            return r / (cy - tipY);
        }

        boolean contains(double x, double y) {
            if (y < tipY || y > cy + r) {
                return false;
            }
            double dx = x - cx;
            double dy = y - cy;
            if (dx * dx + dy * dy <= r * r) {
                return true;
            }
            double sin = sinAlpha();
            double tan = sin / Math.sqrt(1 - sin * sin);
            double tangentY = cy - r * sin;
            return y <= tangentY && Math.abs(dx) <= (y - tipY) * tan;
        }

        /** The same drop pulled in by d pixels (outline thickness); the tip retreats to keep the cone angle. */
        Drop shrink(double d) {
            return new Drop(cx, tipY + d / sinAlpha(), cy, r - d);
        }
    }

    /** Icon cell droplet (36x36 frame; art kept to columns 4..31 so Thirst's 8px-stride frames never collide). */
    static final Drop ICON = new Drop(18, 1.0, 22, 12.5);
    /** Gem cell droplet (28x28). */
    static final Drop GEM = new Drop(14, 0.5, 16.2, 11.5);
    static final double ICON_OUTLINE = 2.2;
    static final double GEM_OUTLINE = 2.0;

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("usage: java GenerateThirstSprites.java <output root> [preview.png]");
            System.exit(2);
        }
        File root = new File(args[0]);
        BufferedImage icons = thirstIcons();
        BufferedImage sheet = appleskinSheet();
        save(root, "assets/thirst/textures/gui/thirst_icons.png", icons);
        save(root, "assets/thirst/textures/gui/appleskin_icons.png", sheet);
        if (args.length > 1) {
            BufferedImage small = Preview.render(icons, sheet);
            BufferedImage big = new BufferedImage(small.getWidth() * 2, small.getHeight() * 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = big.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(small, 0, 0, big.getWidth(), big.getHeight(), null);
            g.dispose();
            ImageIO.write(big, "png", new File(args[1]));
        }
    }

    static void save(File root, String rel, BufferedImage img) throws IOException {
        File out = new File(root, rel);
        out.getParentFile().mkdirs();
        ImageIO.write(img, "png", out);
        System.out.println("wrote " + out);
    }

    // ---- sheets -----------------------------------------------------------------------------------------

    /** Empty at u 0, half at u 8, full at u 16 (9x9 frames, 8px stride, so frames overlap by one pixel). */
    static BufferedImage thirstIcons() {
        BufferedImage img = new BufferedImage(25 * K, 9 * K, BufferedImage.TYPE_INT_ARGB);
        container(img, 0, 0, ICON, ICON_OUTLINE);
        fill(img, 8 * K, 0, ICON, ICON_OUTLINE, WATER, 0.5, true, false);
        fill(img, 16 * K, 0, ICON, ICON_OUTLINE, WATER, 1.0, true, false);
        return img;
    }

    /** Quenched frames y 0 (blue) and y 9 (red), exhaustion bar y 18, tooltip gems y 27 (blue) and y 34 (red). */
    static BufferedImage appleskinSheet() {
        BufferedImage img = new BufferedImage(256 * K, 256 * K, BufferedImage.TYPE_INT_ARGB);
        double[] fractions = {0.25, 0.5, 0.75, 1.0};
        for (int row = 0; row < 2; row++) {
            for (int f = 0; f < 4; f++) {
                fill(img, f * 9 * K, row * 9 * K, ICON, ICON_OUTLINE, row == 0 ? QUENCH : BLOOD, fractions[f], false, true);
            }
        }
        exhaustionBar(img, 0, 18 * K);
        for (int row = 0; row < 2; row++) {
            int[] palette = row == 0 ? WATER : BLOOD;
            for (int f = 0; f < 4; f++) {
                double fraction = fractions[f];
                gem(img, f * 7 * K, (27 + row * 7) * K, palette, fraction);
            }
            gem(img, 4 * 7 * K, (27 + row * 7) * K, palette, 0.0);
        }
        return img;
    }

    // ---- drawing ----------------------------------------------------------------------------------------

    /** Empty container: near-black outline, translucent grey backdrop with a soft inner shadow. */
    static void container(BufferedImage img, int ox, int oy, Drop outer, double outline) {
        Drop inner = outer.shrink(outline);
        Drop rim = outer.shrink(outline + 1.2);
        for (int y = 0; y < 9 * K; y++) {
            for (int x = 0; x < 9 * K; x++) {
                double ring = coverage(outer, x, y) - coverage(inner, x, y);
                double body = coverage(inner, x, y);
                double shadow = body - coverage(rim, x, y);
                int px = over(color(0x000000, ring), color(BACKDROP, body * BACKDROP_ALPHA / 255.0));
                px = over(px, color(0x2E2B2B, shadow * 0.2));
                put(img, ox + x, oy + y, px);
            }
        }
    }

    /**
     * Fill of a drop: gradient colour and a soft highlight, clipped to a fraction of its width (from the
     * left for bar icons, from the right for the quenched overlay, as CozyUI+ does). {@code highlight}
     * adds the glassy shine.
     */
    static void fill(BufferedImage img, int ox, int oy, Drop outer, double outline, int[] palette, double fraction,
                     boolean leftToRight, boolean highlight) {
        Drop inner = outer.shrink(outline);
        double left = inner.cx - inner.r;
        double right = inner.cx + inner.r;
        double cut = leftToRight ? left + (right - left) * fraction : right - (right - left) * fraction;
        for (int y = 0; y < 9 * K; y++) {
            for (int x = 0; x < 9 * K; x++) {
                double cov = clipped(inner, x, y, cut, leftToRight);
                if (cov <= 0) {
                    continue;
                }
                double t = (y + 0.5 - inner.tipY) / (inner.cy + inner.r - inner.tipY);
                int rgb = gradient(palette, t);
                int px = color(rgb, cov);
                double shine = highlight ? shine(inner, x, y) : 0;
                if (shine > 0) {
                    px = over(px, color(0xFFFFFF, shine * cov));
                }
                put(img, ox + x, oy + y, px);
            }
        }
    }

    /** Small soft highlight on the upper left of the belly. */
    static double shine(Drop d, int x, int y) {
        double ex = (x + 0.5 - (d.cx - d.r * 0.42)) / (d.r * 0.16);
        double ey = (y + 0.5 - (d.cy - d.r * 0.05)) / (d.r * 0.5);
        double dist = Math.sqrt(ex * ex + ey * ey);
        return dist >= 1 ? 0 : 0.5 * (1 - dist);
    }

    /** Tooltip gem: 7x7 droplet with outline, grey backdrop and the fraction filled from the right. */
    static void gem(BufferedImage img, int ox, int oy, int[] palette, double fraction) {
        Drop inner = GEM.shrink(GEM_OUTLINE);
        double left = inner.cx - inner.r;
        double right = inner.cx + inner.r;
        double cut = right - (right - left) * fraction;
        for (int y = 0; y < 7 * K; y++) {
            for (int x = 0; x < 7 * K; x++) {
                double ring = coverage(GEM, x, y) - coverage(inner, x, y);
                double body = coverage(inner, x, y);
                int px = over(color(0x000000, ring), color(BACKDROP, body * BACKDROP_ALPHA / 255.0));
                if (fraction > 0) {
                    double cov = clipped(inner, x, y, cut, false);
                    if (cov > 0) {
                        double t = (y + 0.5 - inner.tipY) / (inner.cy + inner.r - inner.tipY);
                        px = over(px, color(gradient(palette, t), cov));
                    }
                }
                put(img, ox + x, oy + y, px);
            }
        }
    }

    /** Dark rounded bar behind the thirst row (81x9 at 4x), matching CozyUI+'s exhaustion underlay. */
    static void exhaustionBar(BufferedImage img, int ox, int oy) {
        int w = 81 * K;
        int h = 9 * K;
        double radius = 3.5 * K;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double cov = 0;
                for (int sy = 0; sy < SS; sy++) {
                    for (int sx = 0; sx < SS; sx++) {
                        double px = x + (sx + 0.5) / SS;
                        double py = y + (sy + 0.5) / SS;
                        cov += roundedRect(px, py, w, h, radius) ? 1 : 0;
                    }
                }
                cov /= SS * SS;
                if (cov > 0) {
                    double t = (y + 0.5) / h;
                    int r = (int) Math.round(0x29 + (0x10 - 0x29) * t);
                    int g = (int) Math.round(0x26 + (0x0D - 0x26) * t);
                    int b = (int) Math.round(0x25 + (0x0C - 0x25) * t);
                    put(img, ox + x, oy + y, color(r << 16 | g << 8 | b, cov * 0xBF / 255.0));
                }
            }
        }
    }

    static boolean roundedRect(double x, double y, double w, double h, double r) {
        if (x < 0 || y < 0 || x > w || y > h) {
            return false;
        }
        double dx = Math.max(Math.max(r - x, x - (w - r)), 0);
        double dy = Math.max(Math.max(r - y, y - (h - r)), 0);
        return dx * dx + dy * dy <= r * r;
    }

    // ---- sampling and compositing ------------------------------------------------------------------------

    static double coverage(Drop d, int x, int y) {
        int hit = 0;
        for (int sy = 0; sy < SS; sy++) {
            for (int sx = 0; sx < SS; sx++) {
                if (d.contains(x + (sx + 0.5) / SS, y + (sy + 0.5) / SS)) {
                    hit++;
                }
            }
        }
        return hit / (double) (SS * SS);
    }

    /** Coverage of the drop on one side of a vertical cut line. */
    static double clipped(Drop d, int x, int y, double cut, boolean keepLeft) {
        int hit = 0;
        for (int sy = 0; sy < SS; sy++) {
            for (int sx = 0; sx < SS; sx++) {
                double px = x + (sx + 0.5) / SS;
                if ((keepLeft ? px <= cut : px >= cut) && d.contains(px, y + (sy + 0.5) / SS)) {
                    hit++;
                }
            }
        }
        return hit / (double) (SS * SS);
    }

    static int gradient(int[] stops, double t) {
        t = Math.max(0, Math.min(1, t));
        double scaled = t * (stops.length - 1);
        int i = Math.min((int) scaled, stops.length - 2);
        double f = scaled - i;
        int a = stops[i];
        int b = stops[i + 1];
        int r = (int) Math.round((a >> 16 & 255) * (1 - f) + (b >> 16 & 255) * f);
        int g = (int) Math.round((a >> 8 & 255) * (1 - f) + (b >> 8 & 255) * f);
        int bl = (int) Math.round((a & 255) * (1 - f) + (b & 255) * f);
        return r << 16 | g << 8 | bl;
    }

    static int color(int rgb, double alpha) {
        int a = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255);
        return a << 24 | (rgb & 0xFFFFFF);
    }

    /** Source-over of two non-premultiplied ARGB pixels. */
    static int over(int below, int above) {
        double aa = (above >>> 24) / 255.0;
        double ba = (below >>> 24) / 255.0;
        double oa = aa + ba * (1 - aa);
        if (oa <= 0) {
            return 0;
        }
        int rgb = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            double c = ((above >> shift & 255) * aa + (below >> shift & 255) * ba * (1 - aa)) / oa;
            rgb |= (int) Math.round(c) << shift;
        }
        return (int) Math.round(oa * 255) << 24 | rgb;
    }

    static void put(BufferedImage img, int x, int y, int argb) {
        img.setRGB(x, y, over(img.getRGB(x, y), argb));
    }

    // ---- preview ------------------------------------------------------------------------------------------

    /** Enlarged mock of the HUD bar and the tooltip line for the owner (not shipped). */
    static final class Preview {
        static BufferedImage render(BufferedImage icons, BufferedImage sheet) {
            int w = 1500;
            int h = 560;
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(new Color(0x3A4A3A));
            g.fillRect(0, 0, w, h);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 26));
            g.drawString("HUD bar: thirst row (full x6, half, empty x3) with quenched overlay on the first three", 20, 34);
            bar(g, icons, sheet, 20, 50);
            g.drawString("Tooltip line: [drop] +4 Thirst   [gem] +2 Quenched (the sheet gems, enlarged)", 20, 220);
            tooltip(g, sheet, 20, 240);
            g.drawString("Sheet cells: quenched overlay frames (top), exhaustion bar, gems (blue, red)", 20, 380);
            g.drawImage(sheet.getSubimage(0, 0, 81 * K, 41 * K), 20, 396, null);
            g.dispose();
            return out;
        }

        static void bar(Graphics2D g, BufferedImage icons, BufferedImage sheet, int x, int y) {
            g.drawImage(sheet.getSubimage(0, 18 * K, 81 * K, 9 * K), x, y, null);
            for (int i = 0; i < 10; i++) {
                int dx = x + i * 8 * K;
                g.drawImage(icons.getSubimage(0, 0, 9 * K, 9 * K), dx, y, null);
                if (i < 6) {
                    g.drawImage(icons.getSubimage(16 * K, 0, 9 * K, 9 * K), dx, y, null);
                } else if (i == 6) {
                    g.drawImage(icons.getSubimage(8 * K, 0, 9 * K, 9 * K), dx, y, null);
                }
                if (i < 3) {
                    g.drawImage(sheet.getSubimage(3 * 9 * K, 0, 9 * K, 9 * K), dx, y, null);
                }
            }
        }

        static void tooltip(Graphics2D g, BufferedImage sheet, int x, int y) {
            g.setColor(new Color(0x100010));
            g.fillRect(x - 8, y - 8, 520, 8 * K + 16 + 6 * K);
            g.drawImage(sheet.getSubimage(3 * 7 * K, 27 * K, 7 * K, 7 * K), x, y, null);
            g.setFont(new Font("SansSerif", Font.PLAIN, 30));
            g.setColor(new Color(0xAAAAAA));
            g.drawString("+4 Thirst", x + 7 * K + 8, y + 24);
            g.drawImage(sheet.getSubimage(3 * 7 * K, 27 * K, 7 * K, 7 * K), x + 260, y, null);
            g.drawString("+2 Quenched", x + 260 + 7 * K + 8, y + 24);
        }
    }
}
