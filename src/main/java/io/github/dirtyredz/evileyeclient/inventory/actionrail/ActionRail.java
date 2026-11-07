package io.github.dirtyredz.evileyeclient.inventory.actionrail;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.obstacles.ScreenObstacles;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SophisticatedTabs;
import io.github.dirtyredz.evileyeclient.integration.tweaks.TransferTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.gestures.mixin.AbstractContainerScreenAccess;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.*;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting.InventorySortInput;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailLayout.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import java.util.*;

/**
 * Owns only our four controls; capabilities and permission checks remain authoritative. On the equipment panel's
 * screens the panel owns the trash (its own button in the frame's corner), so the rail never shows one there; a
 * panel screen that keeps a column free ({@code EquipmentView.actionArea}) gets the rail inside its frame, and one that
 * owns its whole right edge ({@code railInsideOnly}) gets no rail at all when that column has no room.
 */
public final class ActionRail {
    private static final Map<Screen, State> STATES = new WeakHashMap<>();
    private static final class State {
        final List<AbstractWidget> widgets;
        final ActionRailPresence presence = new ActionRailPresence();
        Rect bounds;
        State(List<AbstractWidget> widgets) { this.widgets = widgets; }
    }
    private ActionRail() { }
    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.Init.Post.class, ActionRail::init);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Pre.class, event -> refresh(event.getScreen()));
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Closing.class, event -> STATES.remove(event.getScreen()));
    }
    private static void init(ScreenEvent.Init.Post event) {
        STATES.remove(event.getScreen());
        if (!(event.getScreen() instanceof AbstractContainerScreen<?>)) return;
        var widgets = List.<AbstractWidget>of(button("\u2193", "evileye_client.transfer.to_player", 0),
                button("\u2191", "evileye_client.transfer.to_storage", 1),
                button("\u2261", "evileye_client.action_rail.sort", 2),
                new SidebarWidget(new SidebarLayout.Placed(SidebarButton.TRASH_CAN, 0, 0)));
        widgets.forEach(widget -> { widget.visible = false; widget.active = false; event.addListener(widget); });
        STATES.put(event.getScreen(), new State(widgets));
        refresh(event.getScreen());
    }
    private static Button button(String label, String key, int action) {
        return Button.builder(Component.literal(label), button -> {
            var current = Minecraft.getInstance().screen;
            refresh(current);
            if (!button.visible || !button.active || !(current instanceof AbstractContainerScreen<?> screen)) return;
            if (action == 2) InventorySortInput.railSort(screen, true);
            else if (transferReady(screen)) TransferTweaksBridge.send(action == 0, TransferClick.matching(Screen.hasShiftDown()));
            refresh(current);
        }).bounds(0, 0, ActionRailLayout.SIZE, ActionRailLayout.SIZE)
                .tooltip(Tooltip.create(Component.translatable(key)))
                .createNarration(message -> Component.translatable(key)).build();
    }
    private static boolean transferReady(AbstractContainerScreen<?> screen) {
        var player = Minecraft.getInstance().player;
        return ClientConfig.transfers() && player != null && player.containerMenu == screen.getMenu()
                && ClientConfig.deniedTransferScreens().stream().noneMatch(p -> p.equals(screen.getClass().getName())
                || p.endsWith(".*") && screen.getClass().getName().startsWith(p.substring(0, p.length() - 1)))
                && TransferTweaksBridge.available(screen.getMenu());
    }
    private static boolean trashReady() {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.getCommands().getRoot().getChild("trashcan") != null;
    }
    private static Rect rect(Rect2i r) { return new Rect(r.getX(), r.getY(), r.getWidth(), r.getHeight()); }
    private static void refresh(Screen current) {
        State state = STATES.get(current);
        if (state == null || !(current instanceof AbstractContainerScreen<?> screen)) return;
        state.bounds = null;
        state.widgets.forEach(w -> { w.visible = false; w.active = false; });
        var view = EquipmentView.of(screen);
        if (!ClientConfig.actionRail().enabled() || view != null && view.modal()
                || screen instanceof CreativeModeInventoryScreen creative && !creative.isInventoryOpen()
                || !screen.getMenu().getCarried().isEmpty()
                || ((AbstractContainerScreenAccess) screen).evileye$isQuickCrafting()) return;
        boolean transfer = transferReady(screen);
        boolean[] applicable = {transfer, transfer, InventorySortInput.railSort(screen, false), view == null && trashReady()};
        // Token consumption is temporary unavailability, not a topology change. Keep the
        // same visuals and hit boxes; the press handler still checks the live capability.
        for (int i = 0; i < 3; i++) applicable[i] = state.presence.visible(i,
                i == 2 ? ClientConfig.sorting() : ClientConfig.transfers(), applicable[i]);
        int count = 0;
        for (boolean present : applicable) if (present) count++;
        // Placed first: nothing placed after the rail (ScreenObstacles.PlacedAfterRail) counts as an obstacle.
        var occupied = ScreenObstacles.of(screen, state.widgets, true).stream().map(ActionRail::rect).toList();
        Rect2i inside = view == null ? null : view.actionArea();
        // A panel that owns its right edge (the Backpack tab's dock) never sends the rail outside when its column is full.
        if (inside == null && view != null && view.railInsideOnly()) return;
        var placement = inside != null ? ActionRailLayout.placeInside(rect(inside), count, ClientConfig.actionRail(), occupied)
                : ActionRailLayout.place(new Rect(screen.getGuiLeft(), screen.getGuiTop(), screen.getXSize(), screen.getYSize()),
                new Rect(0, 0, screen.width, screen.height), count, ClientConfig.actionRail(), occupied,
                SophisticatedTabs.of(screen).stream().map(ActionRail::rect).toList());
        if (placement.isEmpty()) return;
        state.bounds = placement.get().bounds();
        int index = 0;
        for (int i = 0; i < applicable.length; i++) if (applicable[i]) {
            var area = placement.get().buttons().get(index++);
            var widget = state.widgets.get(i);
            widget.setPosition(area.x(), area.y());
            widget.visible = widget.active = true;
        }
    }
    /** Exact bounding rectangle including inter-button gaps, shared by both viewer adapters. */
    public static List<Rect2i> areas(Screen screen) {
        refresh(screen);
        State state = STATES.get(screen);
        if (state == null || state.bounds == null) return List.of();
        Rect r = state.bounds;
        return List.of(new Rect2i(r.x(), r.y(), r.width(), r.height()));
    }
}
