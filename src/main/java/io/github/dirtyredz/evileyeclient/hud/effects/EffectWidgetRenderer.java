package io.github.dirtyredz.evileyeclient.hud.effects;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.AmplifierCorner;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.WidgetStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Draws one effect widget: background, icon, duration and amplifier. */
final class EffectWidgetRenderer {
    private static final ResourceLocation BACKGROUND = EvilEyeClient.id("textures/gui/effect_widgets.png");
    private static final ResourceLocation DIGITS = EvilEyeClient.id("textures/gui/tiny_numbers.png");

    private EffectWidgetRenderer() {
    }

    /**
     * @param host the HUD ({@link Gui}) or the screen showing the widget, for mods' custom effect icons
     */
    static void draw(GuiGraphics graphics, Object host, WidgetType type, WidgetStyle style, double alpha, double scale,
                     int x, int y, MobEffectInstance effect) {
        Minecraft minecraft = Minecraft.getInstance();
        float factor = (float) (scale / 4.0);
        RenderSystem.enableBlend();
        graphics.pose().pushPose();
        if (factor != 1F) {
            graphics.pose().scale(factor, factor, 1F);
            x = (int) (x / factor);
            y = (int) (y / factor);
        }
        background(graphics, type, style, alpha, x, y, effect);
        boolean hideDuration = !style.ambientDuration() && effect.isAmbient();
        icon(graphics, host, type, style, alpha, x, y, effect, hideDuration, minecraft);
        if (!hideDuration) {
            duration(graphics, minecraft.font, type, style, alpha, x, y, effect);
        }
        amplifier(graphics, type, style, alpha, x, y, effect);
        graphics.pose().popPose();
    }

    private static void background(GuiGraphics graphics, WidgetType type, WidgetStyle style, double alpha, int x, int y,
                                   MobEffectInstance effect) {
        int variant = style.ambientBorder() && effect.isAmbient() ? 1
                : style.qualityBorder() ? (effect.getEffect().value().isBeneficial() ? 2 : 3) : 0;
        RenderSystem.setShaderColor(1F, 1F, 1F, (float) alpha);
        graphics.blit(BACKGROUND, x, y, type.textureX(), variant * WidgetType.VARIANT_HEIGHT, type.width(), type.height(), 256, 256);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    private static void icon(GuiGraphics graphics, Object host, WidgetType type, WidgetStyle style, double alpha, int x,
                             int y, MobEffectInstance effect, boolean hideDuration, Minecraft minecraft) {
        float blink = style.blinking()
                ? EffectWidgetMath.blink(effect.getDuration(), effect.isAmbient(), effect.isInfiniteDuration()) : 1F;
        IClientMobEffectExtensions extensions = IClientMobEffectExtensions.of(effect);
        boolean custom = host instanceof EffectRenderingInventoryScreen<?> screen
                ? extensions.renderInventoryIcon(effect, screen, graphics, x, y, 0)
                : host instanceof Gui gui && extensions.renderGuiIcon(effect, gui, graphics, x, y, 0F, blink * (float) alpha);
        if (custom) {
            return;
        }
        TextureAtlasSprite sprite = minecraft.getMobEffectTextures().get(effect.getEffect());
        RenderSystem.setShaderColor(1F, 1F, 1F, blink * (float) alpha);
        graphics.blit(x + type.spriteX(), y + type.spriteY(hideDuration), 0, 18, 18, sprite);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    private static void duration(GuiGraphics graphics, Font font, WidgetType type, WidgetStyle style, double alpha, int x,
                                 int y, MobEffectInstance effect) {
        String text;
        if (effect.isInfiniteDuration() || effect.getDuration() >= EffectWidgetMath.LONG_DURATION) {
            if (style.hideInfiniteDuration()) {
                return;
            }
            text = EffectWidgetMath.INFINITY;
        } else {
            text = type.alwaysCompactDuration() || style.compactDuration()
                    ? EffectWidgetMath.shortClock(effect.getDuration()) : EffectWidgetMath.clock(effect.getDuration());
        }
        int a = (int) (alpha * 255.0) << 24;
        int color = color(style.durationColor(), effect);
        int tx = x + type.width() / 2 - font.width(text) / 2;
        int ty = y + type.durationY();
        graphics.drawString(font, text, tx - 1, ty, a, false);
        graphics.drawString(font, text, tx + 1, ty, a, false);
        graphics.drawString(font, text, tx, ty - 1, a, false);
        graphics.drawString(font, text, tx, ty + 1, a, false);
        graphics.drawString(font, text, tx, ty, a | color, false);
    }

    private static void amplifier(GuiGraphics graphics, WidgetType type, WidgetStyle style, double alpha, int x, int y,
                                  MobEffectInstance effect) {
        int level = effect.getAmplifier();
        // Levels II to IX get a digit; level I needs none and the digit sheet has no "10".
        if (style.amplifier() == AmplifierCorner.NONE || level < 1 || level > 8) {
            return;
        }
        int u = 4 * (level + 1);
        int ox = x + (style.amplifier() == AmplifierCorner.TOP_LEFT ? 3 : type.width() - 3 - 3);
        int oy = y + 2;
        RenderSystem.setShaderColor(0F, 0F, 0F, (float) alpha);
        graphics.blit(DIGITS, ox - 1, oy, u, 0, 3, 5, 64, 8);
        graphics.blit(DIGITS, ox + 1, oy, u, 0, 3, 5, 64, 8);
        graphics.blit(DIGITS, ox, oy - 1, u, 0, 3, 5, 64, 8);
        graphics.blit(DIGITS, ox, oy + 1, u, 0, 3, 5, 64, 8);
        int rgb = color(style.amplifierColor(), effect);
        RenderSystem.setShaderColor((rgb >> 16 & 0xFF) / 255F, (rgb >> 8 & 0xFF) / 255F, (rgb & 0xFF) / 255F, (float) alpha);
        graphics.blit(DIGITS, ox, oy, u, 0, 3, 5, 64, 8);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    private static int color(int configured, MobEffectInstance effect) {
        return configured == EffectSettings.EFFECT_COLOR
                ? EffectWidgetMath.readable(PotionContents.getColor(Set.of(effect)))
                : configured;
    }

    /** Name with potency, optional remaining time, then the description line if a translation exists. */
    static List<Component> tooltip(MobEffectInstance effect, boolean withDuration) {
        List<Component> lines = new ArrayList<>(2);
        MutableComponent name = effect.getEffect().value().getDisplayName().copy();
        int amplifier = effect.getAmplifier();
        String potency = "potion.potency." + amplifier;
        if (amplifier > 0 && (amplifier <= 5 || Language.getInstance().has(potency))) {
            name.append(CommonComponents.SPACE).append(Component.translatable(potency));
        }
        if (withDuration && !effect.isInfiniteDuration()) {
            name.append(CommonComponents.SPACE).append(
                    Component.literal("(" + EffectWidgetMath.clock(effect.getDuration()) + ")").withStyle(ChatFormatting.GRAY));
        }
        lines.add(name);
        String id = effect.getEffect().value().getDescriptionId();
        for (String key : new String[]{id + ".desc", id + ".description", "description." + id}) {
            if (Language.getInstance().has(key)) {
                lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
                break;
            }
        }
        return lines;
    }
}
