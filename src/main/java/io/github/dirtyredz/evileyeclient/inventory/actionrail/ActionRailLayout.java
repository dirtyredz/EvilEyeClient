package io.github.dirtyredz.evileyeclient.inventory.actionrail;
import java.util.List;
import java.util.Optional;
/** Pure geometry: one column outside the panel, hidden when clipped or occupied. */
public final class ActionRailLayout {
    public static final int SIZE = 18, GAP = 2;
    private ActionRailLayout() { }
    public record Rect(int x, int y, int width, int height) {
        public Rect {
            if (width < 0 || height < 0) throw new IllegalArgumentException("Negative size");
        }
        public boolean overlaps(Rect other) {
            return width > 0 && height > 0 && other.width > 0 && other.height > 0
                    && x < (long) other.x + other.width && (long) x + width > other.x
                    && y < (long) other.y + other.height && (long) y + height > other.y;
        }
        public boolean contains(Rect other) {
            return other.x >= x && other.y >= y && (long) other.x + other.width <= (long) x + width
                    && (long) other.y + other.height <= (long) y + height;
        }
    }

    public record Placement(Rect bounds, List<Rect> buttons) { }

    /**
     * Places the column inside {@code area} (a column a panel keeps free for the rail, e.g. the equipment panel's storage
     * tabs), from its top; empty when the buttons do not fit it or something already occupies the spot. Settings
     * offsets and side do not apply: the panel owns the spot.
     */
    public static Optional<Placement> placeInside(Rect area, int count, ActionRailSettings settings, List<Rect> occupied) {
        if (!settings.enabled() || count <= 0 || count > 4) return Optional.empty();
        int height = count * (SIZE + GAP) - GAP;
        Rect bounds = new Rect(area.x(), area.y(), SIZE, height);
        if (area.width() < SIZE || !area.contains(bounds) || occupied.stream().anyMatch(bounds::overlaps)) return Optional.empty();
        var buttons = java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> new Rect(area.x(), area.y() + i * (SIZE + GAP), SIZE, SIZE)).toList();
        return Optional.of(new Placement(bounds, buttons));
    }

    /**
     * Places the column. {@code tabs} (tabs a screen attaches to its own edges, e.g. Sophisticated Backpacks' settings tab)
     * are not a reason to hide the rail: the column slides down to sit just below any tab it would cover.
     */
    public static Optional<Placement> place(Rect panel, Rect screen, int count,
            ActionRailSettings settings, List<Rect> occupied, List<Rect> tabs) {
        if (!settings.enabled() || count <= 0 || count > 4) return Optional.empty();
        try {
            int x = Math.toIntExact(settings.side() == ActionRailSettings.Side.RIGHT
                    ? (long) panel.x() + panel.width() + GAP + settings.offsetX()
                    : (long) panel.x() - GAP - SIZE - settings.offsetX());
            int height = count * (SIZE + GAP) - GAP;
            long top = (long) panel.y() + settings.offsetY();
            for (int pass = 0; pass <= tabs.size(); pass++) {
                Rect column = new Rect(x, Math.toIntExact(top), SIZE, height);
                long clear = top;
                for (Rect tab : tabs) if (column.overlaps(tab)) clear = Math.max(clear, (long) tab.y() + tab.height() + GAP);
                if (clear == top) break;
                top = clear;
            }
            int y = Math.toIntExact(top);
            Rect bounds = new Rect(x, y, SIZE, height);
            if (!screen.contains(bounds) || bounds.overlaps(panel)
                    || occupied.stream().anyMatch(bounds::overlaps)) return Optional.empty();
            var buttons = java.util.stream.IntStream.range(0, count)
                    .mapToObj(i -> new Rect(x, y + i * (SIZE + GAP), SIZE, SIZE)).toList();
            return Optional.of(new Placement(bounds, buttons));
        } catch (ArithmeticException overflow) { return Optional.empty(); }
    }
}
