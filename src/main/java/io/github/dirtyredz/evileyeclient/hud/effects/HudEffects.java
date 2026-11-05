package io.github.dirtyredz.evileyeclient.hud.effects;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.List;

/**
 * Replaces the vanilla in-world effect icons. The vanilla layer is always cancelled; the widgets are not
 * drawn while F3 is open or while the open screen already shows them beside its menu.
 */
public final class HudEffects {
    private static final EffectArrangement ARRANGEMENT = new EffectArrangement();

    private HudEffects() {
    }

    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.EFFECTS)) {
            return;
        }
        event.setCanceled(true);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.getDebugOverlay().showDebugScreen()
                || ScreenEffects.showsEffects(minecraft.screen) || ScreenEffects.hidesEffects(minecraft.screen)) {
            return;
        }
        Renderer renderer = ClientConfig.effects().hud();
        if (renderer.type() == WidgetType.NONE) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        // Configured "right" means widgets hug the right edge and grow leftward.
        int startX = renderer.right() ? graphics.guiWidth() - renderer.offsetX() : renderer.offsetX();
        EffectGridLayout.Area area = new EffectGridLayout.Area(startX, renderer.offsetY(),
                graphics.guiWidth() - renderer.offsetX(), graphics.guiHeight() - renderer.offsetY(), !renderer.right());
        if (!ARRANGEMENT.update(minecraft.player.getActiveEffects(), minecraft.player.tickCount, renderer, area,
                effect -> IClientMobEffectExtensions.of(effect).isVisibleInGui(effect), 0)) {
            return;
        }
        List<MobEffectInstance> shown = ARRANGEMENT.shown();
        EffectGridLayout.Result layout = ARRANGEMENT.layout();
        WidgetType type = ARRANGEMENT.type();
        EffectSettings.WidgetStyle style = EffectArrangement.style(type);
        for (int i = 0; i < shown.size(); i++) {
            EffectWidgetRenderer.draw(graphics, minecraft.gui, type, style, renderer.alpha(), renderer.scale(),
                    layout.xs()[i], layout.ys()[i], shown.get(i));
        }
    }
}
