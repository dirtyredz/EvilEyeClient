package io.github.dirtyredz.evileyeclient.hud.food;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.health.HealthHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Food layers around the vanilla hunger and health bars: saturation over the hunger bar, an exhaustion
 * bar behind it, and flashing previews of what held food restores (hunger, saturation, health). Layer
 * ids and stacking follow AppleSkin so other HUD mods find the same order.
 */
public final class FoodHud {
    /** AppleSkin's sheet: saturation frames at y 0, the exhaustion bar at y 18 (resource packs re-skin it). */
    public static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("appleskin", "textures/icons.png");
    private static final ResourceLocation FOOD_EMPTY = ResourceLocation.withDefaultNamespace("hud/food_empty");
    private static final ResourceLocation FOOD_HALF = ResourceLocation.withDefaultNamespace("hud/food_half");
    private static final ResourceLocation FOOD_FULL = ResourceLocation.withDefaultNamespace("hud/food_full");
    private static final ResourceLocation FOOD_EMPTY_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_empty_hunger");
    private static final ResourceLocation FOOD_HALF_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_half_hunger");
    private static final ResourceLocation FOOD_FULL_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_full_hunger");

    static final FlashAlpha FLASH = new FlashAlpha();
    private static final RandomSource RANDOM = RandomSource.create();
    private static final int[] FOOD_JITTER = new int[10];
    private static int jitterTick = Integer.MIN_VALUE;
    private static int healthOffset;
    private static int foodOffset;

    private FoodHud() {
    }

    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.PLAYER_HEALTH, EvilEyeClient.id("health_offset"),
                (graphics, delta) -> healthOffset = Minecraft.getInstance().gui.leftHeight);
        event.registerBelow(VanillaGuiLayers.FOOD_LEVEL, EvilEyeClient.id("food_offset"),
                (graphics, delta) -> foodOffset = Minecraft.getInstance().gui.rightHeight);
        event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, EvilEyeClient.id("health_restored"), FoodHud::healthPreview);
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, EvilEyeClient.id("hunger_restored"), FoodHud::hungerPreview);
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, EvilEyeClient.id("saturation_level"), FoodHud::saturation);
        event.registerBelow(VanillaGuiLayers.FOOD_LEVEL, EvilEyeClient.id("exhaustion_level"), FoodHud::exhaustion);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        FLASH.tick();
    }

    /** Base visibility shared by every food layer. */
    static Player player() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()
                || minecraft.player == null) {
            return null;
        }
        Player player = minecraft.player;
        // A mount's health bar replaces the hunger bar.
        return player.getVehicle() != null && player.getVehicle().showVehicleHealth() ? null : player;
    }

    private static HeldFood.Result held(Player player) {
        HeldFood.Result result = HeldFood.get(player, Minecraft.getInstance().gui.getGuiTicks(), ClientConfig.food().offhand());
        if (result == null) {
            FLASH.reset();
        }
        return result;
    }

    private static void healthPreview(GuiGraphics graphics, DeltaTracker delta) {
        Player player = player();
        FoodSettings settings = ClientConfig.food();
        if (player == null || !settings.healthPreview() || player.level().getDifficulty() == Difficulty.PEACEFUL
                || player.getFoodData().getFoodLevel() >= 18 || player.hasEffect(MobEffects.POISON)
                || player.hasEffect(MobEffects.WITHER) || player.hasEffect(MobEffects.REGENERATION)
                || HealthHud.statusActive(player) || player.getMaxHealth() + player.getAbsorptionAmount() <= 0F) {
            return;
        }
        HeldFood.Result food = held(player);
        if (food == null || !player.isHurt()) {
            return;
        }
        FoodData data = player.getFoodData();
        float gain = FoodMath.healthFromFood(data.getFoodLevel(), FoodSnapshotState.saturation(player),
                FoodSnapshotState.known() ? FoodSnapshotState.exhaustion() : 0F, food.food().nutrition(),
                food.food().saturation(), player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION),
                food.regenTicks(), food.regenAmplifier());
        float current = player.getHealth();
        float modified = Math.min(current + gain, player.getMaxHealth());
        if (modified <= current) {
            return;
        }
        int left = graphics.guiWidth() / 2 - 91;
        int top = graphics.guiHeight() - healthOffset;
        HealthHud.drawPreview(graphics, player, left, top, Mth.ceil(current), Mth.ceil(modified), FLASH.alpha(settings.maxFlashAlpha()));
    }

    private static void hungerPreview(GuiGraphics graphics, DeltaTracker delta) {
        Player player = player();
        FoodSettings settings = ClientConfig.food();
        if (player == null || !settings.hungerPreview()) {
            return;
        }
        HeldFood.Result food = held(player);
        if (food == null || food.food().nutrition() <= 0) {
            return;
        }
        int level = player.getFoodData().getFoodLevel();
        int modified = Math.max(0, Math.min(20, level + food.food().nutrition()));
        int right = graphics.guiWidth() / 2 + 91;
        int top = graphics.guiHeight() - foodOffset;
        float alpha = FLASH.alpha(settings.maxFlashAlpha());
        boolean rotten = food.rotten();
        jitter(player, settings);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (int i = Math.max(0, level / 2); i < (modified + 1) / 2; i++) {
            int x = right - i * 8 - 9;
            int y = top + FOOD_JITTER[i];
            RenderSystem.setShaderColor(1F, 1F, 1F, alpha * 0.25F);
            graphics.blitSprite(rotten ? FOOD_EMPTY_HUNGER : FOOD_EMPTY, x, y, 9, 9);
            RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
            boolean half = i * 2 + 1 == modified;
            graphics.blitSprite(rotten ? (half ? FOOD_HALF_HUNGER : FOOD_FULL_HUNGER) : (half ? FOOD_HALF : FOOD_FULL), x, y, 9, 9);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    private static void saturation(GuiGraphics graphics, DeltaTracker delta) {
        Player player = player();
        FoodSettings settings = ClientConfig.food();
        if (player == null || !settings.saturationOverlay()) {
            return;
        }
        float saturation = FoodSnapshotState.saturation(player);
        int right = graphics.guiWidth() / 2 + 91;
        int top = graphics.guiHeight() - foodOffset;
        jitter(player, settings);
        drawSaturation(graphics, saturation, 0F, right, top, 1F);
        if (settings.hungerPreview()) {
            HeldFood.Result food = held(player);
            if (food != null) {
                float gained = FoodMath.saturationGain(player.getFoodData().getFoodLevel(), saturation,
                        food.food().nutrition(), food.food().saturation());
                drawSaturation(graphics, saturation, gained, right, top, FLASH.alpha(settings.maxFlashAlpha()));
            }
        }
    }

    private static void drawSaturation(GuiGraphics graphics, float saturation, float gained, int right, int top, float alpha) {
        if (saturation + gained < 0F) {
            return;
        }
        float modified = Math.max(0F, Math.min(saturation + gained, 20F));
        int start = gained != 0F ? (int) Math.max(saturation / 2F, 0F) : 0;
        int end = (int) Math.ceil(modified / 2F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
        for (int i = start; i < end && i < 10; i++) {
            int frame = FoodMath.saturationFrame(modified, i);
            int u = frame < 0 ? 0 : frame * 9;
            graphics.blit(ICONS, right - i * 8 - 9, top + FOOD_JITTER[i], u, 0, 9, 9);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    private static void exhaustion(GuiGraphics graphics, DeltaTracker delta) {
        Player player = player();
        if (player == null || !ClientConfig.food().exhaustionUnderlay() || !FoodSnapshotState.known()) {
            return;
        }
        float ratio = Math.min(1F, Math.max(0F, FoodSnapshotState.exhaustion() / FoodMath.MAX_EXHAUSTION));
        int width = (int) (ratio * 81F);
        int right = graphics.guiWidth() / 2 + 91;
        int top = graphics.guiHeight() - foodOffset;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, 0.75F);
        graphics.blit(ICONS, right - width, top, 81 - width, 18, width, 9);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    /** The vanilla hunger-bar shake (when saturation is empty), recomputed once per GUI tick. */
    private static void jitter(Player player, FoodSettings settings) {
        int tick = Minecraft.getInstance().gui.getGuiTicks();
        if (tick == jitterTick) {
            return;
        }
        jitterTick = tick;
        FoodData data = player.getFoodData();
        boolean shake = settings.vanillaAnimation() && FoodSnapshotState.saturation(player) <= 0F
                && tick % (data.getFoodLevel() * 3 + 1) == 0;
        RANDOM.setSeed(tick * 312871L);
        for (int i = 0; i < FOOD_JITTER.length; i++) {
            FOOD_JITTER[i] = shake ? RANDOM.nextInt(3) - 1 : 0;
        }
    }
}
