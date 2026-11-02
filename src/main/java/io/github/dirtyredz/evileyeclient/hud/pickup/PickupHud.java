package io.github.dirtyredz.evileyeclient.hud.pickup;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.pickup.render.EntrySprites;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.List;

/** The pick-up log's GUI layer and lifecycle. One log per client session. */
public final class PickupHud {
    private static final PickupPresentationPolicy PRESENTATION = new PickupPresentationPolicy();
    private static final PickupLog LOG = new PickupLog();

    private PickupHud() {
    }

    public static PickupLog log() {
        return LOG;
    }

    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAboveAll(EvilEyeClient.id("pickup_log"), PickupHud::render);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Minecraft.getInstance().isPaused()) {
            LOG.tick(ClientConfig.pickup().displayTime() != 0);
        }
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        LOG.clear();
    }

    public static void onRespawn(ClientPlayerNetworkEvent.Clone event) {
        LOG.clear();
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (LOG.isEmpty() || minecraft.options.hideGui) {
            return;
        }
        PickupSettings settings = ClientConfig.pickup();
        List<PickupEntry> entries = LOG.entries();
        PRESENTATION.refresh(ClientConfig.generation(), entries);
        Font font = minecraft.font;
        int[] widths = new int[entries.size()];
        float[] ages = new float[entries.size()];
        float partial = delta.getGameTimeDeltaPartialTick(false);
        for (int i = 0; i < entries.size(); i++) {
            PickupEntry entry = entries.get(i);
            text(entry, settings, minecraft);
            widths[i] = PickupLayout.entryWidth(entry.cachedWidth(), settings.drawSprites());
            ages[i] = PickupLayout.age(entry.remainingTicks(), partial, settings.moveTime(), settings.displayTime());
        }
        float scale = PickupLayout.scale(settings.scale());
        List<PickupLayout.Placement> placements = PickupLayout.place(graphics.guiWidth(), graphics.guiHeight(),
                settings.corner(), settings.offsetX(), settings.offsetY(), settings.scale(), settings.move(), widths, ages);
        for (PickupLayout.Placement placement : placements) {
            PickupEntry entry = entries.get(placement.index());
            drawEntry(graphics, font, entry, settings, placement, widths[placement.index()], scale);
        }
    }

    /** Composes and caches the entry's line (once per change). */
    private static void text(PickupEntry entry, PickupSettings settings, Minecraft minecraft) {
        if (entry.cachedText() == null) {
            Component line = PickupText.compose((PickupVisual) entry.visual(), entry.amount(), settings, minecraft.player);
            entry.cache(line, minecraft.font.width(line));
        }
    }

    private static void drawEntry(GuiGraphics graphics, Font font, PickupEntry entry, PickupSettings settings,
                                  PickupLayout.Placement placement, int width, float scale) {
        int alpha = PickupLayout.textAlpha(placement.fade(), settings.fadeAway());
        boolean mirrored = settings.corner().right();
        int x = placement.x();
        int y = placement.y();
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1F);
        EntrySprites.background(graphics, settings.background(), x, y, width, placement.fade(), settings.amount().sprite());
        if (alpha >= 5) {
            Component line = (Component) entry.cachedText();
            int textWidth = entry.cachedWidth();
            int textX = !mirrored && settings.drawSprites() ? x + PickupLayout.SPRITE + PickupLayout.TEXT_MARGIN : x;
            graphics.drawString(font, line, textX, y + 4, 0xFFFFFF | alpha << 24, true);
            if (settings.drawSprites()) {
                int spriteX = mirrored ? x + textWidth + (textWidth == 0 ? 0 : PickupLayout.TEXT_MARGIN) : x;
                EntrySprites.sprite(graphics, font, (PickupVisual) entry.visual(), entry.amount(), settings, spriteX, y, alpha / 255F);
            }
        }
        graphics.pose().popPose();
    }
}
