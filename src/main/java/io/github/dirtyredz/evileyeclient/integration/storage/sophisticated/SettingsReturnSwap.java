package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SettingsReturnPolicy.Origin;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SettingsReturnPolicy.Verdict;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackScreen;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel.PanelBackpackSettingsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Settings -> back: replaces the native {@link BackpackScreen} that opens between the settings screen and Evil Eye
 * Tweaks' embedded menu with the panel's Backpack screen over the same native menu, so no native frame draws. The
 * decision is {@link SettingsReturnPolicy}; this class reads the screens, applies it and writes one INFO line per
 * decision (prefix {@value #TAG}). It keeps no timer and no per-tick work: the settings screen being the current screen
 * when the native one opens is the whole signal, whichever control (Escape, the Back tab, the open-backpack key) sent
 * the request. Loader-gated: touched only through {@link EmbeddedBackpackScreens}.
 */
public final class SettingsReturnSwap {
    static final String TAG = "[EvilEye/settings-return]";
    private static final Logger LOGGER = LoggerFactory.getLogger("evileye_client/settings_return");

    private static PanelBackpackScreen standIn;
    private static boolean standInClosed;
    private static PanelBackpackSettingsScreen swappedFrom;
    private static PanelBackpackSettingsScreen closedSettings;
    private static long closedTick;

    private SettingsReturnSwap() {
    }

    static void registered() {
        LOGGER.info("{} listeners registered (Opening, Closing, LoggingOut)", TAG);
    }

    /** The settings screen asked the server to reopen the backpack; {@code trigger} says which control did. */
    public static void exitRequested(String trigger, UUID contents) {
        LOGGER.info("{} settings exit requested: trigger={} contents={}", TAG, trigger, contents);
    }

    /** Returns the screen to open: a stand-in for a native backpack screen right after settings, else {@code next}. */
    static Screen opening(Screen current, Screen next) {
        Minecraft mc = Minecraft.getInstance();
        long tick = mc.level == null ? -1 : mc.level.getGameTime();
        if (standInClosed && next != null) {
            standInClosed = false;
            LOGGER.info("{} stand-in replaced by screen={}{}", TAG, name(next), menuSuffix(next));
        }
        boolean window = closedSettings != null && tick >= closedTick && tick - closedTick <= SettingsReturnPolicy.WINDOW_TICKS;
        if (closedSettings != null && !window) {
            LOGGER.info("{} guard expired unused: settings closed at tick {}, now tick {}, no Sophisticated screen opened in {} ticks",
                    TAG, closedTick, tick, SettingsReturnPolicy.WINDOW_TICKS);
            closedSettings = null;
        }
        if (next == null) return null;
        PanelBackpackSettingsScreen settings = current instanceof PanelBackpackSettingsScreen s ? s : null;
        Origin origin = settings != null ? Origin.CURRENT_SCREEN : window ? Origin.CLOSED_EARLIER : Origin.NONE;
        if (origin == Origin.NONE) return next;
        if (!isSophisticated(next)) {
            LOGGER.info("{} opening screen={}{} current={}: ignored, not a Sophisticated screen", TAG, name(next), menuSuffix(next), name(current));
            return next;
        }
        BackpackScreen nativeScreen = next instanceof BackpackScreen b ? b : null;
        boolean exact = nativeScreen != null && nativeScreen.getMenu().getClass() == BackpackContainer.class;
        UUID from = settings == null ? null : settings.getMenu().getStorageWrapper().getContentsUuid().orElse(null);
        UUID to = nativeScreen == null ? null : nativeScreen.getMenu().getStorageWrapper().getContentsUuid().orElse(null);
        Verdict verdict = SettingsReturnPolicy.decide(origin, nativeScreen != null, exact, from, to);
        LOGGER.info("{} opening screen={}{} current={} origin={} contents={}->{}: {}", TAG, name(next), menuSuffix(next),
                name(current), origin, from, to, verdict.reason());
        if (verdict != Verdict.SWAP || mc.player == null) return next;
        standIn = new PanelBackpackScreen(nativeScreen.getMenu(), mc.player.getInventory(), nativeScreen.getTitle());
        swappedFrom = settings;
        closedSettings = null;
        return standIn;
    }

    /** A screen is being replaced or closed: tracks the settings screen's exit and the stand-in's replacement. */
    static void closing(Screen closed) {
        if (closed == standIn && standIn != null) {
            standIn = null;
            standInClosed = true;
            LOGGER.info("{} stand-in closed", TAG);
        } else if (closed instanceof PanelBackpackSettingsScreen settings) {
            if (settings == swappedFrom) {
                swappedFrom = null;
            } else {
                Minecraft mc = Minecraft.getInstance();
                closedSettings = settings;
                closedTick = mc.level == null ? -1 : mc.level.getGameTime();
                LOGGER.info("{} settings screen closed with no swap at tick {}", TAG, closedTick);
            }
        }
    }

    static void reset() {
        standIn = null;
        standInClosed = false;
        swappedFrom = null;
        closedSettings = null;
    }

    private static boolean isSophisticated(Screen screen) {
        if (screen instanceof AbstractContainerScreen<?> container
                && container.getMenu().getClass().getName().startsWith("net.p3pp3rf1y.")) return true;
        return screen.getClass().getName().startsWith("net.p3pp3rf1y.");
    }

    private static String name(Screen screen) {
        return screen == null ? "none" : screen.getClass().getName();
    }

    private static String menuSuffix(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> c ? " menu=" + c.getMenu().getClass().getName() : "";
    }
}
