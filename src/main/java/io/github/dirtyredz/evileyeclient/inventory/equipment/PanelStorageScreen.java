package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStorageLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelActionLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.PanelStorageSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.SlotClassification;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.StorageSlots;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.PanelShell;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelStoragePainter;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * The Ender tab and the Trash Can: Evil Eye Tweaks' embedded storage menus laid out by this mod inside the panel shell
 * (the Backpack tab is Sophisticated's own screen class, {@code integration/storage/sophisticated/panel}, painted and
 * placed with the same {@link PanelStoragePainter} and {@link PanelStorageSlotPlacer}). The Trash Can is the same layout
 * in the red {@code PanelTheme} with no strip tab selected; its storage slots are disposal slots (direct clicks only,
 * never a gesture target). The right edge of the panel holds the action rail's column (published through
 * {@link EquipmentView#actionArea()}) above the trash button. A {@link StorageSlots} says which menu slot is a storage
 * cell and which a player cell. The storage grid grows to the screen and then scrolls whole rows; every slot keeps its
 * server index, scrolling only moves which ones are on the panel. Slots scrolled out of view leave the panel entirely,
 * so nothing can hover, drag or gesture into them. Names no Tweaks or EnderChests type: capacity and the locked source
 * slot come from the description. Sorting and transfers come from this mod's action rail.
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

    /** What the panel needs of a Tweaks storage description: the storage cell count and the locked source slot. */
    public record Description(int capacity, int locked) {
    }

    /** The screen for an ender storage menu described by {@code description}; null when the menu does not match it. */
    public static Screen create(AbstractContainerMenu menu, Description description) {
        return create(menu, description, PanelTab.ENDER, Component.translatable("evileye_client.equipment.ender"));
    }

    /** The Trash Can over a trash menu described by {@code description}; null when the menu does not match it. */
    public static Screen trash(AbstractContainerMenu menu, Description description) {
        return create(menu, description, PanelTab.TRASH, Component.translatable("evileye_client.equipment.trash"));
    }

    /** Storage first, then the 27 main and 9 hotbar slots, as Tweaks orders the ender and trash menus. */
    private static Screen create(AbstractContainerMenu menu, Description description, PanelTab tab, Component title) {
        int capacity = description.capacity();
        if (capacity < 1 || capacity + PLAYER_SLOTS != menu.slots.size()) {
            return null;
        }
        return create(menu, tab, title, StorageSlots.ender(capacity), description.locked());
    }

    /** The screen for {@code tab} over {@code menu}, its slots classified by {@code slots}; null when they do not match. */
    private static Screen create(AbstractContainerMenu menu, PanelTab tab, Component title, StorageSlots slots, int locked) {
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
        shell.install(minecraft.player, leftPos, topPos, imageWidth, imageHeight, this::addRenderableWidget);
        relocate();
        Rect rail = PanelActionLayout.rail(imageWidth, imageHeight, EquipmentStorageLayout.GRID_Y, layout.contentRight());
        view.setActionArea(rail == null ? null : new Rect2i(leftPos + rail.x(), topPos + rail.y(), rail.width(), rail.height()));
    }

    /** Puts every slot where the panel draws it; storage rows scrolled out of view leave the panel. */
    private void relocate() {
        SlotClassification placed = new SlotClassification(menu.slots.size());
        PanelStorageSlotPlacer.place(menu.slots, slots, layout, scroll, tab == PanelTab.TRASH ? Kind.DISPOSAL : Kind.STORAGE,
                cell -> false, placed);
        view.update(new Rect2i(leftPos, topPos, imageWidth, imageHeight), placed.kinds(), placed.onScreen(), false);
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
        PanelStoragePainter.doll(g, leftPos, topPos, mouseX, mouseY, minecraft.player);
        PanelStoragePainter.storage(g, font, shell.theme(), leftPos, topPos, layout, scroll, capacity, title);
        int lockedSlot = locked;
        if (lockedSlot >= 0 && lockedSlot < menu.slots.size()) {
            Rect cell = new Rect(menu.slots.get(lockedSlot).x - 1, menu.slots.get(lockedSlot).y - 1, 18, 18);
            g.fill(leftPos + cell.x() + 1, topPos + cell.y() + 1, leftPos + cell.right() - 1, topPos + cell.bottom() - 1, 0x50ff4040);
        }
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
