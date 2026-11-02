package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import java.util.*;
import io.github.dirtyredz.evileyeclient.screens.settings.layout.SettingsLayout.Rect;

public final class PauseButtonLayout {
    private PauseButtonLayout() {}
    public static Optional<Rect> place(int width, int height, List<Rect> occupied) {
        for (int size : new int[]{76, 20}) {
            for (Rect neighbor : occupied) {
                Rect candidate = new Rect(neighbor.x() + neighbor.width() + 6, neighbor.y(), size, 20);
                if (safe(candidate, width, height, occupied)) return Optional.of(candidate);
            }
            for (int y = 8; y <= height - 28; y += 22)
                for (int x : new int[]{8, width - size - 8}) {
                    Rect candidate = new Rect(x, y, size, 20);
                    if (safe(candidate, width, height, occupied)) return Optional.of(candidate);
                }
        }
        return Optional.empty();
    }
    public static boolean safe(Rect rect, int width, int height, List<Rect> occupied) {
        return rect.x() >= 4 && rect.y() >= 4 && rect.x() + rect.width() <= width - 4
                && rect.y() + rect.height() <= height - 4 && occupied.stream().noneMatch(rect::intersects);
    }
}

