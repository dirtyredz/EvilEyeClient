package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelPainter;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentTabButton;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.function.Consumer;

/**
 * The panel shell the three panel screens (equipment, embedded backpack, Ender) share, composed in rather than
 * inherited because the backpack screen already has a fixed superclass. One instance per screen, built for the
 * server menu the screen shows. It owns the tab strip's state and buttons, tells {@link PanelTransitions} the screen
 * opened, notices when the visible-tab set changes, paints the frame behind the strip and drops gesture state when
 * the screen goes away.
 */
public final class PanelShell {
    private final PanelTab menuTab;
    private Map<PanelTab, ItemStack> tabs = Map.of();

    /** @param menuTab the tab whose server menu this screen shows ({@code EQUIPMENT}, {@code BACKPACK} or {@code ENDER}) */
    public PanelShell(PanelTab menuTab) {
        this.menuTab = menuTab;
    }

    /**
     * Resolves the strip and installs its buttons at ({@code left}, {@code top}); call from {@code init()}. {@code local}
     * switches between views inside the screen (equipment only); {@code add} is the screen's widget installer.
     */
    public void install(Player player, int left, int top, PanelTab selected, Consumer<EquipmentTab> local,
                        Consumer<EquipmentTabButton> add) {
        tabs = PanelTabState.visible(player, selected);
        // This screen is the arrival of any pending switch: settle it before the buttons read it, or the strip of the
        // very screen the switch opened would be built inactive and the player stuck on it.
        boolean active = settle(PanelTransitions.CLIENT, menuTab.target());
        EquipmentPanelTabs.buttons(left, top, tabs, selected, local, active).forEach(add);
    }

    /** Tells {@code transitions} a screen for {@code target} opened; true when the strip may be used (nothing else pending). */
    static boolean settle(PanelTransitions transitions, String target) {
        transitions.opened(target);
        return !transitions.pending();
    }

    /** {@link #install} for a screen that shows one view only (backpack, Ender). */
    public void install(Player player, int left, int top, Consumer<EquipmentTabButton> add) {
        install(player, left, top, menuTab, ignored -> { }, add);
    }

    /** From {@code containerTick}: runs {@code rebuild} and returns true when the visible-tab set changed. */
    public boolean rebuildIfTabsChanged(Player player, PanelTab selected, Runnable rebuild) {
        if (PanelTabState.visible(player, selected).keySet().equals(tabs.keySet())) {
            return false;
        }
        rebuild.run();
        return true;
    }

    /** Paints the panel frame joined to the selected tab. */
    public void frame(GuiGraphics g, int left, int top, int width, int height, PanelTab selected) {
        EquipmentPanelPainter.frame(g, left, top, width, height, PanelTabState.selectedRect(tabs, selected));
    }

    /** From {@code removed}: forgets in-flight mouse gestures. */
    public void removed() {
        MouseGestures.resetInput();
    }
}
