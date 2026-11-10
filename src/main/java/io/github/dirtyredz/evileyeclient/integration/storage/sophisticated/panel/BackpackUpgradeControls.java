package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.EmbeddedBackpackScreens;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.SettingsTabBaseAccess;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.UpgradeSettingsTabAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackControlsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTabControl;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The Backpack tab's dock widgets and the native controls placed in it: the settings button (Sophisticated's own
 * {@code openSettings}, whose round trip Tweaks turns back into this tab), one launcher per upgrade slot whose upgrade
 * has a tab (a small chevron under its enable switch; it clicks the native tab's icon, so opening, closing, the open-tab id and the one-open-tab rule stay
 * Sophisticated's), the page arrows, and Sophisticated's own enable switches moved into each vertical group. The registered tabs
 * are looked up through their containers, so any upgrade with a tab gets a launcher, not a fixed list.
 */
final class BackpackUpgradeControls {
    private static final int OFF_PANEL = -10000;
    private static final int SETTINGS_FACE = 0xffc6c6c6;
    /** Where {@code StorageScreenBase.addUpgradeSwitches} puts switch {@code slot}: x = left - 22, y = top + 8 + 16 * slot. */
    private static final int NATIVE_SWITCH_X = -22;
    private static final int NATIVE_SWITCH_TOP = 8;
    private static final int NATIVE_SWITCH_PITCH = 16;

    private final StorageContainerMenuBase<?> menu;
    private final PanelTheme theme;
    private final Runnable changed;
    private final List<DockButton> launchers = new ArrayList<>();
    private final Map<ToggleButton<Boolean>, Integer> switchSlots = new IdentityHashMap<>();
    private Map<Integer, UpgradeSettingsTab<?>> tabs = Map.of();
    private UpgradeSettingsTab<?> openTab;
    private DockButton settings;
    private DockButton previous;
    private DockButton next;
    private BackpackControlsLayout dock;
    private int page;

    /** @param changed run after a launcher or arrow changed what the dock shows (the screen lays out again) */
    BackpackUpgradeControls(StorageContainerMenuBase<?> menu, PanelTheme theme, Runnable changed) {
        this.menu = menu;
        this.theme = theme;
        this.changed = changed;
    }

    int page() {
        return page;
    }

    /** Creates the dock's widgets for {@code dock}; call from {@code init()} (widgets are cleared on every init). */
    void install(BackpackControlsLayout dock, Consumer<AbstractWidget> add) {
        this.dock = dock;
        page = dock.clampPage(page);
        launchers.clear();
        switchSlots.clear();
        settings = new DockButton(theme, BackpackUpgradeControls::settingsIcon,
                () -> Component.translatable("evileye_client.backpack.settings"), () -> false,
                () -> EmbeddedBackpackScreens.openSettings(menu));
        add.accept(settings);
        for (int i = 0; i < dock.upgradeSlots(); i++) {
            int slot = i;
            DockButton launcher = new DockButton(theme, BackpackUpgradeControls::chevron,
                    () -> launcherLabel(slot), () -> tabs.get(slot) != null && tabs.get(slot) == openTab, () -> toggle(slot));
            launchers.add(launcher);
            add.accept(launcher);
        }
        previous = new DockButton(theme, (g, b) -> arrow(g, b, "↑"), this::pageLabel, () -> false, () -> turn(-1));
        next = new DockButton(theme, (g, b) -> arrow(g, b, "↓"), this::pageLabel, () -> false, () -> turn(1));
        add.accept(previous);
        add.accept(next);
    }

    /** Pages the dock by {@code delta}; true when the page changed. */
    boolean turn(int delta) {
        if (dock == null) {
            return false;
        }
        int target = dock.clampPage(page + delta);
        if (target == page) {
            return false;
        }
        page = target;
        changed.run();
        return true;
    }

    /**
     * Reads the controller's tabs (by upgrade slot) and places every dock widget and native switch for a panel at
     * ({@code left}, {@code top}). {@code switches} is the screen's live switch set; {@code remove} drops a widget from
     * the screen (switches the native listener replaced stay in the screen's children otherwise).
     * {@code coveredByOpenTab} says which part of the panel an open upgrade tab hides; the settings button hides with it.
     */
    void place(UpgradeSettingsTabControl control, int left, int top, Set<ToggleButton<Boolean>> switches,
               Consumer<GuiEventListener> remove, Predicate<Rect> coveredByOpenTab) {
        tabs = tabsBySlot(control);
        openTab = BackpackUpgradeViewport.open(control);
        page = dock.clampPage(page);
        put(settings, dock.settings(), left, top, !coveredByOpenTab.test(dock.settings()));
        for (int slot = 0; slot < launchers.size(); slot++) {
            put(launchers.get(slot), dock.launcher(slot, page), left, top, tabs.get(slot) != null);
        }
        put(previous, dock.previous(), left, top, page > 0);
        put(next, dock.next(), left, top, page < dock.pages() - 1);
        placeSwitches(switches, left, top, remove);
    }

    /** The upgrade tab of each upgrade slot, found through the containers the tabs were built for. */
    private Map<Integer, UpgradeSettingsTab<?>> tabsBySlot(UpgradeSettingsTabControl control) {
        Map<Integer, UpgradeSettingsTab<?>> out = new HashMap<>();
        if (control == null) {
            return out;
        }
        Map<Integer, UpgradeContainerBase<?, ?>> containers = menu.getUpgradeContainers();
        for (GuiEventListener child : control.children()) {
            if (child instanceof UpgradeSettingsTab<?> tab) {
                UpgradeContainerBase<?, ?> container = ((UpgradeSettingsTabAccess) (Object) tab).evileye$container();
                for (Map.Entry<Integer, UpgradeContainerBase<?, ?>> entry : containers.entrySet()) {
                    if (entry.getValue() == container) {
                        out.put(entry.getKey(), tab);
                    }
                }
            }
        }
        return out;
    }

    private void placeSwitches(Set<ToggleButton<Boolean>> switches, int left, int top, Consumer<GuiEventListener> remove) {
        for (ToggleButton<Boolean> stale : new ArrayList<>(switchSlots.keySet())) {
            if (!switches.contains(stale)) {
                switchSlots.remove(stale);
                remove.accept(stale);
            }
        }
        for (ToggleButton<Boolean> toggle : switches) {
            Integer slot = switchSlots.computeIfAbsent(toggle, t -> nativeSlot(t, left, top));
            Rect area = slot < 0 ? null : dock.toggle(slot, page);
            if (area == null) {
                toggle.setPosition(new Position(OFF_PANEL, OFF_PANEL));
                toggle.setVisible(false);
            } else {
                toggle.setPosition(new Position(left + area.x(), top + area.y()));
                toggle.setVisible(true);
            }
        }
    }

    /** The upgrade slot a freshly built native switch stands for, from where Sophisticated put it; -1 if not there. */
    private static int nativeSlot(ToggleButton<Boolean> toggle, int left, int top) {
        int offset = toggle.getY() - top - NATIVE_SWITCH_TOP;
        if (toggle.getX() != left + NATIVE_SWITCH_X || offset < 0 || offset % NATIVE_SWITCH_PITCH != 0) {
            return -1;
        }
        return offset / NATIVE_SWITCH_PITCH;
    }

    private static void put(DockButton button, Rect area, int left, int top, boolean available) {
        boolean shown = area != null && available;
        button.visible = shown;
        button.active = shown;
        if (shown) {
            button.setRectangle(area.width(), area.height(), left + area.x(), top + area.y());
        } else {
            button.setPosition(OFF_PANEL, OFF_PANEL);
        }
    }

    private void toggle(int slot) {
        UpgradeSettingsTab<?> tab = tabs.get(slot);
        if (tab != null) {
            ((SettingsTabBaseAccess) (Object) tab).evileye$clickIcon(0);
            changed.run();
        }
    }

    /** The upgrade installed in upgrade slot {@code slot}. */
    private ItemStack upgrade(int slot) {
        return menu.getSlot(menu.getFirstUpgradeSlot() + slot).getItem();
    }

    private Component launcherLabel(int slot) {
        Component name = upgrade(slot).getHoverName();
        boolean open = tabs.get(slot) != null && tabs.get(slot) == openTab;
        return Component.translatable(open ? "evileye_client.backpack.upgrade.close" : "evileye_client.backpack.upgrade.open", name);
    }

    private Component pageLabel() {
        return Component.translatable("evileye_client.backpack.upgrade.page", page + 1, dock == null ? 1 : dock.pages());
    }

    /**
     * Sophisticated's settings glyph is dark grey and meant for its light button face; on the panel's dark button it
     * vanished, so it is drawn on a light face of its own.
     */
    private static void settingsIcon(GuiGraphics g, DockButton button) {
        g.fill(button.getX() + 1, button.getY() + 1, button.getX() + button.getWidth() - 1, button.getY() + button.getHeight() - 1,
                SETTINGS_FACE);
        g.blit(GuiHelper.ICONS, button.getX() + 1, button.getY() + 1, 16, 96, 16, 16, 256, 256);
    }

    /** A small right-pointing chevron on the 6 x 6 launcher: the slot's upgrade tab opens from it. */
    private static void chevron(GuiGraphics g, DockButton button) {
        int x = button.getX() + 2, y = button.getY() + 1;
        g.fill(x, y, x + 1, y + 1, 0xffffffff);
        g.fill(x + 1, y + 1, x + 2, y + 2, 0xffffffff);
        g.fill(x, y + 2, x + 1, y + 3, 0xffffffff);
    }

    private static void arrow(GuiGraphics g, DockButton button, String text) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, text, button.getX() + (button.getWidth() - font.width(text) + 1) / 2, button.getY() + 5, 0xffffffff, false);
    }

    /** A square dock button framed in the panel theme; what it draws, says and does is the caller's. */
    static final class DockButton extends AbstractButton {
        interface Icon {
            void draw(GuiGraphics g, DockButton button);
        }

        interface Label {
            Component get();
        }

        interface Selected {
            boolean get();
        }

        private final PanelTheme theme;
        private final Icon icon;
        private final Label label;
        private final Selected selected;
        private final Runnable action;
        private Component shownLabel;

        DockButton(PanelTheme theme, Icon icon, Label label, Selected selected, Runnable action) {
            super(OFF_PANEL, OFF_PANEL, BackpackControlsLayout.SIZE, BackpackControlsLayout.SIZE, Component.empty());
            this.theme = theme;
            this.icon = icon;
            this.label = label;
            this.selected = selected;
            this.action = action;
            visible = false;
            active = false;
        }

        @Override
        public void onPress() {
            action.run();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            Component text = label.get();
            if (!text.equals(shownLabel)) {
                shownLabel = text;
                setMessage(text);
                setTooltip(Tooltip.create(text));
            }
            int x = getX(), y = getY(), right = x + width, bottom = y + height;
            boolean on = selected.get();
            g.fill(x, y, right, bottom, isHoveredOrFocused() || on ? theme.borderHover() : theme.border());
            g.fill(x + 1, y + 1, right - 1, bottom - 1, on ? theme.panel() : theme.tabIdle());
            icon.draw(g, this);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
