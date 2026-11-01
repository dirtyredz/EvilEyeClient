package io.github.dirtyredz.evileyeclient.hud.food;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * Hunger and saturation icons in food tooltips: up to ten hunger shanks (with an "x N" label beyond) and
 * a row of saturation gems.
 */
public final class FoodTooltips {
    private static final ResourceLocation OUTLINE = ResourceLocation.fromNamespaceAndPath("appleskin", "tooltip_hunger_outline");
    private static final ResourceLocation FOOD_EMPTY = ResourceLocation.withDefaultNamespace("hud/food_empty");
    private static final ResourceLocation FOOD_HALF = ResourceLocation.withDefaultNamespace("hud/food_half");
    private static final ResourceLocation FOOD_FULL = ResourceLocation.withDefaultNamespace("hud/food_full");
    private static final ResourceLocation FOOD_HALF_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_half_hunger");
    private static final ResourceLocation FOOD_FULL_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_full_hunger");
    private static final int LABEL_COLOR = 0xFFAAAAAA;

    private FoodTooltips() {
    }

    /** Tooltip data; built while gathering, drawn by {@link Renderer}. */
    public record FoodTooltip(FoodProperties food, boolean rotten, FoodMath.Bars hunger, FoodMath.Bars saturation)
            implements TooltipComponent {
    }

    public static void registerFactory(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(FoodTooltip.class, Renderer::new);
    }

    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        Player player = Minecraft.getInstance().player;
        if (player == null || !shows(stack)) {
            return;
        }
        FoodProperties food = stack.getFoodProperties(player);
        if (food == null) {
            return;
        }
        FoodMath.Bars hunger = FoodMath.Bars.of(food.nutrition());
        if (hunger.icons() <= 0) {
            return;
        }
        event.getTooltipElements().add(Either.right(new FoodTooltip(food, HeldFood.isRotten(food), hunger,
                FoodMath.Bars.saturation(food.saturation()))));
    }

    private static boolean shows(ItemStack stack) {
        if (stack.isEmpty() || stack.has(DataComponents.HIDE_TOOLTIP)) {
            return false;
        }
        FoodSettings settings = ClientConfig.food();
        return settings.tooltipAlways() || settings.tooltipOnShift() && Screen.hasShiftDown();
    }

    /** Draws a {@link FoodTooltip}: hunger row (9px icons), saturation row (7px gems) beneath. */
    static final class Renderer implements ClientTooltipComponent {
        private final FoodTooltip tooltip;

        Renderer(FoodTooltip tooltip) {
            this.tooltip = tooltip;
        }

        @Override
        public int getHeight() {
            return 20;
        }

        @Override
        public int getWidth(Font font) {
            int hunger = tooltip.hunger().icons() * 9 + (tooltip.hunger().label() == null ? 0 : font.width(tooltip.hunger().label()));
            int saturation = tooltip.saturation().icons() * 7
                    + (tooltip.saturation().label() == null ? 0 : font.width(tooltip.saturation().label()));
            return Math.max(hunger, saturation) + 2;
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int nutrition = tooltip.food().nutrition();
            int iconX = x + (tooltip.hunger().icons() - 1) * 9;
            for (int i = 0; i < tooltip.hunger().icons() * 2; i += 2) {
                graphics.blitSprite(FOOD_EMPTY, iconX, y, 9, 9);
                if (nutrition < 0) {
                    // Negative food: a plain white outline marks it.
                    graphics.blitSprite(OUTLINE, iconX, y, 9, 9);
                }
                if (nutrition > i) {
                    boolean half = nutrition - 1 == i;
                    ResourceLocation icon = tooltip.rotten() ? (half ? FOOD_HALF_HUNGER : FOOD_FULL_HUNGER) : (half ? FOOD_HALF : FOOD_FULL);
                    graphics.blitSprite(icon, iconX, y, 9, 9);
                }
                iconX -= 9;
            }
            if (tooltip.hunger().label() != null) {
                label(graphics, font, tooltip.hunger().label(), iconX + 18, y, 2);
            }

            float saturation = tooltip.food().saturation();
            float amount = Math.abs(saturation);
            int gemX = x + (tooltip.saturation().icons() - 1) * 7;
            int gemY = y + 10;
            for (int i = 0; i < tooltip.saturation().icons() * 2; i += 2) {
                float fill = (amount - i) / 2F;
                boolean faded = amount <= i;
                if (faded) {
                    RenderSystem.setShaderColor(1F, 1F, 1F, 0.5F);
                }
                int u = fill >= 1F ? 21 : fill > 0.5F ? 14 : fill > 0.25F ? 7 : fill > 0F ? 0 : 28;
                graphics.blit(FoodHud.ICONS, gemX, gemY, 0, u, saturation >= 0F ? 27 : 34, 7, 7, 256, 256);
                if (faded) {
                    RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
                }
                gemX -= 7;
            }
            if (tooltip.saturation().label() != null) {
                label(graphics, font, tooltip.saturation().label(), gemX + 14, gemY, 1);
            }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
        }

        private static void label(GuiGraphics graphics, Font font, String text, int x, int y, int dy) {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0F);
            graphics.pose().scale(0.75F, 0.75F, 0.75F);
            graphics.drawString(font, text, 2, dy, LABEL_COLOR);
            graphics.pose().popPose();
        }
    }
}
