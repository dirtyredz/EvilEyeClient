package io.github.dirtyredz.evileyeclient.hud.food;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * Food tooltips: one line of icon, signed number and label per stat, e.g. {@code [shank] +5 Hunger
 * [gem] +6 Saturation}. The icons are the same sprites as before (vanilla food sprites and
 * {@code appleskin:textures/icons.png}), so CozyUI+'s re-skin still applies.
 */
public final class FoodTooltips {
    private static final ResourceLocation OUTLINE = ResourceLocation.fromNamespaceAndPath("appleskin", "tooltip_hunger_outline");
    private static final ResourceLocation FOOD_EMPTY = ResourceLocation.withDefaultNamespace("hud/food_empty");
    private static final ResourceLocation FOOD_FULL = ResourceLocation.withDefaultNamespace("hud/food_full");
    private static final ResourceLocation FOOD_FULL_HUNGER = ResourceLocation.withDefaultNamespace("hud/food_full_hunger");
    /** Tooltip text colour, shared with the Thirst drink tooltip. */
    public static final int LABEL_COLOR = 0xFFAAAAAA;

    private FoodTooltips() {
    }

    /** Tooltip data; built while gathering, drawn by {@link Renderer}. */
    public record FoodTooltip(int nutrition, float saturation, boolean rotten) implements TooltipComponent {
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
        if (food == null || !FoodTooltipLayout.shown(food.nutrition()) && !FoodTooltipLayout.shown(food.saturation())) {
            return;
        }
        event.getTooltipElements().add(Either.right(new FoodTooltip(food.nutrition(), food.saturation(), HeldFood.isRotten(food))));
    }

    private static boolean shows(ItemStack stack) {
        if (stack.isEmpty() || stack.has(DataComponents.HIDE_TOOLTIP)) {
            return false;
        }
        FoodSettings settings = ClientConfig.food();
        return settings.tooltipAlways() || settings.tooltipOnShift() && Screen.hasShiftDown();
    }

    /** Draws a {@link FoodTooltip} as a single line. */
    static final class Renderer implements ClientTooltipComponent {
        private final FoodTooltip tooltip;

        Renderer(FoodTooltip tooltip) {
            this.tooltip = tooltip;
        }

        private List<FoodTooltipLayout.Segment> segments(Font font) {
            return FoodTooltipLayout.food(tooltip.nutrition(), tooltip.saturation(),
                    I18n.get("evileye_client.food.hunger"), I18n.get("evileye_client.food.saturation"), font::width);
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
                if (segment.stat() == FoodTooltipLayout.Stat.HUNGER) {
                    graphics.blitSprite(FOOD_EMPTY, iconX, y, 9, 9);
                    if (segment.negative()) {
                        // Negative food: a plain white outline marks it.
                        graphics.blitSprite(OUTLINE, iconX, y, 9, 9);
                    }
                    graphics.blitSprite(tooltip.rotten() ? FOOD_FULL_HUNGER : FOOD_FULL, iconX, y, 9, 9);
                } else {
                    graphics.blit(FoodHud.ICONS, iconX, y + 1, 0, 21, segment.negative() ? 34 : 27, 7, 7, 256, 256);
                }
                graphics.drawString(font, segment.text(), x + segment.textX(), y + 1, LABEL_COLOR);
            }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
        }
    }
}
