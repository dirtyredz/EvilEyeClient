package io.github.dirtyredz.evileyeclient.inventory.equipment.storage;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentPanelTabs;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelTransitions;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelPainter;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelStyle;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroupPainter;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The Ender tab: Evil Eye Tweaks' ender storage menu (storage slots, then 27 main and 9 hotbar slots) inside the
 * panel shell. The storage grid grows to the screen and then scrolls whole rows; every slot keeps its server index,
 * scrolling only moves which ones are on the panel. Slots scrolled out of view leave the panel entirely, so nothing
 * can hover, drag or gesture into them. Names no Tweaks type: capacity and the locked source slot come from the
 * description. A Pouch or Bag screen has no controls of its own, so there is no native-view escape here.
 */
public final class EnderStorageScreen extends AbstractContainerScreen<AbstractContainerMenu> implements EquipmentView.Holder {
    private static final int PLAYER_SLOTS = 36;

    private final EquipmentView view = new EquipmentView();
    private final int capacity;
    private final int locked;
    private EquipmentStorageLayout layout;
    private Map<PanelTab, ItemStack> tabs = Map.of();
    private int scroll;
    private boolean tooSmall;

    private EnderStorageScreen(AbstractContainerMenu menu, Inventory inventory, Component title, int capacity, int locked) {
        super(menu, inventory, title);
        this.capacity = capacity;
        this.locked = locked;
    }

    /** The screen for an ender storage menu described by {@code description}; null when the menu does not match it. */
    public static Screen create(AbstractContainerMenu menu, CompoundTag description) {
        int capacity = description.getInt("Capacity");
        if (capacity < 1 || capacity + PLAYER_SLOTS != menu.slots.size()) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Component title = minecraft.player == null ? Component.empty() : Component.translatable("evileye_client.equipment.ender");
        return new EnderStorageScreen(menu, minecraft.player.getInventory(), title, capacity, description.getInt("Locked"));
    }

    @Override
    public EquipmentView equipmentView() {
        return view;
    }

    @Override
    protected void init() {
        layout = EquipmentStorageLayout.of(width, height, capacity);
        tooSmall = !layout.fits(width, height);
        imageWidth = layout.width();
        imageHeight = layout.height();
        super.init();
        scroll = layout.clampScroll(scroll);
        tabs = EquipmentPanelTabs.visible(minecraft.player, PanelTab.ENDER);
        EquipmentPanelTabs.buttons(leftPos, topPos, tabs, PanelTab.ENDER, ignored -> { }).forEach(this::addRenderableWidget);
        PanelTransitions.CLIENT.opened(PanelTab.ENDER.target());
        relocate();
    }

    /** Puts every slot where the panel draws it; storage rows scrolled out of view leave the panel. */
    private void relocate() {
        Kind[] kinds = new Kind[menu.slots.size()];
        boolean[] onScreen = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            Rect cell;
            if (i < capacity) {
                kinds[i] = Kind.STORAGE;
                cell = layout.cell(i, scroll);
            } else {
                kinds[i] = Kind.INVENTORY;
                int player = i - capacity;
                cell = player < 27 ? layout.inventory(player) : layout.hotbar(player - 27);
            }
            if (cell == null) {
                EquipmentSlotPlacer.moveOff(menu.slots.get(i));
            } else {
                EquipmentSlotPlacer.move(menu.slots.get(i), cell);
                onScreen[i] = true;
            }
        }
        view.update(new Rect2i(leftPos, topPos, imageWidth, imageHeight), kinds, onScreen, false);
        MouseGestures.resetInput();
        isQuickCrafting = false;
        quickCraftSlots.clear();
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
        if (!EquipmentPanelTabs.visible(minecraft.player, PanelTab.ENDER).keySet().equals(tabs.keySet())) {
            rebuildWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        Rect grid = layout.grid().offset(leftPos, topPos);
        if (layout.maxScroll() > 0 && scrollY != 0 && grid.contains(mouseX, mouseY)) {
            int next = layout.clampScroll(scroll - (int) Math.signum(scrollY));
            if (next != scroll) {
                scroll = next;
                relocate();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        EquipmentPanelPainter.frame(g, leftPos, topPos, imageWidth, imageHeight, EquipmentPanelTabs.selectedRect(tabs, PanelTab.ENDER));
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, leftPos + 32, topPos + 54, leftPos + 96, topPos + 126, 30, 0.0625F,
                mouseX, mouseY, minecraft.player);
        EquipmentPanelPainter.heading(g, font, title, leftPos, topPos, EquipmentStorageLayout.GRID_X, 38);
        List<SlotGroup> groups = new ArrayList<>(storageGroups());
        groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, imageHeight - 82, 9, 3, 0));
        groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, imageHeight - 24, 9, 1, 0));
        for (SlotGroup group : groups) {
            SlotGroupPainter.cells(g, leftPos, topPos, group);
        }
        for (SlotGroup group : groups) {
            SlotGroupPainter.outline(g, leftPos, topPos, group);
        }
        int lockedSlot = locked;
        if (lockedSlot >= 0 && lockedSlot < menu.slots.size()) {
            Rect cell = new Rect(menu.slots.get(lockedSlot).x - 1, menu.slots.get(lockedSlot).y - 1, 18, 18);
            g.fill(leftPos + cell.x() + 1, topPos + cell.y() + 1, leftPos + cell.right() - 1, topPos + cell.bottom() - 1, 0x50ff4040);
        }
        Rect track = layout.scrollbar();
        if (track != null) {
            Rect thumb = layout.thumb(scroll);
            g.fill(leftPos + track.x(), topPos + track.y(), leftPos + track.right(), topPos + track.bottom(), 0xff101618);
            g.fill(leftPos + thumb.x(), topPos + thumb.y(), leftPos + thumb.right(), topPos + thumb.bottom(), EquipmentPanelStyle.BORDER);
        }
        EquipmentPanelPainter.heading(g, font, Component.translatable("container.inventory"), leftPos, topPos,
                EquipmentStorageLayout.GRID_X, imageHeight - 94);
    }

    /** The visible storage rows as slot groups: full rows as one block, a partial last row as its own. */
    private List<SlotGroup> storageGroups() {
        List<SlotGroup> groups = new ArrayList<>();
        int firstRow = layout.clampScroll(scroll);
        int rows = Math.min(layout.visibleRows(), layout.totalRows() - firstRow);
        int lastRowSlots = capacity - (firstRow + rows - 1) * EquipmentStorageLayout.COLUMNS;
        boolean partial = lastRowSlots < EquipmentStorageLayout.COLUMNS;
        int fullRows = partial ? rows - 1 : rows;
        if (fullRows > 0) {
            groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y, EquipmentStorageLayout.COLUMNS, fullRows, 0));
        }
        if (partial && lastRowSlots > 0) {
            groups.add(new SlotGroup(EquipmentStorageLayout.GRID_X, EquipmentStorageLayout.GRID_Y + fullRows * EquipmentStorageLayout.SLOT,
                    lastRowSlots, 1, fullRows & 1));
        }
        return groups;
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Headings are drawn with the panel.
    }

    @Override
    public void removed() {
        super.removed();
        MouseGestures.resetInput();
    }
}
