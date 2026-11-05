package io.github.dirtyredz.evileyeclient.hud.effects;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.Renderer;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.ScreenOptions;
import io.github.dirtyredz.evileyeclient.hud.effects.mixin.AbstractContainerMenuAccessor;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.ArrayList;
import java.util.List;

/**
 * Effect widgets beside container screens (the inventory, and every container when
 * {@code effectsEverywhere} is on), with hover tooltips. Vanilla's own inventory effect list is always
 * hidden. Screen areas are exposed for recipe viewers so their panels move out of the way.
 */
public final class ScreenEffects {
    private static final EffectArrangement ARRANGEMENT = new EffectArrangement();
    private static Screen arrangedFor;

    private ScreenEffects() {
    }

    public static void onVanillaInventoryEffects(ScreenEvent.RenderInventoryMobEffects event) {
        event.setCanceled(true);
    }

    public static void onClosing(ScreenEvent.Closing event) {
        if (event.getScreen() == arrangedFor) {
            arrangedFor = null;
            ARRANGEMENT.invalidate();
        }
    }

    public static void onBackground(ContainerScreenEvent.Render.Background event) {
        AbstractContainerScreen<?> screen = event.getContainerScreen();
        if (!arrange(screen)) {
            return;
        }
        Renderer renderer = ClientConfig.effects().inventory();
        WidgetType type = ARRANGEMENT.type();
        EffectSettings.WidgetStyle style = EffectArrangement.style(type);
        List<MobEffectInstance> shown = ARRANGEMENT.shown();
        EffectGridLayout.Result layout = ARRANGEMENT.layout();
        for (int i = 0; i < shown.size(); i++) {
            EffectWidgetRenderer.draw(event.getGuiGraphics(), screen, type, style, renderer.alpha(), renderer.scale(),
                    layout.xs()[i], layout.ys()[i], shown.get(i));
        }
    }

    public static void onForeground(ContainerScreenEvent.Render.Foreground event) {
        AbstractContainerScreen<?> screen = event.getContainerScreen();
        ScreenOptions options = ClientConfig.effects().screens();
        if (!options.hoverTooltip() || screen != arrangedFor || ARRANGEMENT.layout() == null
                || !screen.getMenu().getCarried().isEmpty()) {
            return;
        }
        int hit = ARRANGEMENT.layout().hit(event.getMouseX(), event.getMouseY());
        if (hit < 0) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        // The foreground pass is translated to the menu's corner; tooltips use screen coordinates.
        graphics.pose().pushPose();
        graphics.pose().translate(-screen.getGuiLeft(), -screen.getGuiTop(), 0F);
        graphics.renderComponentTooltip(Minecraft.getInstance().font,
                EffectWidgetRenderer.tooltip(ARRANGEMENT.shown().get(hit), options.tooltipDuration()),
                event.getMouseX(), event.getMouseY());
        graphics.pose().popPose();
    }

    /** Widget rectangles beside {@code screen}, for recipe-viewer exclusion zones. */
    public static List<Rect2i> areas(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> container) || !arrange(container)) {
            return List.of();
        }
        EffectGridLayout.Result layout = ARRANGEMENT.layout();
        List<Rect2i> rects = new ArrayList<>(layout.xs().length);
        for (int i = 0; i < layout.xs().length; i++) {
            rects.add(new Rect2i(layout.xs()[i], layout.ys()[i], layout.width(), layout.height()));
        }
        return rects;
    }

    /** Whether {@code screen} shows effect widgets itself (the HUD then hides its own). */
    public static boolean showsEffects(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> && supports(screen)
                && ClientConfig.effects().inventory().type() != WidgetType.NONE;
    }

    /** Whether {@code screen} is a storage screen that never shows effect widgets (neither beside it nor in the HUD). */
    public static boolean hidesEffects(Screen screen) {
        return screen != null && StorageScreenPolicy.hidesEffects(screen.getClass().getName());
    }

    private static boolean arrange(AbstractContainerScreen<?> screen) {
        Minecraft minecraft = Minecraft.getInstance();
        Renderer renderer = ClientConfig.effects().inventory();
        if (minecraft.player == null || renderer.type() == WidgetType.NONE || !supports(screen)) {
            return false;
        }
        int left = screen.getGuiLeft();
        int right = left + screen.getXSize();
        EffectGridLayout.Area area = renderer.right()
                ? new EffectGridLayout.Area(right, screen.getGuiTop(), screen.width - right - renderer.offsetX(), screen.getYSize(), true)
                : new EffectGridLayout.Area(left, screen.getGuiTop(), left - renderer.offsetX(), screen.getYSize(), false);
        arrangedFor = screen;
        return ARRANGEMENT.update(minecraft.player.getActiveEffects(), minecraft.player.tickCount, renderer, area,
                effect -> IClientMobEffectExtensions.of(effect).isVisibleInInventory(effect), System.identityHashCode(screen));
    }

    private static boolean supports(Screen screen) {
        // The equipment panel uses the whole width it is given; the HUD keeps showing effects instead (also for saved
        // configs whose blacklist predates the panel).
        if (!(screen instanceof AbstractContainerScreen<?> container) || EquipmentView.of(screen) != null
                || hidesEffects(screen)) {
            return false;
        }
        ScreenOptions options = ClientConfig.effects().screens();
        MenuType<?> type = ((AbstractContainerMenuAccessor) container.getMenu()).evileye_client$menuType();
        if (type != null) {
            ResourceLocation id = BuiltInRegistries.MENU.getKey(type);
            if (id != null && EffectWidgetMath.menuMatches(id.toString(), options.menuBlacklist())) {
                return false;
            }
        }
        if (!(screen instanceof EffectRenderingInventoryScreen<?>) && !options.everywhere()) {
            return false;
        }
        if (screen instanceof RecipeUpdateListener listener && listener.getRecipeBookComponent().isVisible()) {
            // The open recipe book takes the left side.
            return ClientConfig.effects().inventory().right();
        }
        return true;
    }
}
