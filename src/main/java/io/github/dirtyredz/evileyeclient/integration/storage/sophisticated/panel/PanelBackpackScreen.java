package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.StorageScreenBaseAccess;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.mixin.UpgradeSettingsTabAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.backpack.BackpackControlsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.PanelStorageSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.SlotClassification;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelShell;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelStoragePainter;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.SBPTranslationHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTabControl;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The equipment panel's Backpack tab: a real {@link StorageScreenBase} over Evil Eye Tweaks' embedded backpack menu, so
 * every registered upgrade tab, upgrade slot, enable switch, error overlay and recipe-viewer hook keeps working through
 * Sophisticated's own code, while the panel owns the geometry and the presentation. Not a {@code BackpackScreen}
 * subclass and never a second hidden screen.
 *
 * <ul>
 *   <li>Geometry: Sophisticated's protected slot-placement hooks (called from its constructor, on resize, after an
 *       upgrade change and on a settings reload) all place the panel's way; before {@code init} they do nothing (the
 *       constructor calls them before this class's fields exist).</li>
 *   <li>Presentation: the panel frame, model, storage and inventory blocks ({@link PanelStoragePainter}); the dock
 *       right of the inventory ({@link BackpackUpgradeControls}); the open upgrade tab inward over the panel
 *       ({@link BackpackUpgradeViewport}), drawn after the frame. Native search, sort, transfer buttons, storage scroll
 *       panel and inventory columns are not used (protected overrides here, scoped seams in the mixin package).</li>
 *   <li>Slots: storage and player slots by the panel's layout, upgrade slots by {@link BackpackUpgradeSlots}; every slot
 *       keeps its {@code Slot.index} and the view classifies them by it.</li>
 * </ul>
 * The layout is re-applied whenever the controller, the open tab, its size, the scrolls or the page change
 * ({@link #sync}), which covers upgrade changes, settings returns and resizes.
 */
public final class PanelBackpackScreen extends StorageScreenBase<BackpackContainer> implements EquipmentView.Holder, BackpackPanelHost {
    private final EquipmentView view;
    private final PanelShell shell;
    private final BackpackUpgradeControls controls;
    private final BackpackUpgradeViewport viewport;
    private EquipmentStorageLayout layout;
    private BackpackControlsLayout dock;
    private int capacity;
    private int scroll;
    private boolean tooSmall;
    private float partialTick;
    private State laidOut;

    /** What the last layout was computed for; any difference lays the panel out again. */
    private record State(UpgradeSettingsTabControl control, UpgradeSettingsTab<?> open, int openWidth, int openHeight,
                         int tabScroll, int page, int scroll, int left, int top, int switches) {
    }

    public PanelBackpackScreen(BackpackContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.view = new EquipmentView();
        this.shell = new PanelShell(PanelTab.BACKPACK);
        this.viewport = new BackpackUpgradeViewport();
        this.controls = new BackpackUpgradeControls(menu, shell.theme(), this::layOut);
    }

    @Override
    public EquipmentView equipmentView() {
        return view;
    }

    @Override
    protected String getStorageSettingsTabTooltip() {
        return SBPTranslationHelper.INSTANCE.translGui("settings.tooltip");
    }

    /** The panel's action rail sorts; Sophisticated's sort buttons are never built. */
    @Override
    protected boolean shouldShowSortButtons() {
        return false;
    }

    /** No native search box: the panel has none (the search field stays null, which every reader checks). */
    @Override
    protected void addSearchBox() {
    }

    /** The upgrade slots live in the dock inside the panel, not in a column left of it. */
    @Override
    public Optional<Rect2i> getUpgradeSlotsRectangle() {
        return Optional.empty();
    }

    @Override
    protected void updateStorageSlotsPositions() {
        relocateIfReady();
    }

    @Override
    protected void updatePlayerSlotsPositions() {
        relocateIfReady();
    }

    @Override
    protected void updateExtraSlotsPositions() {
        relocateIfReady();
    }

    @Override
    protected void updateUpgradeSlotsPositions() {
        relocateIfReady();
    }

    @Override
    protected void init() {
        capacity = menu.getNumberOfStorageInventorySlots();
        layout = EquipmentStorageLayout.of(width, height, capacity);
        dock = new BackpackControlsLayout(layout.width(), layout.height(), menu.getNumberOfUpgradeSlots());
        tooSmall = !layout.fits(width, height);
        applyDimensions();
        super.init();
        scroll = layout.clampScroll(scroll);
        shell.install(minecraft.player, leftPos, topPos, imageWidth, imageHeight, this::addRenderableWidget);
        controls.install(dock, this::addRenderableWidget);
        Rect rail = dock.rail(layout.contentRight());
        view.setActionArea(rail == null ? null : new Rect2i(leftPos + rail.x(), topPos + rail.y(), rail.width(), rail.height()), true);
        laidOut = null;
        sync();
    }

    /** Sophisticated's geometry pass resets the size to its own; the panel's wins. */
    private void applyDimensions() {
        imageWidth = layout.width();
        imageHeight = layout.height();
        inventoryLabelX = EquipmentStorageLayout.GRID_X;
        inventoryLabelY = imageHeight - EquipmentStorageLayout.INVENTORY_BLOCK;
    }

    /** From Sophisticated's placement hooks: nothing before {@code init} (constructor time), else the panel's placement. */
    private void relocateIfReady() {
        if (layout == null || view == null) {
            return;
        }
        applyDimensions();
        relocate();
    }

    /** Lays the panel out again when anything it depends on changed (new controller, opened or resized tab, scrolls). */
    private void sync() {
        UpgradeSettingsTabControl control = getUpgradeSettingsControl();
        if (layout == null || control == null) {
            return;
        }
        UpgradeSettingsTab<?> open = BackpackUpgradeViewport.open(control);
        State state = new State(control, open, open == null ? 0 : open.getWidth(), open == null ? 0 : open.getHeight(),
                viewport.scroll(), controls.page(), scroll, leftPos, topPos, access().evileye$upgradeSwitches().size());
        if (!state.equals(laidOut)) {
            layOut();
        }
    }

    /** Places the controller, the dock and every slot. */
    private void layOut() {
        UpgradeSettingsTabControl control = getUpgradeSettingsControl();
        if (layout == null || control == null) {
            return;
        }
        viewport.place(control, dock, leftPos, topPos);
        controls.place(control, leftPos, topPos, access().evileye$upgradeSwitches(), this::removeWidget);
        relocate();
        UpgradeSettingsTab<?> open = BackpackUpgradeViewport.open(control);
        laidOut = new State(control, open, open == null ? 0 : open.getWidth(), open == null ? 0 : open.getHeight(),
                viewport.scroll(), controls.page(), scroll, leftPos, topPos, access().evileye$upgradeSwitches().size());
    }

    /** Puts every storage, player and upgrade slot where the panel draws it and publishes what input may reach. */
    private void relocate() {
        SlotClassification placed = new SlotClassification(menu.getTotalSlotsNumber());
        PanelStorageSlotPlacer.place(menu.slots, BackpackUpgradeSlots.storageSlots(menu), layout, scroll, Kind.STORAGE,
                viewport::covers, placed);
        UpgradeSettingsTab<?> open = BackpackUpgradeViewport.open(getUpgradeSettingsControl());
        BackpackUpgradeSlots.place(menu, dock, controls.page(), viewport.viewport(),
                open == null ? null : ((UpgradeSettingsTabAccess) (Object) open).evileye$container(), placed);
        view.update(new Rect2i(leftPos, topPos, imageWidth, imageHeight), placed.kinds(), placed.onScreen(), false);
        List<Rect2i> reserved = new ArrayList<>();
        for (Rect r : dock.reserved()) {
            reserved.add(new Rect2i(leftPos + r.x(), topPos + r.y(), r.width(), r.height()));
        }
        if (viewport.clip() != null) {
            reserved.add(viewport.clip());
        }
        view.setReservations(reserved);
        MouseGestures.resetInput();
        isQuickCrafting = false;
        quickCraftSlots.clear();
    }

    private StorageScreenBaseAccess access() {
        return (StorageScreenBaseAccess) (Object) this;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (tooSmall) {
            tooSmall = false;
            minecraft.player.displayClientMessage(Component.translatable("evileye_client.equipment.too_small"), false);
            minecraft.player.closeContainer();
            return;
        }
        if (!shell.rebuildIfTabsChanged(minecraft.player, PanelTab.BACKPACK, this::rebuildWidgets)) {
            sync();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.partialTick = partialTick;
        sync();
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        shell.frame(g, leftPos, topPos, imageWidth, imageHeight, PanelTab.BACKPACK);
        if (!viewport.covers(new Rect(32, 54, 64, 72))) {
            PanelStoragePainter.doll(g, leftPos, topPos, mouseX, mouseY, minecraft.player);
        }
        PanelStoragePainter.storage(g, font, shell.theme(), leftPos, topPos, layout, scroll, capacity, title);
        List<SlotGroup> upgradeCells = new ArrayList<>();
        for (int slot = 0; slot < dock.upgradeSlots(); slot++) {
            Rect cell = dock.slotCell(slot, controls.page());
            if (cell != null) {
                upgradeCells.add(new SlotGroup(cell.x(), cell.y(), 1, 1, slot));
            }
        }
        PanelStoragePainter.groups(g, leftPos, topPos, upgradeCells);
    }

    /**
     * Inside the native draw, after the frame, widgets and player slots: the open upgrade tab (clipped), then the storage
     * slots and the upgrade slots on top of it. Headings are drawn with the panel.
     */
    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.pose().pushPose();
        g.pose().translate(-leftPos, -topPos, 0);
        viewport.render(g, getUpgradeSettingsControl(), mouseX, mouseY, partialTick);
        g.pose().popPose();
        renderInventorySlots(g, mouseX, mouseY, true);
        access().evileye$renderUpgradeSlots(g, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        sync();
        boolean handled = viewport.routeInput(getUpgradeSettingsControl(), mouseX, mouseY,
                () -> PanelBackpackScreen.super.mouseClicked(mouseX, mouseY, button));
        sync();
        return handled;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean handled = viewport.routeInput(getUpgradeSettingsControl(), mouseX, mouseY,
                () -> PanelBackpackScreen.super.mouseReleased(mouseX, mouseY, button));
        sync();
        return handled;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return viewport.routeInput(getUpgradeSettingsControl(), mouseX, mouseY,
                () -> PanelBackpackScreen.super.mouseDragged(mouseX, mouseY, button, dragX, dragY));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        sync();
        if (access().evileye$modalOverlay() != null || scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int direction = -(int) Math.signum(scrollY);
        if (viewport.inClip(mouseX, mouseY)) {
            if (!super.mouseScrolled(mouseX, mouseY, scrollX, scrollY) && viewport.scrollBy(direction * EquipmentStorageLayout.SLOT)) {
                layOut();
            }
            return true;
        }
        if (dock.dock().offset(leftPos, topPos).contains(mouseX, mouseY)) {
            controls.turn(direction);
            return true;
        }
        Rect grid = layout.grid().offset(leftPos, topPos);
        if (layout.maxScroll() > 0 && grid.contains(mouseX, mouseY)) {
            int next = layout.clampScroll(scroll + direction);
            if (next != scroll) {
                scroll = next;
                layOut();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** Escape closes an open upgrade tab first (after any native overlay or focused text box), then the panel. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        sync();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && access().evileye$modalOverlay() == null && !isTextBoxFocused()) {
            UpgradeSettingsTab<?> open = BackpackUpgradeViewport.open(getUpgradeSettingsControl());
            if (open != null) {
                open.close();
                layOut();
                return true;
            }
        }
        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
        sync();
        return handled;
    }

    @Override
    public void removed() {
        super.removed();
        shell.removed();
    }
}
