package io.github.dirtyredz.evileyeclient.config;

import io.github.dirtyredz.evileyeclient.effects.EffectSettings;
import io.github.dirtyredz.evileyeclient.food.FoodSettings;
import io.github.dirtyredz.evileyeclient.health.HealthSettings;
import io.github.dirtyredz.evileyeclient.pickup.PickupSettings;
import io.github.dirtyredz.evileyeclient.tooltips.enchantments.EnchantmentSettings;
import io.github.dirtyredz.evileyeclient.warnings.WarningSettings;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Registers the client configuration ({@code evileye_client-client.toml}) and publishes one immutable
 * snapshot per feature. Feature code reads snapshots, never the spec. {@link #generation()} changes on
 * every reload so features can drop layouts cached against older settings.
 */
public final class ClientConfig {
    public static final ModConfigSpec SPEC;

    private static final SmallSections SMALL;
    private static final PickupSection PICKUP;
    private static final EffectsSection EFFECTS;
    private static final HealthSection HEALTH;

    private static volatile WarningSettings warnings = WarningSettings.DEFAULT;
    private static volatile PickupSettings pickup = PickupSettings.DEFAULT;
    private static volatile EffectSettings effects = EffectSettings.DEFAULT;
    private static volatile HealthSettings health = HealthSettings.DEFAULT;
    private static volatile EnchantmentSettings enchantments = EnchantmentSettings.DEFAULT;
    private static volatile FoodSettings food = FoodSettings.DEFAULT;
    private static volatile int generation;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SMALL = new SmallSections(builder);
        PICKUP = new PickupSection(builder);
        EFFECTS = new EffectsSection(builder);
        HEALTH = new HealthSection(builder);
        SPEC = builder.build();
    }

    private ClientConfig() {
    }

    public static WarningSettings warnings() {
        return warnings;
    }

    public static PickupSettings pickup() {
        return pickup;
    }

    public static EffectSettings effects() {
        return effects;
    }

    public static HealthSettings health() {
        return health;
    }

    public static EnchantmentSettings enchantments() {
        return enchantments;
    }

    public static FoodSettings food() {
        return food;
    }

    /** Increments on every reload. */
    public static int generation() {
        return generation;
    }

    /** Rebuilds every snapshot from the loaded spec (defaults until the file has loaded). */
    public static void reload() {
        if (SPEC.isLoaded()) {
            warnings = SMALL.warnings();
            enchantments = SMALL.enchantments();
            food = SMALL.food();
            pickup = PICKUP.read();
            effects = EFFECTS.read();
            health = HEALTH.read();
        }
        generation++;
    }

    public static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            reload();
        }
    }
}
