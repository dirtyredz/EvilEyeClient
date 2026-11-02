package io.github.dirtyredz.evileyeclient.hud.pickup;

import net.minecraft.ChatFormatting;

/**
 * Validated pick-up log settings. Defaults are Pick Up Notifier 21.1.1's except the scale, enlarged in 0.3.1 after the in-game trial.
 *
 * @param includeItems       log item entities
 * @param includeExperience  log experience orbs
 * @param includeArrows      log picked-up arrows
 * @param experienceValue    show the experience points gained rather than the orb count
 * @param disableInCreative  log nothing in creative mode
 * @param combine            which entries merge
 * @param displayTime        ticks an entry stays (0: only pushed out by newer entries)
 * @param move               outdated entries slide off the screen edge instead of vanishing in place
 * @param moveTime           ticks the slide takes (capped at {@code displayTime})
 * @param fadeAway           text fades while sliding
 * @param drawSprites        draw the item or orb next to the text
 * @param textColor          colour for common items and when rarity is ignored
 * @param ignoreRarity       never colour by rarity
 * @param corner             screen corner the log grows from
 * @param offsetX            distance from the side edge, GUI pixels
 * @param offsetY            distance from the top or bottom edge, GUI pixels
 * @param maxHeight          share of the screen height the log may fill
 * @param scale              0.5 to 3.0 times the GUI scale; 1.0 draws entries at the GUI scale
 * @param amount             where the picked-up amount is shown
 * @param inventoryCount     add the total held in the inventory
 * @param singleCount        show "x1" for single items
 * @param background         backdrop behind each entry
 * @param itemName           show the item name
 */
public record PickupSettings(boolean includeItems, boolean includeExperience, boolean includeArrows,
                             boolean experienceValue, boolean disableInCreative, CombineMode combine,
                             int displayTime, boolean move, int moveTime, boolean fadeAway, boolean drawSprites,
                             ChatFormatting textColor, boolean ignoreRarity, ScreenCorner corner, int offsetX,
                             int offsetY, double maxHeight, double scale, AmountDisplay amount, boolean inventoryCount,
                             boolean singleCount, EntryBackground background, boolean itemName) {
    public static final PickupSettings DEFAULT = new PickupSettings(true, true, true, true, false,
            CombineMode.EXCLUDE_NAMED, 80, true, 20, true, true, ChatFormatting.WHITE, false, ScreenCorner.BOTTOM_RIGHT,
            8, 4, 0.5, 1.5, AmountDisplay.TEXT, false, true, EntryBackground.NONE, true);

    /** Which entries merge into one line. */
    public enum CombineMode {
        /** Same item regardless of name. */
        ALWAYS,
        /** Every pick-up gets its own line. */
        NEVER,
        /** Same item, and also same custom name and rarity. */
        EXCLUDE_NAMED
    }

    /** Where the picked-up amount appears. */
    public enum AmountDisplay {
        OFF, SPRITE, TEXT, BOTH;

        public boolean sprite() {
            return this == SPRITE || this == BOTH;
        }

        public boolean text() {
            return this == TEXT || this == BOTH;
        }
    }

    /** Backdrop behind an entry. */
    public enum EntryBackground {
        NONE, CHAT, TOOLTIP
    }

    /** Screen corner the log grows from. */
    public enum ScreenCorner {
        TOP_LEFT(false, false), TOP_RIGHT(true, false), BOTTOM_LEFT(false, true), BOTTOM_RIGHT(true, true);

        private final boolean right;
        private final boolean bottom;

        ScreenCorner(boolean right, boolean bottom) {
            this.right = right;
            this.bottom = bottom;
        }

        public boolean right() {
            return right;
        }

        public boolean bottom() {
            return bottom;
        }
    }
}
