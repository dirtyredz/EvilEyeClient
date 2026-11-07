package io.github.dirtyredz.evileyeclient.inventory.equipment.info;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;

/**
 * Geometry of the Attributes &amp; Effects view: two columns, each its own scrolling viewport (pixel offsets, clamped
 * to the list), with a scrollbar inside the column's right edge while the list is longer than the viewport. Rows
 * scrolled out of the viewport are neither drawn nor hit. Pure; all rectangles are panel-relative.
 */
public record EquipmentInfoLayout(int width, int height) {
    public static final int CONTENT_TOP = 54;
    public static final int ATTRIBUTE_HEIGHT = 12;
    public static final int EFFECT_HEIGHT = 24;
    /** Room under the viewports: the frame margin only; the trash button is cleared by narrowing the effects column. */
    public static final int BOTTOM = 8;
    /** Strip the effects column leaves at the panel's right edge so it clears the trash button in the corner. */
    public static final int TRASH_STRIP = 22;
    public static final int SCROLLBAR_WIDTH = 4;
    private static final int MIN_THUMB = 8;

    public int columnWidth() {
        return (width - 24) / 2;
    }

    public static int rowHeight(boolean effects) {
        return effects ? EFFECT_HEIGHT : ATTRIBUTE_HEIGHT;
    }

    /** The column's viewport. */
    public Rect viewport(boolean effects) {
        int w = effects ? columnWidth() - TRASH_STRIP : columnWidth();
        return new Rect(8 + (effects ? columnWidth() + 8 : 0), CONTENT_TOP, w, Math.max(rowHeight(effects), height - CONTENT_TOP - BOTTOM));
    }

    /** Largest offset for {@code count} rows (0 when they fit). */
    public int maxScroll(int count, boolean effects) {
        return Math.max(0, Math.max(count, 0) * rowHeight(effects) - viewport(effects).height());
    }

    public int clamp(int offset, int count, boolean effects) {
        return Math.clamp(offset, 0, maxScroll(count, effects));
    }

    /** The offset after one wheel notch ({@code delta} positive scrolls up), a row at a time. */
    public int wheel(int offset, double delta, int count, boolean effects) {
        return clamp(offset - (int) Math.signum(delta) * rowHeight(effects), count, effects);
    }

    /** Row {@code index} at {@code offset}; it may lie partly or wholly outside the viewport (draw clipped). */
    public Rect row(int index, boolean effects, int offset) {
        Rect view = viewport(effects);
        int textWidth = view.width() - SCROLLBAR_WIDTH - 2;
        return new Rect(view.x(), CONTENT_TOP + index * rowHeight(effects) - offset, textWidth, rowHeight(effects));
    }

    /** First and one-past-last row index that intersect the viewport at {@code offset}. */
    public int[] visible(int count, boolean effects, int offset) {
        int h = rowHeight(effects);
        int first = Math.max(0, offset / h);
        int last = Math.min(count, (offset + viewport(effects).height() + h - 1) / h);
        return new int[]{first, Math.max(first, last)};
    }

    /** The row under panel-relative ({@code x}, {@code y}), or -1 outside the viewport or past the list. */
    public int hit(int x, int y, boolean effects, int offset, int count) {
        Rect view = viewport(effects);
        if (!view.contains(x, y) || x >= view.right() - SCROLLBAR_WIDTH - 2) {
            return -1;
        }
        int index = (y - CONTENT_TOP + offset) / rowHeight(effects);
        return index < count ? index : -1;
    }

    /** The scrollbar track, or null when the list fits. */
    public Rect track(int count, boolean effects) {
        if (maxScroll(count, effects) == 0) {
            return null;
        }
        Rect view = viewport(effects);
        return new Rect(view.right() - SCROLLBAR_WIDTH, view.y(), SCROLLBAR_WIDTH, view.height());
    }

    /** The thumb for {@code offset}, or null without a track. */
    public Rect thumb(int count, boolean effects, int offset) {
        Rect track = track(count, effects);
        if (track == null) {
            return null;
        }
        int content = count * rowHeight(effects);
        int size = Math.max(MIN_THUMB, track.height() * track.height() / content);
        int y = track.y() + (track.height() - size) * clamp(offset, count, effects) / maxScroll(count, effects);
        return new Rect(track.x(), y, track.width(), size);
    }

    /** The offset that puts the thumb's top at panel-relative {@code thumbTop} while dragging. */
    public int offsetForThumb(int thumbTop, int count, boolean effects) {
        Rect track = track(count, effects);
        Rect thumb = thumb(count, effects, 0);
        if (track == null) {
            return 0;
        }
        int travel = track.height() - thumb.height();
        if (travel <= 0) {
            return 0;
        }
        long offset = (long) (thumbTop - track.y()) * maxScroll(count, effects) / travel;
        return clamp((int) Math.clamp(offset, Integer.MIN_VALUE, Integer.MAX_VALUE), count, effects);
    }
}
