package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.StorageScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rectangles of the tabs Sophisticated Core screens (backpacks, storage) attach to their edges. The tabs are not
 * widgets in the screen's child list, so nothing else can see them. Reached by reflection on the screen object
 * (no compile dependency; other mods' screens are never touched) and inert if the API ever changes.
 */
public final class SophisticatedTabs {
    private static final Map<Class<?>, Optional<Method[]>> ACCESSORS = new ConcurrentHashMap<>();

    private SophisticatedTabs() {
    }

    /** Tab rectangles in screen coordinates; empty for any other screen or on any reflection failure. */
    @SuppressWarnings("unchecked")
    public static List<Rect2i> of(Screen screen) {
        if (!StorageScreens.isSophisticated(screen.getClass().getName())) {
            return List.of();
        }
        Optional<Method[]> accessors = ACCESSORS.computeIfAbsent(screen.getClass(), SophisticatedTabs::find);
        if (accessors.isEmpty()) {
            return List.of();
        }
        try {
            Object control = accessors.get()[0].invoke(screen);
            return control == null ? List.of() : (List<Rect2i>) accessors.get()[1].invoke(control);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return List.of();
        }
    }

    private static Optional<Method[]> find(Class<?> screen) {
        try {
            Method control = screen.getMethod("getUpgradeSettingsControl");
            Method rectangles = control.getReturnType().getMethod("getTabRectangles");
            return Optional.of(new Method[]{control, rectangles});
        } catch (ReflectiveOperationException | RuntimeException missing) {
            return Optional.empty();
        }
    }
}
