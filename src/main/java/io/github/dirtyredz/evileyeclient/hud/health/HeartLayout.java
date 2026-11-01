package io.github.dirtyredz.evileyeclient.hud.health;

/**
 * Pure heart arithmetic (Colorful Hearts' rules). Health above 20 stacks in coloured rows: the visible row
 * shows the top colour over the colour below it. Absorption gets its own palette after the health
 * hearts. Results reference palette entries by index; {@link HeartIcon#CONTAINER} is the empty heart.
 */
public final class HeartLayout {
    /** Health and absorption together never take more than two rows of ten. */
    public static final int SLOTS = 20;

    private HeartLayout() {
    }

    /**
     * One heart slot. Draw {@link #under} first, then this icon.
     *
     * @param drawing  palette index, or {@link #CONTAINER}
     * @param health   {@code drawing} indexes the health palette (else the absorption palette)
     * @param half     only the left half
     * @param under    what shows beneath, or {@code null}
     */
    public record HeartIcon(int drawing, boolean health, boolean half, HeartIcon under) {
        public static final int CONTAINER = -1;
        public static final HeartIcon CONTAINER_FULL = new HeartIcon(CONTAINER, true, false, null);
        public static final HeartIcon CONTAINER_HALF = new HeartIcon(CONTAINER, true, true, null);

        public boolean container() {
            return drawing == CONTAINER;
        }

        static HeartIcon full(int drawing, boolean health) {
            return new HeartIcon(drawing, health, false, CONTAINER_FULL);
        }

        static HeartIcon halfOnHalfContainer(int drawing, boolean health) {
            return new HeartIcon(drawing, health, true, CONTAINER_HALF);
        }
    }

    /**
     * @param health          current health, rounded up
     * @param maxHealth       maximum health, rounded up
     * @param absorption      absorption, rounded up
     * @param healthPalette   number of health palette entries (at least one)
     * @param absorbPalette   number of absorption palette entries (at least one)
     * @return {@link #SLOTS} icons, {@code null} where nothing is drawn
     */
    public static HeartIcon[] hearts(int health, int maxHealth, int absorption, int healthPalette, int absorbPalette) {
        int topHealth = health > 20 ? health % 20 : 0;
        int healthRow = Math.max(0, Math.floorDiv(health, 20) - 1) % healthPalette;
        int healthTop = (healthRow + 1) % healthPalette;

        int maxAbsorbing = maxHealth >= 19 ? 20 : 40 - maxHealth - maxHealth % 2;
        int topAbsorbing = absorption > maxAbsorbing ? absorption % maxAbsorbing : 0;
        int absorbRow = Math.max(0, Math.floorDiv(absorption, maxAbsorbing) - 1) % absorbPalette;
        int absorbTop = (absorbRow + 1) % absorbPalette;

        int max = Math.min(20, maxHealth);
        int absorbing = Math.min(maxAbsorbing, absorption);
        int absorbingOffset = Math.min(10, (max + 1) / 2);
        int slots = Math.max((max + 1) / 2, (maxAbsorbing + 1) / 2);

        HeartIcon[] hearts = new HeartIcon[SLOTS];
        for (int i = 0; i < slots; i++) {
            int value = i * 2;
            if (value < topHealth) {
                hearts[i] = value + 1 == topHealth
                        ? new HeartIcon(healthTop, true, true, HeartIcon.full(healthRow, true))
                        : HeartIcon.full(healthTop, true);
            } else if (value < health) {
                if (value + 1 == max) {
                    hearts[i] = HeartIcon.halfOnHalfContainer(healthRow, true);
                } else if (value + 1 == health) {
                    hearts[i] = new HeartIcon(healthRow, true, true, HeartIcon.CONTAINER_FULL);
                } else {
                    hearts[i] = HeartIcon.full(healthRow, true);
                }
            } else if (value < max) {
                hearts[i] = value + 1 == max ? HeartIcon.CONTAINER_HALF : HeartIcon.CONTAINER_FULL;
            }

            int slot = i + absorbingOffset;
            if (slot >= SLOTS) {
                continue;
            }
            if (value < topAbsorbing) {
                hearts[slot] = value + 1 == topAbsorbing
                        ? new HeartIcon(absorbTop, false, true, HeartIcon.full(absorbRow, false))
                        : HeartIcon.full(absorbTop, false);
            } else if (value < absorbing) {
                hearts[slot] = value + 1 == absorbing
                        ? HeartIcon.halfOnHalfContainer(absorbRow, false)
                        : HeartIcon.full(absorbRow, false);
            }
        }
        return hearts;
    }

    /**
     * Hearts a held food would add, drawn over the health bar (no containers). Slots line up with
     * {@link #hearts}; {@code null} where nothing changes.
     *
     * @param health   current health, rounded up
     * @param modified health after eating, rounded up
     */
    public static HeartIcon[] preview(int health, int modified, int healthPalette) {
        int gained = modified - health;
        int topHealth = modified > 20 ? modified % 20 : 0;
        int row = Math.max(0, Math.floorDiv(modified, 20) - 1) % healthPalette;
        int top = (row + 1) % healthPalette;
        int currentTop = gained >= 20 ? 0 : Math.max(0, health % 20);
        int bottom = Math.min(20, gained + currentTop);
        currentTop--;
        int count = (bottom + 1) / 2;
        HeartIcon[] hearts = new HeartIcon[Math.max(0, count)];
        for (int i = 0; i < count; i++) {
            int value = i * 2;
            if (value < topHealth) {
                HeartIcon beneath = value > currentTop ? new HeartIcon(row, true, false, null) : null;
                hearts[i] = new HeartIcon(top, true, value + 1 == topHealth, beneath);
            } else if (value < currentTop) {
                hearts[i] = null;
            } else if (value < bottom) {
                hearts[i] = new HeartIcon(row, true, value + 1 == bottom, null);
            }
        }
        return hearts;
    }

    /** Extra GUI height the hearts take above the default one row. */
    public static boolean secondRow(int maxHealth, int absorption) {
        return absorption + Math.min(20, maxHealth == 19 ? 20 : maxHealth) > 20;
    }
}
