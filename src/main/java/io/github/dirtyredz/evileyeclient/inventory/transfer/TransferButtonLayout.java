package io.github.dirtyredz.evileyeclient.inventory.transfer;

import java.util.List;
import java.util.Optional;

/** Presentation only: geometry never grants a storage capability. Coordinates use scaled GUI pixels. */
public final class TransferButtonLayout {
    public static final int SIZE = 10;
    public static final String DANK_SCREEN = "tfar.dankstorage.client.screens.DankStorageScreen";

    private TransferButtonLayout() { }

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

    public record Buttons(Rect toPlayer, Rect toStorage) {
        public List<Rect> exclusions() { return List.of(toPlayer, toStorage); }
    }

    public static Optional<Buttons> place(Rect gui, Rect screen, String screenClass, List<Rect> occupied) {
        boolean dank = DANK_SCREEN.equals(screenClass);
        long right = (long) gui.x() + gui.width();
        long bottom = (long) gui.y() + gui.height();
        try {
            Rect toPlayer = new Rect(Math.toIntExact(right - 17 - (dank ? 72 : 0)),
                    Math.toIntExact((long) gui.y() + 5), SIZE, SIZE);
            Rect toStorage = new Rect(Math.toIntExact(right - 17 - (dank ? 20 : 0)),
                    Math.toIntExact(bottom - 95), SIZE, SIZE);
            if (!gui.contains(toPlayer) || !gui.contains(toStorage) || !screen.contains(toPlayer)
                    || !screen.contains(toStorage) || toPlayer.overlaps(toStorage)
                    || occupied.stream().anyMatch(r -> r.overlaps(toPlayer) || r.overlaps(toStorage))) {
                return Optional.empty();
            }
            return Optional.of(new Buttons(toPlayer, toStorage));
        } catch (ArithmeticException overflow) {
            return Optional.empty();
        }
    }
}
