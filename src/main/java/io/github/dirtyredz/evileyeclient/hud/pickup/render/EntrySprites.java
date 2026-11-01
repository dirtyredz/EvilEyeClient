package io.github.dirtyredz.evileyeclient.hud.pickup.render;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupSettings.EntryBackground;
import io.github.dirtyredz.evileyeclient.hud.pickup.PickupVisual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.Util;

/** Per-entry drawing: the item or orb sprite, its amount decoration and the optional backdrop. */
public final class EntrySprites {
    private static final ResourceLocation ORB = ResourceLocation.withDefaultNamespace("textures/entity/experience_orb.png");
    /** Orb size thresholds of the vanilla orb texture frames. */
    private static final int[] ORB_STEPS = {3, 7, 17, 37, 73, 149, 307, 617, 1237, 2477};
    /** Above this, fading items go through the off-screen buffer; at or below, they are hidden. */
    private static final float MIN_VISIBLE = 0.02F;

    private EntrySprites() {
    }

    public static void sprite(GuiGraphics graphics, Font font, PickupVisual visual, int amount, PickupSettings settings,
                              int x, int y, float alpha) {
        if (alpha <= MIN_VISIBLE) {
            return;
        }
        Runnable draw = switch (visual) {
            case PickupVisual.Item item -> () -> {
                graphics.renderItem(item.stack(), x, y);
                if (settings.amount().sprite() && (amount > 1 || settings.singleCount())) {
                    amountDecoration(graphics, font, amount, x, y);
                }
            };
            case PickupVisual.Experience ignored -> () -> orb(graphics, amount, x, y);
        };
        if (alpha >= 0.999F) {
            draw.run();
        } else {
            FadeBuffer.drawFaded(graphics, alpha, draw);
        }
    }

    /** The item count in the slot's corner, shortened (1K, 2M) and shrunk to fit 16 pixels. */
    private static void amountDecoration(GuiGraphics graphics, Font font, int amount, int x, int y) {
        String text = shorten(amount);
        float scale = Math.min(1F, 16F / font.width(text));
        graphics.pose().pushPose();
        graphics.pose().translate(0F, 0F, 200F);
        graphics.pose().scale(scale, scale, 1F);
        float tx = (x + 17) / scale - font.width(text);
        float ty = (y + 18) / scale - 9F;
        graphics.drawString(font, text, (int) tx, (int) ty, 0xFFFFFF, true);
        graphics.pose().popPose();
    }

    static String shorten(int value) {
        if (value >= 1_000_000_000) {
            return value / 1_000_000_000 + "B";
        }
        if (value >= 1_000_000) {
            return value / 1_000_000 + "M";
        }
        if (value >= 1_000) {
            return value / 1_000 + "K";
        }
        return Integer.toString(value);
    }

    /** The vanilla orb frame for this much experience, in the vanilla shimmering green-yellow. */
    private static void orb(GuiGraphics graphics, int amount, int x, int y) {
        int frame = 0;
        while (frame < ORB_STEPS.length && amount >= ORB_STEPS[frame]) {
            frame++;
        }
        float phase = (int) (Util.getMillis() % 1_000_000L / 50L) / 4F;
        float red = (Mth.sin(phase) + 1F) * 0.5F;
        float blue = (Mth.sin(phase + (float) (Math.PI * 4.0 / 3.0)) + 1F) * 0.1F;
        RenderSystem.setShaderColor(red, 1F, blue, 1F);
        graphics.blit(ORB, x, y, frame % 4 * 16, frame / 4 * 16, 16, 16, 64, 64);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    public static void background(GuiGraphics graphics, EntryBackground mode, int x, int y, int width, float fade,
                                  boolean spriteAmount) {
        switch (mode) {
            case NONE -> {
            }
            case CHAT -> {
                double opacity = Minecraft.getInstance().options.textBackgroundOpacity().get();
                int alpha = (int) (opacity * (1F - fade) * 255.0) << 24 & 0xFF000000;
                graphics.fill(x - 3, y, x + width + 5, y + 16 + (spriteAmount ? 1 : 0), alpha);
            }
            case TOOLTIP -> tooltip(graphics, x, y + 3, width, 9, (int) ((1F - fade) * 255F));
        }
    }

    /** A tooltip-style frame: dark body, purple gradient border. */
    private static void tooltip(GuiGraphics graphics, int x, int y, int width, int height, int alpha) {
        int body = withAlpha(0xF0100010, alpha);
        int top = withAlpha(0x505000FF, alpha);
        int bottom = withAlpha(0x5028007F, alpha);
        graphics.fill(x - 3, y - 4, x + width + 3, y - 3, body);
        graphics.fill(x - 3, y + height + 3, x + width + 3, y + height + 4, body);
        graphics.fill(x - 3, y - 3, x + width + 3, y + height + 3, body);
        graphics.fill(x - 4, y - 3, x - 3, y + height + 3, body);
        graphics.fill(x + width + 3, y - 3, x + width + 4, y + height + 3, body);
        graphics.fillGradient(x - 3, y - 2, x - 2, y + height + 2, top, bottom);
        graphics.fillGradient(x + width + 2, y - 2, x + width + 3, y + height + 2, top, bottom);
        graphics.fill(x - 3, y - 3, x + width + 3, y - 2, top);
        graphics.fill(x - 3, y + height + 2, x + width + 3, y + height + 3, bottom);
    }

    private static int withAlpha(int color, int alpha) {
        return color & 0xFFFFFF | Math.min(color >>> 24, alpha) << 24;
    }
}
