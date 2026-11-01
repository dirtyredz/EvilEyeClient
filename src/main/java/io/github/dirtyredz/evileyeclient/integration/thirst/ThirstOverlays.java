package io.github.dirtyredz.evileyeclient.integration.thirst;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ghen.thirst.api.ThirstHelper;
import dev.ghen.thirst.foundation.common.capability.IThirst;
import dev.ghen.thirst.foundation.common.capability.ModAttachment;
import dev.ghen.thirst.foundation.gui.ThirstBarRenderer;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.food.FlashAlpha;
import io.github.dirtyredz.evileyeclient.hud.food.FoodMath;
import io.github.dirtyredz.evileyeclient.hud.food.FoodSettings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Thirst Was Taken only draws its quenched overlay, drink preview, thirst exhaustion bar and drink
 * tooltips when AppleSkin is installed (they extend AppleSkin's classes). This adapter draws the same
 * things with Thirst's own textures and this mod's food settings, so removing AppleSkin keeps them.
 * Loaded only when Thirst is present.
 */
public final class ThirstOverlays {
    public static final String MOD_ID = "thirst";
    /** Thirst's AppleSkin-layout sheet: quenched frames at y 0, exhaustion bar at y 18, tooltip gems at y 27/34. */
    static final ResourceLocation THIRST_APPLESKIN_ICONS = ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/gui/appleskin_icons.png");
    /** Thirst's droplets, 25x9: empty at u 0, half at u 8, full at u 16. */
    static final ResourceLocation THIRST_ICONS = ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/gui/thirst_icons.png");

    private static final RandomSource RANDOM = RandomSource.create();
    /** Thirst previews flash on their own cycle (held drinks are often not food). */
    private static final FlashAlpha FLASH = new FlashAlpha();
    private static int barOffset;

    private ThirstOverlays() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(RegisterGuiLayersEvent.class, ThirstOverlays::registerLayers);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> FLASH.tick());
        ThirstTooltips.init(modBus);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.FOOD_LEVEL, EvilEyeClient.id("thirst_exhaustion"), ThirstOverlays::exhaustion);
        event.registerAboveAll(EvilEyeClient.id("thirst_quenched"), ThirstOverlays::quenched);
    }

    private static Player player() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !player.isAlive() || player.getVehicle() instanceof LivingEntity || minecraft.options.hideGui
                || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()
                || !(minecraft.getCameraEntity() instanceof Player) || Boolean.TRUE.equals(ThirstBarRenderer.cancelRender)) {
            return null;
        }
        return player;
    }

    private static int right(GuiGraphics graphics) {
        return graphics.guiWidth() / 2 + 91 + dev.ghen.thirst.foundation.config.ClientConfig.THIRST_BAR_X_OFFSET.get();
    }

    private static int top(GuiGraphics graphics) {
        return graphics.guiHeight() - barOffset + dev.ghen.thirst.foundation.config.ClientConfig.THIRST_BAR_Y_OFFSET.get();
    }

    /** Below the food layer: remembers where the thirst bar (one row above hunger) goes, draws exhaustion. */
    private static void exhaustion(GuiGraphics graphics, DeltaTracker delta) {
        barOffset = Minecraft.getInstance().gui.rightHeight + 10;
        Player player = player();
        if (player == null || !ClientConfig.food().exhaustionUnderlay()) {
            return;
        }
        IThirst thirst = player.getData(ModAttachment.PLAYER_THIRST);
        float ratio = Math.min(1F, Math.max(0F, thirst.getExhaustion() / FoodMath.MAX_EXHAUSTION));
        int width = (int) (ratio * 81F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, 0.75F);
        graphics.blit(THIRST_APPLESKIN_ICONS, right(graphics) - width, top(graphics), 81 - width, 18, width, 9);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    private static void quenched(GuiGraphics graphics, DeltaTracker delta) {
        Player player = player();
        if (player == null) {
            return;
        }
        FoodSettings settings = ClientConfig.food();
        IThirst thirst = player.getData(ModAttachment.PLAYER_THIRST);
        int right = right(graphics);
        int top = top(graphics);
        int[] jitter = jitter(thirst);
        if (settings.saturationOverlay()) {
            drawQuench(graphics, 0F, thirst.getQuenched(), right, top, jitter, 1F);
        }
        if (!settings.hungerPreview()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (settings.offhand() && !ThirstHelper.itemRestoresThirst(held)) {
            held = player.getOffhandItem();
        }
        if (held.isEmpty() || !ThirstHelper.itemRestoresThirst(held)) {
            FLASH.reset();
            return;
        }
        float alpha = FLASH.alpha(settings.maxFlashAlpha());
        if (thirst.getThirst() < 20) {
            drawThirstPreview(graphics, ThirstHelper.getThirst(held), thirst.getThirst(), right, top, jitter, alpha);
        }
        if (!ThirstHelper.isFood(held) || player.getFoodData().getFoodLevel() < 20) {
            drawQuench(graphics, ThirstHelper.getQuenched(held), thirst.getQuenched(), right, top, jitter, alpha);
        }
    }

    private static int[] jitter(IThirst thirst) {
        int ticks = Minecraft.getInstance().gui.getGuiTicks();
        boolean shake = thirst.getQuenched() <= 0 && ticks % (thirst.getThirst() * 3 + 1) == 0;
        int[] offsets = new int[10];
        for (int i = 0; i < offsets.length; i++) {
            offsets[i] = shake ? RANDOM.nextInt(3) - 1 : 0;
        }
        return offsets;
    }

    private static void drawQuench(GuiGraphics graphics, float gained, float level, int right, int top, int[] jitter, float alpha) {
        if (level + gained < 0F) {
            return;
        }
        float modified = Math.max(0F, Math.min(level + gained, 20F));
        int start = gained != 0F ? (int) Math.max(level / 2F, 0F) : 0;
        int end = (int) Math.ceil(modified / 2F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
        for (int i = start; i < end && i < 10; i++) {
            int frame = FoodMath.saturationFrame(modified, i);
            graphics.blit(THIRST_APPLESKIN_ICONS, right - i * 8 - 9, top + jitter[i], frame < 0 ? 0 : frame * 9, 0, 9, 9);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    private static void drawThirstPreview(GuiGraphics graphics, int restored, int level, int right, int top, int[] jitter, float alpha) {
        if (restored <= 0) {
            return;
        }
        int modified = Math.max(0, Math.min(20, level + restored));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
        for (int i = Math.max(0, level / 2); i < (modified + 1) / 2; i++) {
            float u = i * 2 + 1 == modified ? 8F : 16F;
            graphics.blit(THIRST_ICONS, right - i * 8 - 9, top + jitter[i], u, 0F, 9, 9, 25, 9);
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }
}
