package io.github.dirtyredz.evileyeclient.hud.effects;

/**
 * Pure placement of status-effect widgets in a grid (Stylish Effects' layout rules). Columns are capped
 * by the space available and {@code maxColumns}; when there are more rows than fit, rows are squeezed
 * together (overlapping) so every effect stays on screen.
 */
public final class EffectGridLayout {
    private EffectGridLayout() {
    }

    /**
     * Where widgets may go.
     *
     * @param startX          the edge widgets grow from
     * @param startY          top of the first row
     * @param availableWidth  horizontal room
     * @param availableHeight vertical room
     * @param growRight       widgets extend right of {@code startX} (else left of it)
     */
    public record Area(int startX, int startY, int availableWidth, int availableHeight, boolean growRight) {
    }

    /**
     * @param fits      whether at least one row and one column fit (fallback decision)
     * @param width     scaled widget width
     * @param height    scaled widget height
     * @param xs        x per effect, input order
     * @param ys        y per effect, input order
     */
    public record Result(boolean fits, int width, int height, int[] xs, int[] ys) {
        /** Index of the topmost widget under the point, or -1. Later widgets draw on top, so they win. */
        public int hit(int mouseX, int mouseY) {
            for (int i = xs.length - 1; i >= 0; i--) {
                if (mouseX >= xs[i] && mouseX <= xs[i] + width && mouseY >= ys[i] && mouseY <= ys[i] + height) {
                    return i;
                }
            }
            return -1;
        }
    }

    /**
     * @param type       widget kind (unscaled size)
     * @param scale      1..12 setting; 4 is unscaled
     * @param beneficial per effect, input order (used only when {@code separate})
     * @param separate   harmful effects start on a new row after the beneficial ones
     * @param topOffset  extra pixels above the first row
     */
    public static Result layout(WidgetType type, double scale, Area area, int maxColumns, int maxRows, int spaceX,
                                int spaceY, int topOffset, boolean[] beneficial, boolean separate) {
        int width = (int) (type.width() * scale / 4.0);
        int height = (int) (type.height() * scale / 4.0);
        int cellW = width + spaceX;
        int cellH = height + spaceY;

        int roomW = Math.min(area.availableWidth(), maxColumns * cellW);
        int fitColumns = cellW > 0 ? Math.floorDiv(roomW, cellW) : 0;
        int columns = clamp(fitColumns, 1, maxColumns);
        int roomH = Math.min(area.availableHeight(), maxRows * cellH);
        int fitRows = cellH > 0 ? Math.floorDiv(roomH, cellH) : 0;
        int rowsThatFit = clamp(fitRows, 1, maxRows);

        int count = beneficial.length;
        int good = 0;
        if (separate) {
            for (boolean b : beneficial) {
                if (b) {
                    good++;
                }
            }
        }
        int goodRows = ceilDiv(good, columns);
        int rows = separate ? goodRows + ceilDiv(count - good, columns) : ceilDiv(count, columns);
        int rowStep = rows > rowsThatFit ? (roomH - height) / Math.max(1, rows - 1) : cellH;

        int[] xs = new int[count];
        int[] ys = new int[count];
        int goodIndex = 0;
        int badIndex = 0;
        for (int i = 0; i < count; i++) {
            boolean first = !separate || beneficial[i];
            int slot = first ? goodIndex++ : badIndex++;
            int column = slot % columns;
            int row = slot / columns + (first ? 0 : goodRows);
            xs[i] = area.growRight()
                    ? area.startX() + 1 + cellW * column
                    : area.startX() - (width + 1) - cellW * column;
            ys[i] = area.startY() + topOffset + rowStep * row;
        }
        return new Result(fitRows > 0 && fitColumns > 0, width, height, xs, ys);
    }

    private static int ceilDiv(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
