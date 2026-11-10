package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import java.util.UUID;

/**
 * Pure verdict for "a screen is opening right after the panel's settings screen". Leaving settings makes the server open
 * a native Sophisticated backpack menu (a provider that asks for no client-side container close, so the settings screen
 * is still the current screen when the native one opens) before Evil Eye Tweaks swaps in the embedded menu a server task
 * later. The native screen is replaced by the panel's, so no native frame draws.
 */
public final class SettingsReturnPolicy {
    /** How the opening relates to the settings screen. */
    public enum Origin {
        /** Nothing to do with a settings exit. */
        NONE,
        /** The settings screen is the current screen (it is removed only after the opening event). */
        CURRENT_SCREEN,
        /** The settings screen closed within the window and is no longer current: logged, never swapped. */
        CLOSED_EARLIER
    }

    public enum Verdict {
        SWAP("swapped"),
        NOT_RETURNING("rejected: no settings exit pending"),
        CLOSED_BEFORE_OPENING("rejected: settings screen was already closed, not the current screen"),
        NOT_A_BACKPACK_SCREEN("rejected: not a native BackpackScreen"),
        MENU_CLASS("rejected: menu is not exactly BackpackContainer"),
        CONTENTS_MISMATCH("rejected: contents UUID differs from the settings screen's");

        private final String reason;

        Verdict(String reason) { this.reason = reason; }

        public String reason() { return reason; }
    }

    /** Ticks after the settings screen closed during which an opening is still reported (not swapped) as a return. */
    public static final int WINDOW_TICKS = 40;

    private SettingsReturnPolicy() {
    }

    public static Verdict decide(Origin origin, boolean nativeBackpackScreen, boolean exactBackpackContainer,
                                 UUID settingsContents, UUID openingContents) {
        if (origin == Origin.NONE) return Verdict.NOT_RETURNING;
        if (origin == Origin.CLOSED_EARLIER) return Verdict.CLOSED_BEFORE_OPENING;
        if (!nativeBackpackScreen) return Verdict.NOT_A_BACKPACK_SCREEN;
        if (!exactBackpackContainer) return Verdict.MENU_CLASS;
        if (settingsContents == null || !settingsContents.equals(openingContents)) return Verdict.CONTENTS_MISMATCH;
        return Verdict.SWAP;
    }
}
