package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import java.util.ArrayList;
import java.util.List;

/**
 * A hand-drawn silhouette ({@code #} = painted, anything else = skipped) over a texture region. CozyUI's art is
 * opaque, so rounded corners and the crafting arrow sit on panel-coloured pixels; painting only the silhouette's
 * horizontal runs leaves the pixels outside it untouched (transparent).
 */
public final class PixelMask {
    private final String[] rows;

    public PixelMask(String... rows) {
        this.rows = rows;
    }

    public int width() {
        return rows[0].length();
    }

    public int height() {
        return rows.length;
    }

    public boolean painted(int x, int y) {
        return rows[y].charAt(x) == '#';
    }

    /**
     * Blits for each horizontal run of painted pixels, drawn at ({@code dx},{@code dy}) and sourced from the
     * texture region whose top-left is ({@code u},{@code v}).
     */
    public List<Blit> blits(int dx, int dy, int u, int v) {
        List<Blit> out = new ArrayList<>();
        for (int y = 0; y < rows.length; y++) {
            int x = 0;
            while (x < width()) {
                if (!painted(x, y)) {
                    x++;
                    continue;
                }
                int start = x;
                while (x < width() && painted(x, y)) {
                    x++;
                }
                out.add(Blit.copy(dx + start, dy + y, x - start, 1, u + start, v + y));
            }
        }
        return out;
    }
}
