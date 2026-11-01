package io.github.dirtyredz.evileyeclient.hud.food;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.food.FoodData;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import java.util.Locale;

/** The F3 food line: "hunger: 17, sat: 3.2, exh: 1.25/4" (exhaustion only when the server reports it). */
public final class FoodDebugText {
    private FoodDebugText() {
    }

    public static void onDebugText(CustomizeGuiOverlayEvent.DebugText event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ClientConfig.food().debugText() || minecraft.player == null || !minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }
        FoodData food = minecraft.player.getFoodData();
        String line = "hunger: " + food.getFoodLevel() + ", sat: " + trim(FoodSnapshotState.saturation(minecraft.player));
        if (FoodSnapshotState.known()) {
            line += ", exh: " + String.format(Locale.ROOT, "%.2f", FoodSnapshotState.exhaustion()) + "/" + trim(FoodMath.MAX_EXHAUSTION);
        }
        event.getLeft().add(line);
    }

    /** Up to two decimals without trailing zeros, like AppleSkin's "#.##". */
    static String trim(float value) {
        String text = String.format(Locale.ROOT, "%.2f", value);
        text = text.contains(".") ? text.replaceAll("0+$", "") : text;
        return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
    }
}
