package io.github.dirtyredz.evileyeclient.integration.thirst;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import dev.ghen.thirst.api.ThirstHelper;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.food.FoodSettings;
import io.github.dirtyredz.evileyeclient.hud.food.FoodTooltipLayout;
import io.github.dirtyredz.evileyeclient.hud.food.FoodTooltips;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/** One-line thirst and quenched tooltip of items that restore thirst (Thirst's own textures). */
final class ThirstTooltips {
    private ThirstTooltips() {
    }

    record DrinkTooltip(int thirst, int quench) implements TooltipComponent {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class,
                event -> event.register(DrinkTooltip.class, Renderer::new));
        NeoForge.EVENT_BUS.addListener(RenderTooltipEvent.GatherComponents.class, ThirstTooltips::onGather);
    }

    private static void onGather(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        FoodSettings settings = ClientConfig.food();
        boolean show = settings.tooltipAlways() || settings.tooltipOnShift() && Screen.hasShiftDown();
        if (!show || stack.isEmpty() || !ThirstHelper.itemRestoresThirst(stack)) {
            return;
        }
        int thirst = ThirstHelper.getThirst(stack);
        int quench = ThirstHelper.getQuenched(stack);
        if (thirst == 0 && quench == 0) {
            return;
        }
        event.getTooltipElements().add(Either.right(new DrinkTooltip(thirst, quench)));
    }

    static final class Renderer implements ClientTooltipComponent {
        private final DrinkTooltip tooltip;

        Renderer(DrinkTooltip tooltip) {
            this.tooltip = tooltip;
        }

        private List<FoodTooltipLayout.Segment> segments(Font font) {
            return FoodTooltipLayout.drink(tooltip.thirst(), tooltip.quench(),
                    I18n.get("evileye_client.food.thirst"), I18n.get("evileye_client.food.quenched"), font::width);
        }

        @Override
        public int getHeight() {
            return FoodTooltipLayout.HEIGHT + 1;
        }

        @Override
        public int getWidth(Font font) {
            return FoodTooltipLayout.width(segments(font), font::width);
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            for (FoodTooltipLayout.Segment segment : segments(font)) {
                int iconX = x + segment.x();
                if (segment.stat() == FoodTooltipLayout.Stat.THIRST) {
                    // Empty container first: the full droplet is fill only (as Thirst draws its bar).
                    graphics.blit(ThirstOverlays.THIRST_ICONS, iconX, y, 0F, 0F, 9, 9, 25, 9);
                    graphics.blit(ThirstOverlays.THIRST_ICONS, iconX, y, 16F, 0F, 9, 9, 25, 9);
                } else {
                    graphics.blit(ThirstOverlays.THIRST_APPLESKIN_ICONS, iconX, y + 1, 0, 21, segment.negative() ? 34 : 27, 7, 7, 256, 256);
                }
                graphics.drawString(font, segment.text(), x + segment.textX(), y + 1, FoodTooltips.LABEL_COLOR);
            }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
        }
    }
}
