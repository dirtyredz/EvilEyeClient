package io.github.dirtyredz.evileyeclient.inventory.equipment.layout;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Equipment panel geometry. Pure. All coordinates are slot-frame origins (18 x 18) relative to the panel's top-left;
 * item hit boxes are the 16 x 16 inside, one pixel in.
 *
 * <pre>
 *  title (8,6)                                                    Visibility button (224,4) 72x16
 *  curios x 8/26/44/62 | gutter 80-86 | armour 92 | player 116-188 | cosmetic armour 194 | gutter 218-224 | cosmetics x 224/242/260/278
 *  upper rows: default y 36/54/72/90, compact y 30/48/66/84
 *  crafting x 8/26 at h-74 and h-56, result (50, h-65), offhand (8, h-24)
 *  inventory x 71 + 18c at h-82 + 18r, hotbar at h-24
 * </pre>
 *
 * Placement keeps the panel clear of reserved rectangles (the inventory sidebar): centred when it fits, otherwise
 * next to a reservation, the default height first, then the compact one; nothing fits means the panel is not used.
 */
public final class EquipmentLayout {
    public static final int WIDTH = 304;
    public static final int SLOT = 18;
    public static final int COLUMNS = 4;
    public static final int ROWS = 4;
    public static final int GAP = 2;

    public static final int TITLE_X = 8;
    public static final int TITLE_Y = 6;
    public static final Rect VISIBILITY_BUTTON = new Rect(224, 4, 72, 16);
    public static final int LEFT_GRID_X = 8;
    public static final int LEFT_GUTTER_X = 80;
    public static final int GUTTER_WIDTH = 6;
    public static final int ARMOR_X = 92;
    public static final int PLAYER_X0 = 116;
    public static final int PLAYER_X1 = 188;
    public static final int COSMETIC_ARMOR_X = 194;
    public static final int RIGHT_GUTTER_X = 218;
    public static final int RIGHT_GRID_X = 224;
    public static final int INVENTORY_X = 71;

    /** A rectangle in GUI pixels. */
    public record Rect(int x, int y, int width, int height) {
        public int right() {
            return x + width;
        }

        public int bottom() {
            return y + height;
        }

        public boolean intersects(Rect other) {
            return x < other.right() && other.x < right() && y < other.bottom() && other.y < bottom();
        }

        public boolean contains(double px, double py) {
            return px >= x && px < right() && py >= y && py < bottom();
        }

        public Rect offset(int dx, int dy) {
            return new Rect(x + dx, y + dy, width, height);
        }
    }

    /** The two panel heights. */
    public enum Size {
        DEFAULT(224, 36), COMPACT(196, 30);

        private final int height;
        private final int firstRow;

        Size(int height, int firstRow) {
            this.height = height;
            this.firstRow = firstRow;
        }

        public int height() {
            return height;
        }

        /** Frame y of upper row {@code row} (0..3): armour, cosmetic armour and the curio grids. */
        public int row(int row) {
            return firstRow + row * SLOT;
        }
    }

    /** Where the panel sits on screen. */
    public record Placement(Size size, int left, int top) {
        public Rect bounds() {
            return new Rect(left, top, WIDTH, size.height());
        }
    }

    private EquipmentLayout() {
    }

    /** The panel position on a {@code width} x {@code height} screen, or empty when no size fits. */
    public static Optional<Placement> place(int width, int height, List<Rect> reserved) {
        for (Size size : Size.values()) {
            Optional<Placement> placement = place(size, width, height, reserved);
            if (placement.isPresent()) {
                return placement;
            }
        }
        return Optional.empty();
    }

    private static Optional<Placement> place(Size size, int width, int height, List<Rect> reserved) {
        int h = size.height();
        if (width < WIDTH || height < h) {
            return Optional.empty();
        }
        int cx = (width - WIDTH) / 2;
        int cy = (height - h) / 2;
        List<int[]> candidates = new ArrayList<>();
        candidates.add(new int[]{cx, cy});
        for (Rect r : reserved) {
            candidates.add(new int[]{cx, r.bottom() + GAP});
            candidates.add(new int[]{cx, r.y() - h - GAP});
            candidates.add(new int[]{r.right() + GAP, cy});
            candidates.add(new int[]{r.x() - WIDTH - GAP, cy});
            candidates.add(new int[]{r.right() + GAP, r.bottom() + GAP});
        }
        return candidates.stream()
                .map(c -> new Placement(size, c[0], c[1]))
                .filter(p -> fits(p.bounds(), width, height, reserved))
                .min(Comparator.comparingInt(p -> Math.abs(p.left() - cx) + Math.abs(p.top() - cy)));
    }

    private static boolean fits(Rect panel, int width, int height, List<Rect> reserved) {
        if (panel.x() < 0 || panel.y() < 0 || panel.right() > width || panel.bottom() > height) {
            return false;
        }
        return reserved.stream().noneMatch(panel::intersects);
    }

    /** Crafting input {@code i} (0..3, row-major). */
    public static Rect craftingInput(int i, Size size) {
        return slot(8 + (i % 2) * SLOT, size.height() - 74 + (i / 2) * SLOT);
    }

    public static Rect craftingResult(Size size) {
        return slot(50, size.height() - 65);
    }

    /** Main inventory slot {@code i} (0..26, row-major). */
    public static Rect inventory(int i, Size size) {
        return slot(INVENTORY_X + (i % 9) * SLOT, size.height() - 82 + (i / 9) * SLOT);
    }

    public static Rect hotbar(int column, Size size) {
        return slot(INVENTORY_X + column * SLOT, size.height() - 24);
    }

    public static Rect offhand(Size size) {
        return slot(8, size.height() - 24);
    }

    /** Real armour, row 0 head .. 3 feet. */
    public static Rect armor(int row, Size size) {
        return slot(ARMOR_X, size.row(row));
    }

    /** Cosmetic armour, row 0 head .. 3 feet. */
    public static Rect cosmeticArmor(int row, Size size) {
        return slot(COSMETIC_ARMOR_X, size.row(row));
    }

    /** Equipped (functional) curio grid cell. */
    public static Rect functionalCurio(int column, int row, Size size) {
        return slot(LEFT_GRID_X + column * SLOT, size.row(row));
    }

    /** Cosmetic curio grid cell, aligned with the functional cell of the same pair. */
    public static Rect cosmeticCurio(int column, int row, Size size) {
        return slot(RIGHT_GRID_X + column * SLOT, size.row(row));
    }

    public static Rect leftGrid(Size size) {
        return new Rect(LEFT_GRID_X, size.row(0), COLUMNS * SLOT, ROWS * SLOT);
    }

    public static Rect rightGrid(Size size) {
        return new Rect(RIGHT_GRID_X, size.row(0), COLUMNS * SLOT, ROWS * SLOT);
    }

    public static Rect leftGutter(Size size) {
        return new Rect(LEFT_GUTTER_X, size.row(0), GUTTER_WIDTH, ROWS * SLOT);
    }

    public static Rect rightGutter(Size size) {
        return new Rect(RIGHT_GUTTER_X, size.row(0), GUTTER_WIDTH, ROWS * SLOT);
    }

    public static Rect player(Size size) {
        return new Rect(PLAYER_X0, size.row(0), PLAYER_X1 - PLAYER_X0, ROWS * SLOT);
    }

    /** Heading baseline above the upper rows. */
    public static int upperHeadingY(Size size) {
        return size.row(0) - 11;
    }

    private static Rect slot(int x, int y) {
        return new Rect(x, y, SLOT, SLOT);
    }
}
