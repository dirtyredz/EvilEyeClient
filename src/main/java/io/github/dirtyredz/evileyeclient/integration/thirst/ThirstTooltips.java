package io.github.dirtyredz.evileyeclient.integration.thirst;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import dev.ghen.thirst.api.ThirstHelper;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.food.FoodMath;
import io.github.dirtyredz.evileyeclient.hud.food.FoodSettings;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Thirst and quench rows in the tooltips of items that restore thirst (Thirst's own textures). */
final class ThirstTooltips {
    private static final int LABEL_COLOR = 0xFFAAAAAA;

    private ThirstTooltips() {
    }

    record DrinkTooltip(int thirst, int quench, FoodMath.Bars thirstBars, FoodMath.Bars quenchBars) implements TooltipComponent {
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
        FoodMath.Bars thirstBars = FoodMath.Bars.of(thirst);
        if (thirstBars.icons() <= 0) {
            return;
        }
        int quench = ThirstHelper.getQuenched(stack);
        event.getTooltipElements().add(Either.right(new DrinkTooltip(thirst, quench, thirstBars, FoodMath.Bars.saturation(quench))));
    }

    static final class Renderer implements ClientTooltipComponent {
        private final DrinkTooltip tooltip;

        Renderer(DrinkTooltip tooltip) {
            this.tooltip = tooltip;
        }

        @Override
        public int getHeight() {
            return 20;
        }

        @Override
        public int getWidth(Font font) {
            int thirst = tooltip.thirstBars().icons() * 9 + (tooltip.thirstBars().label() == null ? 0 : font.width(tooltip.thirstBars().label()));
            int quench = tooltip.quenchBars().icons() * 7 + (tooltip.quenchBars().label() == null ? 0 : font.width(tooltip.quenchBars().label()));
            return Math.max(thirst, quench) + 2;
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int dropX = x + (tooltip.thirstBars().icons() - 1) * 9;
            for (int i = 0; i < tooltip.thirstBars().icons() * 2; i += 2) {
                float u = tooltip.thirst() == i + 1 ? 8F : 16F;
                graphics.blit(ThirstOverlays.THIRST_ICONS, dropX, y, 0, u, 0F, 9, 9, 25, 9);
                dropX -= 9;
            }
            if (tooltip.thirstBars().label() != null) {
                label(graphics, font, tooltip.thirstBars().label(), dropX + 18, y, 2);
            }
            float amount = Math.abs(tooltip.quench());
            int gemX = x + (tooltip.quenchBars().icons() - 1) * 7;
            int gemY = y + 10;
            for (int i = 0; i < tooltip.quenchBars().icons() * 2; i += 2) {
                float fill = (amount - i) / 2F;
                boolean faded = amount <= i;
                if (faded) {
                    RenderSystem.setShaderColor(1F, 1F, 1F, 0.5F);
                }
                int u = fill >= 1F ? 21 : fill > 0.5F ? 14 : fill > 0.25F ? 7 : fill > 0F ? 0 : 28;
                graphics.blit(ThirstOverlays.THIRST_APPLESKIN_ICONS, gemX, gemY, 0, u, tooltip.quench() >= 0 ? 27 : 34, 7, 7, 256, 256);
                if (faded) {
                    RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
                }
                gemX -= 7;
            }
            if (tooltip.quenchBars().label() != null) {
                label(graphics, font, tooltip.quenchBars().label(), gemX + 14, gemY, 1);
            }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
        }

        private static void label(GuiGraphics graphics, Font font, String text, int x, int y, int dy) {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0F);
            graphics.pose().scale(0.75F, 0.75F, 0.75F);
            graphics.drawCenteredString(font, text, 2, dy, LABEL_COLOR);
            graphics.pose().popPose();
        }
    }
}
