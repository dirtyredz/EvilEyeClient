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
        // Exhaustive compact fallback: guarantees a placement whenever a 20x20 gap exists.
        for (int y=4; y<=height-24; y++)
            for (int x=4; x<=width-24; x++) {
                Rect candidate=new Rect(x,y,20,20);
                if (safe(candidate,width,height,occupied)) return Optional.of(candidate);
            }
        return Optional.empty();
    }
    public static String rejection(Rect rect, int width, int height, List<Rect> occupied) {
        if (rect.x()<4 || rect.y()<4 || rect.x()+rect.width()>width-4 || rect.y()+rect.height()>height-4) return "outside GUI margin";
        return occupied.stream().filter(rect::intersects).findFirst().map(r->"intersects "+r).orElse("accepted");
    }
    public static boolean safe(Rect rect, int width, int height, List<Rect> occupied) {
        return rect.x() >= 4 && rect.y() >= 4 && rect.x() + rect.width() <= width - 4
                && rect.y() + rect.height() <= height - 4 && occupied.stream().noneMatch(rect::intersects);
    }
}

