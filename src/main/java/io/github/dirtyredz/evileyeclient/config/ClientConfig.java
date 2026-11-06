package io.github.dirtyredz.evileyeclient.config;

import io.github.dirtyredz.evileyeclient.config.sections.ActionRailSection;
import io.github.dirtyredz.evileyeclient.config.sections.AdvancementsSection;
import io.github.dirtyredz.evileyeclient.config.sections.CosmeticArmorSection;
import io.github.dirtyredz.evileyeclient.config.sections.EffectsSection;
import io.github.dirtyredz.evileyeclient.config.sections.EquipmentSection;
import io.github.dirtyredz.evileyeclient.config.sections.FpsSection;
import io.github.dirtyredz.evileyeclient.config.sections.GesturesSection;
import io.github.dirtyredz.evileyeclient.config.sections.HealthSection;
import io.github.dirtyredz.evileyeclient.config.sections.MagnetSection;
import io.github.dirtyredz.evileyeclient.config.sections.PickupSection;
import io.github.dirtyredz.evileyeclient.config.sections.PlacementSection;
import io.github.dirtyredz.evileyeclient.config.sections.RefillSection;
import io.github.dirtyredz.evileyeclient.config.sections.TransferSection;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings;
import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorSettings;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentSettings;
import io.github.dirtyredz.evileyeclient.hud.food.FoodSettings;
import io.github.dirtyredz.evileyeclient.hud.health.HealthSettings;
import io.github.dirtyredz.evileyeclient.hud.magnet.MagnetSettings;
import io.github.dirtyredz.evileyeclient.inventory.recipebook.RecipeBookSettings;
import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.SidebarSettings;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings;
import io.github.dirtyredz.evileyeclient.screens.advancements.AdvancementSettings;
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
    private static final PlacementSection PLACEMENT;
    private static volatile io.github.dirtyredz.evileyeclient.placement.PlacementSettings placement = io.github.dirtyredz.evileyeclient.placement.PlacementSettings.DEFAULT;
    public static io.github.dirtyredz.evileyeclient.placement.PlacementSettings placement() { return placement; }
    private static final ActionRailSection ACTION_RAIL;
    private static volatile io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailSettings actionRail = io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailSettings.DEFAULT;
    public static io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailSettings actionRail() { return actionRail; }
    private static final RefillSection REFILL;
    private static final ModConfigSpec.BooleanValue SORTING;
    private static volatile boolean sorting = true;
    public static boolean sorting() { return sorting; }
    private static final TransferSection TRANSFER;
    private static volatile boolean transfers = true;
    private static volatile java.util.List<String> deniedTransferScreens = java.util.List.of();
    public static boolean transfers() { return transfers; }
    public static java.util.List<String> deniedTransferScreens() { return deniedTransferScreens; }
    private static volatile boolean autoRefill = true;
    public static boolean autoRefill() { return autoRefill; }

    private static final SmallSections SMALL;
    private static final PickupSection PICKUP;
    private static final EffectsSection EFFECTS;
    private static final HealthSection HEALTH;
    private static final AdvancementsSection ADVANCEMENTS;
    private static final GesturesSection GESTURES;
    private static final MagnetSection MAGNET;
    private static final FpsSection FPS;
    private static volatile io.github.dirtyredz.evileyeclient.hud.fps.FpsSettings fps=io.github.dirtyredz.evileyeclient.hud.fps.FpsSettings.DEFAULT;
    public static io.github.dirtyredz.evileyeclient.hud.fps.FpsSettings fps(){return fps;}
    private static final EquipmentSection EQUIPMENT;
    private static final CosmeticArmorSection COSMETIC_ARMOR;

    private static volatile WarningSettings warnings = WarningSettings.DEFAULT;
    private static volatile PickupSettings pickup = PickupSettings.DEFAULT;
    private static volatile EffectSettings effects = EffectSettings.DEFAULT;
    private static volatile HealthSettings health = HealthSettings.DEFAULT;
    private static volatile EnchantmentSettings enchantments = EnchantmentSettings.DEFAULT;
    private static volatile FoodSettings food = FoodSettings.DEFAULT;
    private static volatile RecipeBookSettings recipeBook = RecipeBookSettings.DEFAULT;
    private static volatile AdvancementSettings advancements = AdvancementSettings.DEFAULT;
    private static volatile GestureSettings gestures = GestureSettings.DEFAULT;
    private static volatile SidebarSettings sidebar = SidebarSettings.DEFAULT;
    private static volatile MagnetSettings magnet = MagnetSettings.DEFAULT;
    private static volatile EquipmentSettings equipment = EquipmentSettings.DEFAULT;
    private static volatile CosmeticArmorSettings cosmeticArmor = CosmeticArmorSettings.DEFAULT;
    private static volatile int generation;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("sorting");
        SORTING = builder.define("enabled", true);
        builder.pop();
        PLACEMENT = new PlacementSection(builder);
        ACTION_RAIL = new ActionRailSection(builder);
        REFILL = new RefillSection(builder);
        TRANSFER = new TransferSection(builder);
        SMALL = new SmallSections(builder);
        PICKUP = new PickupSection(builder);
        EFFECTS = new EffectsSection(builder);
        HEALTH = new HealthSection(builder);
        ADVANCEMENTS = new AdvancementsSection(builder);
        GESTURES = new GesturesSection(builder);
        MAGNET = new MagnetSection(builder);
        FPS = new FpsSection(builder);
        EQUIPMENT = new EquipmentSection(builder);
        COSMETIC_ARMOR = new CosmeticArmorSection(builder);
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

    public static RecipeBookSettings recipeBook() {
        return recipeBook;
    }

    public static AdvancementSettings advancements() {
        return advancements;
    }

    public static GestureSettings gestures() {
        return gestures;
    }

    public static SidebarSettings sidebar() {
        return sidebar;
    }

    public static MagnetSettings magnet() {
        return magnet;
    }

    public static EquipmentSettings equipment() {
        return equipment;
    }

    public static CosmeticArmorSettings cosmeticArmor() {
        return cosmeticArmor;
    }

    /** Saves the local cosmetic display switch (the equipment panel's Visibility editor) and republishes it. */
    public static void setShowCosmeticArmor(boolean value) {
        if (SPEC.isLoaded()) {
            COSMETIC_ARMOR.setShowCosmetics(value);
            SPEC.save();
        }
        cosmeticArmor = new CosmeticArmorSettings(value);
    }

    /** Increments on every reload. */
    public static int generation() {
        return generation;
    }

    /** Rebuilds every snapshot from the loaded spec (defaults until the file has loaded). */
    public static void reload() {
        if (SPEC.isLoaded()) {
            placement = PLACEMENT.read();
            actionRail = ACTION_RAIL.read();
            sorting = SORTING.get();
            autoRefill = REFILL.enabled();
            transfers = TRANSFER.enabled();
            deniedTransferScreens = TRANSFER.deniedScreens();
            warnings = SMALL.warnings();
            enchantments = SMALL.enchantments();
            food = SMALL.food();
            recipeBook = SMALL.recipeBook();
            sidebar = SMALL.sidebar();
            pickup = PICKUP.read();
            effects = EFFECTS.read();
            health = HEALTH.read();
            advancements = ADVANCEMENTS.read();
            gestures = GESTURES.read();
            magnet = MAGNET.read();
            fps = FPS.read();
            equipment = EQUIPMENT.read();
            cosmeticArmor = COSMETIC_ARMOR.read();
        }
        generation++;
    }

    public static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            reload();
        }
    }
}
