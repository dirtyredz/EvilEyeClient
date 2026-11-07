package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.StorageSlots;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelShell;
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

import java.util.ArrayList;
import java.util.List;

/**
 * The Backpack and Ender tabs: Evil Eye Tweaks' embedded storage menus laid out by this mod inside the panel shell. A
 * {@link StorageSlots} says which menu slot is a storage cell and which a player cell; a backpack's upgrade slots stay
 * off the panel, so neither tab ever shows Sophisticated's own screen. The storage grid grows to the screen and then
 * scrolls whole rows; every slot keeps its server index, scrolling only moves which ones are on the panel. Slots
 * scrolled out of view leave the panel entirely, so nothing can hover, drag or gesture into them. Names no Tweaks,
 * Sophisticated or EnderChests type: capacity and the locked source slot come from the description. No native
 * controls (search, sort, upgrades) are offered here.
 */
public final class PanelStorageScreen extends AbstractContainerScreen<AbstractContainerMenu> implements EquipmentView.Holder {
    private static final int PLAYER_SLOTS = StorageSlots.PLAYER;

    private final EquipmentView view = new EquipmentView();
    private final PanelTab tab;
    private final StorageSlots slots;
    private final int capacity;
    private final int locked;
    private EquipmentStorageLayout layout;
    private final PanelShell shell;
    private int scroll;
    private boolean tooSmall;

    private PanelStorageScreen(AbstractContainerMenu menu, Inventory inventory, Component title, PanelTab tab,
                               StorageSlots slots, int locked) {
        super(menu, inventory, title);
        this.tab = tab;
        this.slots = slots;
        this.capacity = slots.capacity();
        this.locked = locked;
        this.shell = new PanelShell(tab);
    }

    /** The screen for an ender storage menu described by {@code description}; null when the menu does not match it. */
    public static Screen create(AbstractContainerMenu menu, CompoundTag description) {
        int capacity = description.getInt("Capacity");
        if (capacity < 1 || capacity + PLAYER_SLOTS != menu.slots.size()) {
            return null;
        }
        return create(menu, PanelTab.ENDER, Component.translatable("evileye_client.equipment.ender"),
                StorageSlots.ender(capacity), description.getInt("Locked"));
    }

    /** The screen for {@code tab} over {@code menu}, its slots classified by {@code slots}; null when they do not match. */
    public static Screen create(AbstractContainerMenu menu, PanelTab tab, Component title, StorageSlots slots, int locked) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || slots.capacity() < 1 || slots.storage().length != menu.slots.size()) {
            return null;
        }
        return new PanelStorageScreen(menu, minecraft.player.getInventory(), title, tab, slots, locked);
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
        shell.install(minecraft.player, leftPos, topPos, this::addRenderableWidget);
        relocate();
    }

    /** Puts every slot where the panel draws it; storage rows scrolled out of view leave the panel. */
    private void relocate() {
        Kind[] kinds = new Kind[menu.slots.size()];
        boolean[] onScreen = new boolean[kinds.length];
        for (int i = 0; i < kinds.length; i++) {
            Rect cell = null;
            if (slots.storage()[i] >= 0) {
                kinds[i] = Kind.STORAGE;
                cell = layout.cell(slots.storage()[i], scroll);
            } else if (slots.player()[i] >= 0) {
                kinds[i] = Kind.INVENTORY;
                int player = slots.player()[i];
                cell = player < StorageSlots.MAIN ? layout.inventory(player) : layout.hotbar(player - StorageSlots.MAIN);
            } else {
                kinds[i] = Kind.UPGRADE;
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
        shell.rebuildIfTabsChanged(minecraft.player, tab, this::rebuildWidgets);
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
        shell.frame(g, leftPos, topPos, imageWidth, imageHeight, tab);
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
        shell.removed();
    }
}
