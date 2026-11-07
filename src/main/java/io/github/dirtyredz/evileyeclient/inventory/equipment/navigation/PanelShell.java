package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelPainter;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelActionButton;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelTheme;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.function.Consumer;

/**
 * The panel shell every panel screen shares (equipment, the storage tabs, the Trash Can), composed in rather than
 * inherited. One instance per screen, built for the server menu the screen shows. It owns the tab strip's state and
 * buttons, the trash button in the frame's bottom-right corner, the screen's {@link PanelTheme} (red on the Trash Can),
 * tells {@link PanelTransitions} the screen opened, notices when the visible-tab set changes, paints the frame behind
 * the strip and drops gesture state when the screen goes away.
 */
public final class PanelShell {
    private static final ResourceLocation TRASH_ICON = ResourceLocation.parse("evileye_client:textures/gui/sidebar/trash_can.png");

    private final PanelTab menuTab;
    private final PanelTheme theme;
    private Map<PanelTab, ItemStack> tabs = Map.of();

    /** @param menuTab the destination whose server menu this screen shows ({@code EQUIPMENT}, a storage tab or {@code TRASH}) */
    public PanelShell(PanelTab menuTab) {
        this.menuTab = menuTab;
        this.theme = PanelTheme.of(menuTab);
    }

    /** The palette everything this screen paints itself uses. */
    public PanelTheme theme() {
        return theme;
    }

    /**
     * Resolves the strip and installs its buttons and the trash button for a {@code width} x {@code height} panel at
     * ({@code left}, {@code top}); call from {@code init()}. {@code local} switches between views inside the screen
     * (equipment only); {@code add} is the screen's widget installer.
     */
    public void install(Player player, int left, int top, int width, int height, PanelTab selected, Consumer<EquipmentTab> local,
                        Consumer<AbstractWidget> add) {
        tabs = PanelTabState.visible(player, selected);
        // This screen is the arrival of any pending switch: settle it before the buttons read it, or the strip of the
        // very screen the switch opened would be built inactive and the player stuck on it.
        boolean active = settle(PanelTransitions.CLIENT, menuTab.target());
        EquipmentPanelTabs.buttons(theme, left, top, tabs, selected, local, active).forEach(add);
        if (PanelTrashAction.available(menuTab)) {
            Rect bounds = PanelActionLayout.trash(width, height).offset(left, top);
            PanelActionButton trash = new PanelActionButton(theme, bounds, TRASH_ICON,
                    Component.translatable(menuTab == PanelTab.TRASH ? "evileye_client.equipment.trash.leave" : "evileye_client.equipment.trash"),
                    menuTab == PanelTab.TRASH, () -> PanelTrashAction.press(menuTab));
            trash.active = active;
            add.accept(trash);
        }
    }

    /** Tells {@code transitions} a screen for {@code target} opened; true when the strip may be used (nothing else pending). */
    static boolean settle(PanelTransitions transitions, String target) {
        transitions.opened(target);
        return !transitions.pending();
    }

    /** {@link #install} for a screen that shows one destination only (a storage tab, the Trash Can). */
    public void install(Player player, int left, int top, int width, int height, Consumer<AbstractWidget> add) {
        install(player, left, top, width, height, menuTab, ignored -> { }, add);
    }

    /** From {@code containerTick}: runs {@code rebuild} and returns true when the visible-tab set changed. */
    public boolean rebuildIfTabsChanged(Player player, PanelTab selected, Runnable rebuild) {
        if (PanelTabState.visible(player, selected).keySet().equals(tabs.keySet())) {
            return false;
        }
        rebuild.run();
        return true;
    }

    /** Paints the panel frame joined to the selected tab (closed on top when no strip tab is selected). */
    public void frame(GuiGraphics g, int left, int top, int width, int height, PanelTab selected) {
        EquipmentPanelPainter.frame(g, theme, left, top, width, height, PanelTabState.selectedRect(tabs, selected));
    }

    /** From {@code removed}: forgets in-flight mouse gestures. */
    public void removed() {
        MouseGestures.resetInput();
    }
}
