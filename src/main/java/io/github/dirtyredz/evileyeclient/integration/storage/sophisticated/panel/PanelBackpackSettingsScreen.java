package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.SettingsScreenAccess;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.SettingsTabBaseAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.BackpackSettingsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.PanelStorageSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelShell;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackSettingsScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.Tab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.SettingsTabBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.TemplatePersistanceControl;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;

import java.util.List;
import java.util.function.BooleanSupplier;

/** Real settings menu and native category/ghost-slot behavior, with panel-owned geometry only. */
public final class PanelBackpackSettingsScreen extends BackpackSettingsScreen
        implements EquipmentView.Holder, BackpackSettingsPanelHost {
    private final EquipmentView view = new EquipmentView();
    private final PanelShell shell = new PanelShell(PanelTab.BACKPACK);
    private BackpackSettingsLayout layout;
    private int dockScroll;
    private int gridScroll;
    private int contentHeight;
    private int tabWidth;
    private int horizontalScroll;
    private boolean returning;

    public PanelBackpackSettingsScreen(SettingsContainerMenu<?> menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public EquipmentView equipmentView() { return view; }

    @Override public boolean settingsDockContains(double x, double y) {
        return layout != null && layout.dock().offset(leftPos, topPos).contains(x, y);
    }

    private List<Tab> tabs() {
        return getSettingsTabControl().children().stream().filter(Tab.class::isInstance).map(Tab.class::cast).toList();
    }

    @Override protected void init() {
        // The superclass constructor already built a controller. Measure closed tabs' full contents as well.
        tabWidth = widestTab(tabs());
        layout = BackpackSettingsLayout.of(width, height, tabWidth, menu.ghostSlots.size());
        imageWidth = layout.width();
        imageHeight = layout.height();
        super.init();
        shell.install(minecraft.player, leftPos, topPos, imageWidth, imageHeight, this::addRenderableWidget);
        templates().setPosition(new Position(leftPos + layout.templates().x(), topPos + layout.templates().y()));
        view.setActionArea(null, true);
        place();
    }

    private TemplatePersistanceControl templates() {
        return ((SettingsScreenAccess) (Object) this).evileye$templates();
    }

    /** Constructor/resize calls this before init; placement waits until panel geometry exists. */
    @Override protected void updateStorageSlotsPositions() { }

    @Override public int getSlotsOnLine() { return layout == null ? 9 : layout.columns(); }

    @Override protected void containerTick() {
        super.containerTick();
        if (width < imageWidth + 8 || height < imageHeight + 8) {
            sendStorageInventoryScreenOpenMessage();
        } else {
            shell.rebuildIfTabsChanged(minecraft.player, PanelTab.BACKPACK, this::rebuildWidgets);
        }
    }

    private void place() {
        if (layout == null) return;
        List<Tab> tabs = tabs();
        tabWidth = widestTab(tabs);
        contentHeight = tabs.stream().mapToInt(tab -> tab.getHeight() + 2).sum();
        dockScroll = layout.clampDockScroll(dockScroll, contentHeight);
        horizontalScroll = Math.clamp(horizontalScroll, 0, Math.max(0, tabWidth + 8 - layout.dock().width()));
        BackpackUpgradeViewport.moveControl(getSettingsTabControl(), leftPos + layout.dock().x() + 4,
                topPos + layout.dock().y());
        int y = topPos + layout.dock().y() - dockScroll;
        for (Tab tab : tabs) {
            BackpackUpgradeViewport.moveTab(tab, leftPos + layout.dock().x() + 4 - horizontalScroll, y);
            y += tab.getHeight() + 2;
        }
        gridScroll = layout.clampGridScroll(gridScroll);
        var placed = new PanelStorageSlotPlacer.Classification(menu.getNumberOfSlots());
        for (int i = 0; i < menu.ghostSlots.size(); i++) {
            var slot = menu.ghostSlots.get(i);
            placed.put(slot.index, Kind.UPGRADE, PanelStorageSlotPlacer.put(slot, layout.cell(i, gridScroll)));
        }
        setVisibleSlotsCount(Math.min(menu.ghostSlots.size(), layout.columns() * layout.rows()));
        view.update(new Rect2i(leftPos, topPos, imageWidth, imageHeight), placed.kinds(), placed.onScreen(), false);
    }

    private static int widestTab(List<Tab> tabs) {
        return tabs.stream().mapToInt(tab -> tab instanceof SettingsTabBase<?>
                ? ((SettingsTabBaseAccess) (Object) tab).evileye$openDimension().width() : tab.getWidth()).max().orElse(100);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        place();
        // Draw the dock under its clip; the settings mixin separately gates native tooltip dispatch.
        route(mouseX, mouseY, () -> { super.render(g, mouseX, mouseY, partialTick); return true; });
    }

    @Override protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        shell.frame(g, leftPos, topPos, imageWidth, imageHeight, PanelTab.BACKPACK);
        Rect grid = layout.grid().offset(leftPos, topPos);
        GuiHelper.renderSlotsBackground(g, grid.x(), grid.y(), layout.columns(), layout.rows(), 0);
        Rect clip = layout.dock().offset(leftPos, topPos);
        g.enableScissor(clip.x(), clip.y(), clip.x() + clip.width(), clip.y() + clip.height());
        // Visibility is disabled outside the clip for input/tooltips, but drawing still needs the whole viewport.
        tabs().forEach(tab -> tab.setVisible(true));
        getSettingsTabControl().render(g, clip.contains(mouseX, mouseY) ? mouseX : -10000,
                clip.contains(mouseX, mouseY) ? mouseY : -10000, partialTick);
        tabs().forEach(tab -> tab.setVisible(clip.contains(mouseX, mouseY)));
        g.disableScissor();
        if (contentHeight > clip.height()) {
            int thumb = Math.max(8, clip.height() * clip.height() / contentHeight);
            int top = clip.y() + (clip.height() - thumb) * dockScroll / (contentHeight - clip.height());
            g.fill(clip.right() - 2, clip.y(), clip.right(), clip.bottom(), shell.theme().border());
            g.fill(clip.right() - 2, top, clip.right(), top + thumb, shell.theme().borderHover());
        }
        templates().render(g, mouseX, mouseY, partialTick);
        if (layout.maxGridScroll() > 0) {
            g.drawString(font, (gridScroll + 1) + "/" + (layout.maxGridScroll() + 1), grid.x(), topPos + 32, 0xffdddddd, false);
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        renderInventorySlots(g, mouseX, mouseY, true);
    }

    private boolean route(double x, double y, BooleanSupplier action) {
        if (layout == null) return action.getAsBoolean();
        boolean inside = layout.dock().offset(leftPos, topPos).contains(x, y);
        tabs().forEach(tab -> tab.setVisible(inside));
        try { return action.getAsBoolean(); }
        finally { tabs().forEach(tab -> tab.setVisible(true)); }
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        boolean handled = route(x, y, () -> super.mouseClicked(x, y, button));
        place();
        return handled;
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        return route(x, y, () -> super.mouseReleased(x, y, button));
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return route(x, y, () -> super.mouseDragged(x, y, button, dx, dy));
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (layout.dock().offset(leftPos, topPos).contains(x, y)) {
            if (hasShiftDown() || dx != 0) horizontalScroll += -(int) Math.signum(dx != 0 ? dx : dy) * 18;
            else if (!super.mouseScrolled(x, y, dx, dy)) dockScroll += -(int) Math.signum(dy) * 18;
        } else if (layout.grid().offset(leftPos, topPos).contains(x, y)) {
            gridScroll += -(int) Math.signum(dy);
        } else return route(x, y, () -> super.mouseScrolled(x, y, dx, dy));
        place();
        return true;
    }

    @Override protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        return !new Rect(leftPos, topPos, imageWidth, imageHeight).contains(x, y);
    }

    @Override protected void sendStorageInventoryScreenOpenMessage() {
        if (!returning) {
            returning = true;
            super.sendStorageInventoryScreenOpenMessage();
        }
    }

    @Override public void removed() { super.removed(); shell.removed(); }
}
