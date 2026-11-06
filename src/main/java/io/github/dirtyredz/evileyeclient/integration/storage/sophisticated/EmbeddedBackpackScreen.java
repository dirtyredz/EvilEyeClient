package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.ReflectionWarnings;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentPanelTabs;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelTransitions;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelPainter;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * The Backpack tab: Sophisticated Backpacks' own screen over the embedded backpack menu, under the panel's tab strip.
 * Every native control stays native (search, sort and sort-by, the transfer arrows, upgrade switches, the upgrade and
 * settings tabs with their own UI, the scroll panel), each sending Sophisticated's own packets; this subclass only
 * makes room for the strip, draws the panel frame behind the native background, adds the strip's tabs and keeps an
 * {@link EquipmentView} for the sidebar, gestures and recipe viewers.
 *
 * <p>Room for the strip ({@value EquipmentTab#FRAME_TOP} pixels): before the native layout runs, the private
 * {@code StorageScreenBase.updateDimensionsAndSlotPositions(int)} is re-run with the screen height minus the strip, so
 * the visible rows (and the scroll panel) fit below it; then {@code init()} runs with the height temporarily raised by
 * the strip, which centres strip plus screen as one block. If that method ever disappears the screen still works,
 * only without the reserved room (logged once). Relied-on layout methods are listed in docs/upstream-contracts.md.
 */
public class EmbeddedBackpackScreen extends BackpackScreen implements EquipmentView.Holder {
    private static final int STRIP = EquipmentTab.FRAME_TOP;
    private static final Method UPDATE_DIMENSIONS = updateDimensions();

    private final EquipmentView view = new EquipmentView();
    private Map<PanelTab, ItemStack> tabs = Map.of();

    public EmbeddedBackpackScreen(BackpackContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private static Method updateDimensions() {
        try {
            Method method = StorageScreenBase.class.getDeclaredMethod("updateDimensionsAndSlotPositions", int.class);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException | RuntimeException missing) {
            ReflectionWarnings.warnOnce("backpack.dimensions", "StorageScreenBase.updateDimensionsAndSlotPositions not found", missing);
            return null;
        }
    }

    @Override
    public EquipmentView equipmentView() {
        return view;
    }

    @Override
    protected void init() {
        if (UPDATE_DIMENSIONS != null) {
            try {
                UPDATE_DIMENSIONS.invoke(this, height - STRIP);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                ReflectionWarnings.warnOnce("backpack.dimensions.call", "could not reserve room for the tab strip", failure);
            }
        }
        height += STRIP;
        try {
            super.init();
        } finally {
            height -= STRIP;
        }
        tabs = EquipmentPanelTabs.visible(minecraft.player, PanelTab.BACKPACK);
        EquipmentPanelTabs.buttons(leftPos, topPos - STRIP, tabs, PanelTab.BACKPACK, ignored -> { }).forEach(this::addRenderableWidget);
        PanelTransitions.CLIENT.opened(PanelTab.BACKPACK.target());
        updateView();
    }

    /** Storage, player and upgrade slots as the panel's consumers see them; hidden (scrolled-out) slots are off screen. */
    private void updateView() {
        Kind[] kinds = new Kind[menu.slots.size()];
        boolean[] onScreen = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            Slot slot = menu.slots.get(i);
            kinds[i] = menu.isStorageInventorySlot(i) ? Kind.STORAGE : slot.container instanceof Inventory ? Kind.INVENTORY : Kind.UPGRADE;
            onScreen[i] = slot.isActive() && slot.x > -1000 && slot.y > -1000;
        }
        view.update(new Rect2i(leftPos, topPos - STRIP, imageWidth, imageHeight + STRIP), kinds, onScreen, false);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!EquipmentPanelTabs.visible(minecraft.player, PanelTab.BACKPACK).keySet().equals(tabs.keySet())) {
            rebuildWidgets();
            return;
        }
        updateView();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        boolean handled = super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        updateView();
        return handled;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        EquipmentPanelPainter.frame(g, leftPos, topPos - STRIP, imageWidth, imageHeight + STRIP,
                EquipmentPanelTabs.selectedRect(tabs, PanelTab.BACKPACK));
        super.renderBg(g, partialTick, mouseX, mouseY);
    }

    @Override
    public void removed() {
        super.removed();
        MouseGestures.resetInput();
    }
}
