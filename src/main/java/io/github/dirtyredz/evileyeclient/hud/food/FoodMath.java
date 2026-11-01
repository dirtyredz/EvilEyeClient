package io.github.dirtyredz.evileyeclient.hud.food;

/**
 * Pure food arithmetic (AppleSkin's estimates of vanilla's hunger rules): how much health eating would
 * regenerate, how the saturation overlay fills, and how tooltip bars are counted.
 */
public final class FoodMath {
    /** Exhaustion spent per point of saturation or hunger. */
    public static final float MAX_EXHAUSTION = 4.0F;
    /** Exhaustion one point of natural regeneration costs. */
    public static final float REGEN_EXHAUSTION = 6.0F;

    private FoodMath() {
    }

    /**
     * Health natural regeneration will restore from a full stomach state, assuming nothing else
     * consumes food (vanilla: fast regeneration at 20 hunger with saturation, slow at 18 and up).
     */
    public static float naturalRegen(int foodLevel, float saturation, float exhaustion) {
        if (!Float.isFinite(exhaustion) || !Float.isFinite(saturation)) {
            return 0F;
        }
        float health = 0F;
        while (foodLevel >= 18) {
            while (exhaustion > MAX_EXHAUSTION) {
                exhaustion -= MAX_EXHAUSTION;
                if (saturation > 0F) {
                    saturation = Math.max(saturation - 1F, 0F);
                } else {
                    foodLevel--;
                }
            }
            if (foodLevel >= 20 && Float.compare(saturation, Float.MIN_NORMAL) > 0) {
                float spend = Math.min(saturation, REGEN_EXHAUSTION);
                float untilSpent = Math.nextUp(MAX_EXHAUSTION) - exhaustion;
                int steps = Math.max(1, (int) Math.ceil(untilSpent / spend));
                health += spend / REGEN_EXHAUSTION * steps;
                exhaustion += spend * steps;
            } else if (foodLevel >= 18) {
                health++;
                exhaustion += REGEN_EXHAUSTION;
            }
        }
        return health;
    }

    /**
     * Health eating restores: natural regeneration from the resulting food state (when the game rule
     * allows it) plus the food's regeneration effect.
     *
     * @param regenTicks     duration of a regeneration effect on the food, or 0
     * @param regenAmplifier its amplifier
     */
    public static float healthFromFood(int foodLevel, float saturation, float exhaustion, int nutrition, float foodSaturation,
                                       boolean naturalRegeneration, int regenTicks, int regenAmplifier) {
        int food = Math.min(foodLevel + nutrition, 20);
        float health = 0F;
        if (food >= 18 && naturalRegeneration) {
            health = naturalRegen(food, Math.min(saturation + foodSaturation, food), exhaustion);
        }
        if (regenTicks > 0) {
            health += (float) Math.floor(regenTicks / (double) Math.max(50 >> regenAmplifier, 1));
        }
        return health;
    }

    /** Saturation gained by eating, capped so saturation never exceeds the resulting hunger. */
    public static float saturationGain(int foodLevel, float saturation, int nutrition, float foodSaturation) {
        int newFood = foodLevel + nutrition;
        float newSaturation = saturation + foodSaturation;
        return newSaturation > newFood ? newFood - saturation : foodSaturation;
    }

    /**
     * Saturation overlay frame for icon {@code index}: -1 for none, 0 quarter, 1 half, 2 three-quarter,
     * 3 full.
     */
    public static int saturationFrame(float saturation, int index) {
        float fill = saturation / 2F - index;
        if (fill >= 1F) {
            return 3;
        }
        if (fill > 0.5F) {
            return 2;
        }
        if (fill > 0.25F) {
            return 1;
        }
        return fill > 0F ? 0 : -1;
    }

    /** Tooltip bar count: icons per row (at most 10) and an "x N" label when it does not fit. */
    public record Bars(int icons, String label) {
        /** Hunger: no icons for zero (the tooltip is then skipped). */
        public static Bars of(float value) {
            int count = (int) Math.ceil(Math.abs(value) / 2F);
            if (count > 10) {
                return new Bars(1, "x" + (value < 0 ? -1 : 1) * count);
            }
            return new Bars(count, null);
        }

        /** Saturation always shows at least one icon; zero shows "x0". */
        public static Bars saturation(float value) {
            int count = (int) Math.ceil(Math.abs(value) / 2F);
            if (count > 10 || count == 0) {
                return new Bars(1, "x" + (value < 0 ? -1 : 1) * count);
            }
            return new Bars(count, null);
        }
    }
}
