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
    public static Optional<Placement> place(Rect panel, Rect screen, int count,
            ActionRailSettings settings, List<Rect> occupied) {
        if (!settings.enabled() || count <= 0 || count > 4) return Optional.empty();
        try {
            int x = Math.toIntExact(settings.side() == ActionRailSettings.Side.RIGHT
                    ? (long) panel.x() + panel.width() + GAP + settings.offsetX()
                    : (long) panel.x() - GAP - SIZE - settings.offsetX());
            int y = Math.toIntExact((long) panel.y() + settings.offsetY());
            Rect bounds = new Rect(x, y, SIZE, count * (SIZE + GAP) - GAP);
            if (!screen.contains(bounds) || bounds.overlaps(panel)
                    || occupied.stream().anyMatch(bounds::overlaps)) return Optional.empty();
            var buttons = java.util.stream.IntStream.range(0, count)
                    .mapToObj(i -> new Rect(x, y + i * (SIZE + GAP), SIZE, SIZE)).toList();
            return Optional.of(new Placement(bounds, buttons));
        } catch (ArithmeticException overflow) { return Optional.empty(); }
    }
}
