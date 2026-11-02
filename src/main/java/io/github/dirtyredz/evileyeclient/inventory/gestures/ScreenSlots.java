package io.github.dirtyredz.evileyeclient.inventory.gestures;

import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.gestures.mixin.AbstractContainerScreenAccess;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Game-side view of an open container screen for the gesture logic: reads slots into {@link SlotFacts} and sends
 * clicks down vanilla's own click path ({@code slotClicked}, which ends in
 * {@code MultiPlayerGameMode#handleInventoryMouseClick} and lets the creative screen route its own).
 */
final class ScreenSlots implements WheelBoard {
    /** Same item and components, as vanilla's stacking test compares them. */
    private record StackKey(Item item, DataComponentMap components) {
    }

    private final AbstractContainerScreen<?> screen;
    private final AbstractContainerScreenAccess access;
    private final Inventory playerInventory;
    private final Slot selected;

    ScreenSlots(AbstractContainerScreen<?> screen, Inventory playerInventory, Slot selected) {
        this.screen = screen;
        this.access = (AbstractContainerScreenAccess) screen;
        this.playerInventory = playerInventory;
        this.selected = selected;
    }

    static Cursor cursorOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return Cursor.EMPTY;
        }
        return new Cursor(keyOf(stack), stack.getCount(), stack.getMaxStackSize(), stack.getItem() instanceof BundleItem);
    }

    private static Object keyOf(ItemStack stack) {
        return stack.isEmpty() ? null : new StackKey(stack.getItem(), stack.getComponents());
    }

    /**
     * Whether gestures must leave {@code slot} alone: on creative screens anything outside the player inventory; on the
     * equipment panel anything input cannot reach (off the viewport, under the editor, a placeholder) and, unless it is
     * the slot the player targets, any equipment slot (armour, offhand, cosmetic, curio).
     */
    static boolean ignored(AbstractContainerScreen<?> screen, Slot slot, Slot targeted, Inventory playerInventory) {
        if (screen instanceof CreativeModeInventoryScreen) {
            return slot.container != playerInventory;
        }
        EquipmentView view = EquipmentView.of(screen);
        return view != null && (!view.interactable(slot) || slot != targeted && !view.automaticTarget(slot));
    }

    /** Facts for one slot; {@code selectedStack} is the hovered stack that empty targets are asked to accept. */
    static SlotFacts facts(Slot slot, ItemStack cursor, ItemStack selectedStack, Inventory playerInventory, boolean ignored) {
        ItemStack stack = slot.getItem();
        boolean empty = stack.isEmpty();
        return new SlotFacts(
                slot.container == playerInventory,
                slot.y,
                ignored,
                slot instanceof ResultSlot || slot instanceof FurnaceResultSlot || slot instanceof MerchantResultSlot,
                keyOf(stack),
                stack.getCount(),
                slot.getMaxStackSize(stack),
                slot.getMaxStackSize(),
                empty && !selectedStack.isEmpty() && slot.mayPlace(selectedStack),
                !cursor.isEmpty() && slot.mayPlace(cursor));
    }

    @Override
    public List<SlotFacts> slots() {
        ItemStack cursor = screen.getMenu().getCarried();
        ItemStack hovered = selected.getItem();
        List<Slot> menuSlots = screen.getMenu().slots;
        List<SlotFacts> facts = new ArrayList<>(menuSlots.size());
        for (Slot slot : menuSlots) {
            facts.add(facts(slot, cursor, hovered, playerInventory, ignored(screen, slot, selected, playerInventory)));
        }
        return facts;
    }

    @Override
    public Cursor cursor() {
        return cursorOf(screen.getMenu().getCarried());
    }

    @Override
    public void click(int position, Click click) {
        click(screen.getMenu().slots.get(position), click);
    }

    /** Position of {@code slot} in the menu's slot list, or -1. */
    int positionOf(Slot slot) {
        return screen.getMenu().slots.indexOf(slot);
    }

    void click(Slot slot, Click click) {
        access.evileye$slotClicked(slot, slot.index, click.button(), click.quickMove() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
    }
}
