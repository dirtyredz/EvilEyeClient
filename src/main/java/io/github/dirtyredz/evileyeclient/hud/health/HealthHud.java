package io.github.dirtyredz.evileyeclient.hud.health;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.health.HeartLayout.HeartIcon;
import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Drawing;
import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Status;
import io.github.dirtyredz.evileyeclient.hud.health.atlas.TintedHeartSource;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.List;

/**
 * Draws the player's hearts in place of the vanilla health layer: coloured rows above 20 health,
 * coloured absorption, poisoned/withered/frozen palettes, the vanilla blink, regeneration wave and
 * low-health shake. The heart layout is recomputed only when health, maximum, absorption, status,
 * hardcore or the palette changes.
 */
public final class HealthHud {
    private static final ResourceLocation[] CONTAINER_FULL = {
            ResourceLocation.withDefaultNamespace("hud/heart/container"),
            ResourceLocation.withDefaultNamespace("hud/heart/container_blinking"),
            ResourceLocation.withDefaultNamespace("hud/heart/container_hardcore"),
            ResourceLocation.withDefaultNamespace("hud/heart/container_hardcore_blinking")};
    private static final ResourceLocation[] CONTAINER_HALF = {
            TintedHeartSource.halfContainer("container"),
            TintedHeartSource.halfContainer("container_blinking"),
            TintedHeartSource.halfContainer("container_hardcore"),
            TintedHeartSource.halfContainer("container_hardcore_blinking")};

    private static final RandomSource RANDOM = RandomSource.create();
    private static long lastHealthTime;
    private static long blinkUntil;
    private static int displayHealth;
    private static int lastHealth;

    private static Palettes palettes;
    private static HeartIcon[] hearts;
    private static long layoutKey = Long.MIN_VALUE;

    private HealthHud() {
    }

    /** The drawings currently in use. */
    private record Palettes(int generation, List<Drawing> health, List<Drawing> absorption,
                            List<Drawing>[] statusHealth, List<Drawing>[] statusAbsorption) {
    }

    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()
                || !(minecraft.getCameraEntity() instanceof Player player)) {
            return;
        }
        event.setCanceled(true);
        minecraft.getProfiler().push("health");
        render(event.getGuiGraphics(), minecraft, player);
        minecraft.getProfiler().pop();
    }

    private static void render(GuiGraphics graphics, Minecraft minecraft, Player player) {
        int absorption = Mth.ceil(player.getAbsorptionAmount());
        int health = Mth.ceil(player.getHealth());
        long tick = minecraft.gui.getGuiTicks();
        boolean blinking = blinkUntil > tick && (blinkUntil - tick) / 3L % 2L == 1L;
        if (health < lastHealth && player.invulnerableTime > 0) {
            lastHealthTime = Util.getMillis();
            blinkUntil = tick + 20L;
        } else if (health > lastHealth && player.invulnerableTime > 0) {
            lastHealthTime = Util.getMillis();
            blinkUntil = tick + 10L;
        }
        if (Util.getMillis() - lastHealthTime > 1000L) {
            displayHealth = health;
            lastHealthTime = Util.getMillis();
        }
        lastHealth = health;
        int maxHealth = Mth.ceil(Math.max((float) player.getAttributeValue(Attributes.MAX_HEALTH), Math.max(displayHealth, health)));

        int left = graphics.guiWidth() / 2 - 91;
        int top = graphics.guiHeight() - minecraft.gui.leftHeight;
        minecraft.gui.leftHeight += 10 + (HeartLayout.secondRow(maxHealth, absorption) ? 10 : 0);

        Status status = status(player);
        boolean hardcore = player.level().getLevelData().isHardcore();
        Palettes p = palettes();
        List<Drawing> healthDrawings = status == Status.NORMAL ? p.health() : p.statusHealth()[status.ordinal()];
        List<Drawing> absorbDrawings = status == Status.NORMAL ? p.absorption() : p.statusAbsorption()[status.ordinal()];
        long key = (((long) health * 4096 + maxHealth) * 4096 + absorption) * 8 + status.ordinal();
        key = key * 31 + p.generation();
        if (hearts == null || key != layoutKey) {
            hearts = HeartLayout.hearts(health, maxHealth, absorption, healthDrawings.size(), absorbDrawings.size());
            layoutKey = key;
        }

        RANDOM.setSeed(tick * 312871L);
        int healthHearts = Mth.ceil(Math.min(maxHealth, 20) / 2.0);
        int displayHearts = Mth.ceil(Math.min(displayHealth, 20) / 2.0);
        int regen = player.hasEffect(MobEffects.REGENERATION) ? (int) (tick % Mth.ceil(Math.min(maxHealth, 20) + 5.0F)) : -1;
        boolean shake = health + absorption <= 4;
        RenderSystem.enableBlend();
        for (int i = 0; i < hearts.length; i++) {
            int x = left + i % 10 * 8;
            int y = top - (i > 9 ? 10 : 0);
            if (shake) {
                y += RANDOM.nextInt(2);
            }
            HeartIcon icon = hearts[i];
            if (icon == null) {
                continue;
            }
            if (i < healthHearts && i == regen) {
                y -= 2;
            }
            draw(graphics, icon, healthDrawings, absorbDrawings, x, y, hardcore, blinking, blinking && i < displayHearts);
        }
        RenderSystem.disableBlend();
    }

    /**
     * Food preview: the hearts eating would restore, at {@code alpha}, on top of the drawn health bar.
     * Uses the same palette and shake as the bar so the preview lines up.
     */
    public static void drawPreview(GuiGraphics graphics, Player player, int left, int top, int health, int modified, float alpha) {
        Minecraft minecraft = Minecraft.getInstance();
        int absorption = Mth.ceil(player.getAbsorptionAmount());
        List<Drawing> drawings = palettes().health();
        HeartIcon[] preview = HeartLayout.preview(health, modified, drawings.size());
        boolean hardcore = player.level().getLevelData().isHardcore();
        RandomSource random = RandomSource.create(minecraft.gui.getGuiTicks() * 312871L);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
        for (int i = 0; i < preview.length; i++) {
            int x = left + i % 10 * 8;
            int y = top - (i > 9 ? 10 : 0);
            if (health + absorption <= 4) {
                y += random.nextInt(2);
            }
            if (preview[i] != null) {
                draw(graphics, preview[i], drawings, drawings, x, y, hardcore, false, false);
            }
        }
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    /** Whether hearts currently show a status palette (food previews are skipped then). */
    public static boolean statusActive(Player player) {
        return status(player) != Status.NORMAL;
    }

    private static void draw(GuiGraphics graphics, HeartIcon icon, List<Drawing> health, List<Drawing> absorption,
                             int x, int y, boolean hardcore, boolean blinkContainer, boolean blinkHeart) {
        if (icon.under() != null) {
            draw(graphics, icon.under(), health, absorption, x, y, hardcore, blinkContainer, blinkHeart);
        }
        ResourceLocation sprite;
        if (icon.container()) {
            int variant = (hardcore ? 2 : 0) + (blinkContainer ? 1 : 0);
            sprite = icon.half() && inAtlas(CONTAINER_HALF[variant]) ? CONTAINER_HALF[variant] : CONTAINER_FULL[variant];
        } else {
            List<Drawing> drawings = icon.health() ? health : absorption;
            Drawing drawing = drawings.get(icon.drawing() % drawings.size());
            sprite = drawing.sprite(icon.half(), hardcore, blinkHeart);
            if (!inAtlas(sprite)) {
                sprite = drawing.fallback(icon.half(), hardcore, blinkHeart);
            }
        }
        graphics.blitSprite(sprite, x, y, 9, 9);
    }

    /** Whether the GUI atlas holds this sprite (a derived tint is absent when its base sprite failed to load). */
    private static boolean inAtlas(ResourceLocation sprite) {
        return !MissingTextureAtlasSprite.getLocation().equals(
                Minecraft.getInstance().getGuiSprites().getSprite(sprite).contents().name());
    }

    /** Vanilla's priority: poison, then wither, then freezing. */
    private static Status status(Player player) {
        if (player.hasEffect(MobEffects.POISON)) {
            return Status.POISONED;
        }
        if (player.hasEffect(MobEffects.WITHER)) {
            return Status.WITHERED;
        }
        return player.isFullyFrozen() ? Status.FROZEN : Status.NORMAL;
    }

    @SuppressWarnings("unchecked")
    private static Palettes palettes() {
        int generation = ClientConfig.generation();
        if (palettes == null || palettes.generation() != generation) {
            HealthSettings settings = ClientConfig.health();
            List<Drawing>[] statusHealth = new List[Status.values().length];
            List<Drawing>[] statusAbsorption = new List[Status.values().length];
            for (Status status : Status.values()) {
                statusHealth[status.ordinal()] = HeartSprites.status(settings.health(), true, status);
                statusAbsorption[status.ordinal()] = HeartSprites.status(settings.absorption(), false, status);
            }
            palettes = new Palettes(generation, HeartSprites.rows(settings.health(), true),
                    HeartSprites.rows(settings.absorption(), false), statusHealth, statusAbsorption);
        }
        return palettes;
    }
}
