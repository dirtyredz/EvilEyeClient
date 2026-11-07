package io.github.dirtyredz.evileyeclient.integration.emi;

import io.github.dirtyredz.evileyeclient.integration.tweaks.RecipeFillTweaksBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Rebuilds EMI's recipe screen when Tweaks publishes new carried availability, so the "+" and the red ingredients follow
 * the backpack and Ender Pouch. Names EMI's screen by class name only: nothing here loads without EMI.
 */
public final class RecipeFillRefreshTick {
    private static final String EMI_RECIPE_SCREEN = "dev.emi.emi.screen.RecipeScreen";
    private static final RecipeFillRefresh REFRESH = new RecipeFillRefresh();

    private RecipeFillRefreshTick() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        Screen screen = client.screen;
        boolean viewing = screen != null && EMI_RECIPE_SCREEN.equals(screen.getClass().getName());
        if (REFRESH.due(RecipeFillTweaksBridge.revision(), viewing)) {
            screen.resize(client, client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight());
        }
    }
}
