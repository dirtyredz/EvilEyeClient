package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SettingsReturnSwap;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.SettingsScreenAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackSettingsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.SlotClassification;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelShell;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackSettingsScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.TemplatePersistanceControl;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;

import java.util.function.BooleanSupplier;

/**
 * Real settings menu and native category/ghost-slot behavior, with panel-owned geometry only. This class composes the
 * lifecycle (init, return to the inventory, cleanup) and the native callbacks; the category dock is
 * {@link SettingsDockViewport} and the ghost grid {@link SettingsGhostSlots}.
 */
public final class PanelBackpackSettingsScreen extends BackpackSettingsScreen
        implements EquipmentView.Holder, BackpackSettingsPanelHost {
    private final EquipmentView view = new EquipmentView();
    private final PanelShell shell = new PanelShell(PanelTab.BACKPACK);
    private final SettingsDockViewport dock = new SettingsDockViewport();
    private final SettingsGhostSlots ghosts = new SettingsGhostSlots();
    private BackpackSettingsLayout layout;
    private boolean returning;
    private String exitTrigger = "escape-key";

    public PanelBackpackSettingsScreen(SettingsContainerMenu<?> menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public EquipmentView equipmentView() { return view; }

    @Override public boolean settingsDockContains(double x, double y) {
        return dock.contains(x, y);
    }

    @Override protected void init() {
        // The superclass constructor already built a controller. Measure closed tabs' full contents as well.
        int tabWidth = SettingsDockViewport.widestTab(SettingsDockViewport.tabs(getSettingsTabControl()));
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
            exitTrigger = "window-too-small";
            sendStorageInventoryScreenOpenMessage();
        } else {
            shell.rebuildIfTabsChanged(minecraft.player, PanelTab.BACKPACK, this::rebuildWidgets);
        }
    }

    private void place() {
        if (layout == null) return;
        dock.place(getSettingsTabControl(), layout, leftPos, topPos);
        SlotClassification placed = ghosts.place(menu.ghostSlots, menu.getNumberOfSlots(), layout);
        setVisibleSlotsCount(Math.min(menu.ghostSlots.size(), layout.columns() * layout.rows()));
        view.update(new Rect2i(leftPos, topPos, imageWidth, imageHeight), placed.kinds(), placed.onScreen(), false);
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
        dock.render(g, getSettingsTabControl(), mouseX, mouseY, partialTick, shell.theme());
        templates().render(g, mouseX, mouseY, partialTick);
        if (layout.maxGridScroll() > 0) {
            g.drawString(font, (ghosts.scroll() + 1) + "/" + (layout.maxGridScroll() + 1), grid.x(), topPos + 32, 0xffdddddd, false);
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        renderInventorySlots(g, mouseX, mouseY, true);
    }

    private boolean route(double x, double y, BooleanSupplier action) {
        return dock.routeInput(getSettingsTabControl(), x, y, action);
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
        if (dock.contains(x, y)) {
            dock.scrolled(dx, dy, hasShiftDown(), () -> super.mouseScrolled(x, y, dx, dy));
        } else if (layout.grid().offset(leftPos, topPos).contains(x, y)) {
            ghosts.scrollBy(-(int) Math.signum(dy));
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
            SettingsReturnSwap.exitRequested(exitTrigger, menu.getStorageWrapper().getContentsUuid().orElse(null));
            super.sendStorageInventoryScreenOpenMessage();
        }
    }

    @Override public void removed() { super.removed(); shell.removed(); }
}
