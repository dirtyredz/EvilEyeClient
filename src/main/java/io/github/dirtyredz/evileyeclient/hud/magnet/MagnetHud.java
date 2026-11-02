package io.github.dirtyredz.evileyeclient.hud.magnet;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * Shows an active Ender IO Electromagnet's charge. The inventory is scanned every {@link #SCAN_INTERVAL} ticks and the
 * result (with its texts) is cached, so a frame only draws.
 */
public final class MagnetHud {
    private static final int SCAN_INTERVAL = 10;
    private static final int NORMAL_BAR = 0xFF55C3D5;
    private static final int LOW_BAR = 0xFFFF5555;
    private static final int TEXT = 0xFFFFFF;
    private static final int LOW_TEXT = 0xFF5555;
    private static final int AMOUNT_TEXT = 0xAAAAAA;
    private static final int BAR_BACK = 0xFF202020;

    /** What a frame draws; rebuilt only when the scan result changes. */
    private record View(ItemStack icon, int stored, int max, int percent, boolean low, String percentText,
                        String amountText) {
    }

    private static View view;
    private static int ticks;

    private MagnetHud() {
    }

    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAboveAll(EvilEyeClient.id("electromagnet"), MagnetHud::render);
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !ClientConfig.magnet().enabled()) {
            view = null;
            return;
        }
        if (ticks++ % SCAN_INTERVAL != 0) {
            return;
        }
        view = MagnetScanner.scan(player).map(found -> build(found, minecraft.font, view)).orElse(null);
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        view = null;
        ticks = 0;
    }

    private static View build(MagnetScanner.Found found, Font font, View previous) {
        if (previous != null && previous.stored() == found.stored() && previous.max() == found.max()) {
            return new View(found.stack(), previous.stored(), previous.max(), previous.percent(), previous.low(),
                    previous.percentText(), previous.amountText());
        }
        int percent = MagnetPick.percent(found.stored(), found.max());
        String percentText = percent + "%";
        return new View(found.stack(), found.stored(), found.max(), percent, MagnetPick.isLow(found.stored(), found.max()),
                percentText, MagnetLayout.amountText(found.stored(), percentText, font::width));
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        View current = view;
        Minecraft minecraft = Minecraft.getInstance();
        if (current == null || minecraft.options.hideGui || minecraft.player == null) {
            return;
        }
        MagnetSettings settings = ClientConfig.magnet();
        int reserve = MagnetLayout.hotbarReserve(minecraft.options.mainHand().get() == HumanoidArm.RIGHT,
                !minecraft.player.getOffhandItem().isEmpty(),
                minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR);
        int[] at = MagnetLayout.position(settings.anchor(), graphics.guiWidth(), graphics.guiHeight(), settings.offsetX(),
                settings.offsetY(), settings.scale(), reserve);
        draw(graphics, minecraft.font, current, at[0], at[1], settings.scale());
    }

    private static void draw(GuiGraphics graphics, Font font, View v, int x, int y, double scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale((float) scale, (float) scale, 1F);
        double opacity = Minecraft.getInstance().options.textBackgroundOpacity().get();
        graphics.fill(0, 0, MagnetLayout.WIDTH, MagnetLayout.HEIGHT, (int) (opacity * 255.0) << 24 & 0xFF000000);
        graphics.renderFakeItem(v.icon(), MagnetLayout.PADDING, (MagnetLayout.HEIGHT - MagnetLayout.ICON) / 2);
        int column = MagnetLayout.PADDING + MagnetLayout.ICON + MagnetLayout.GAP;
        graphics.drawString(font, v.percentText(), column, 3, v.low() ? LOW_TEXT : TEXT);
        if (!v.amountText().isEmpty()) {
            graphics.drawString(font, v.amountText(), column + MagnetLayout.COLUMN - font.width(v.amountText()), 3, AMOUNT_TEXT);
        }
        int barY = MagnetLayout.HEIGHT - 3 - MagnetLayout.BAR_HEIGHT;
        graphics.fill(column, barY, column + MagnetLayout.COLUMN, barY + MagnetLayout.BAR_HEIGHT, BAR_BACK);
        graphics.fill(column, barY, column + MagnetLayout.filledWidth(v.percent()), barY + MagnetLayout.BAR_HEIGHT,
                v.low() ? LOW_BAR : NORMAL_BAR);
        graphics.pose().popPose();
    }
}
