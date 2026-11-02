package io.github.dirtyredz.evileyeclient.inventory.gestures;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.gestures.DragState.Step;
import io.github.dirtyredz.evileyeclient.inventory.gestures.mixin.AbstractContainerScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

/**
 * Mouse Tweaks-style gestures for container screens: spread with the right button, gather or quick-move with the
 * left, move items with the wheel. Nothing here cancels a press, drag or release, so other mods and vanilla keep
 * their handling; the wheel is cancelled only when it actually moved items.
 */
public final class MouseGestures {
    private static final DragState<Slot> DRAG = new DragState<>();
    private static final ScrollAccumulator SCROLL = new ScrollAccumulator();
    private static Screen current;
    private static GestureSettings settings = GestureSettings.DEFAULT;

    private MouseGestures() {
    }

    /** Hook the screen events. Call once from the client bootstrap. */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseButtonPressed.Pre.class, MouseGestures::onPress);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseButtonReleased.Pre.class, MouseGestures::onRelease);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.MouseDragged.Pre.class, MouseGestures::onDrag);
        // Low priority and not receiving cancelled events: a recipe viewer that consumed the wheel goes first.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, false, ScreenEvent.MouseScrolled.Pre.class, MouseGestures::onScroll);
    }

    /** The container screen if gestures apply to it; refreshes settings and drops stale drag state on a new screen. */
    private static AbstractContainerScreen<?> screenOf(ScreenEvent event) {
        Screen screen = event.getScreen();
        if (screen != current) {
            current = screen;
            settings = ClientConfig.gestures();
            DRAG.reset();
            SCROLL.reset();
        }
        return screen instanceof AbstractContainerScreen<?> container ? container : null;
    }

    /** Drops drag and wheel state; screens call it when their slots move or a modal editor takes input. */
    public static void resetInput() {
        DRAG.reset();
        SCROLL.reset();
    }

    /** The slot under the mouse, or null when the equipment panel says input may not reach it there. */
    private static Slot slotAt(AbstractContainerScreen<?> screen, double x, double y) {
        Slot slot = ((AbstractContainerScreenAccess) screen).evileye$findSlot(x, y);
        EquipmentView view = EquipmentView.of(screen);
        return slot != null && view != null && !view.interactable(slot) ? null : slot;
    }

    private static Inventory inventory() {
        return Minecraft.getInstance().player.getInventory();
    }

    private static boolean ignored(AbstractContainerScreen<?> screen, Slot slot) {
        return ScreenSlots.ignored(screen, slot, slot, inventory());
    }

    private static void onPress(ScreenEvent.MouseButtonPressed.Pre event) {
        AbstractContainerScreen<?> screen = screenOf(event);
        if (screen == null || Minecraft.getInstance().player == null) {
            return;
        }
        DRAG.press(event.getButton(), slotAt(screen, event.getMouseX(), event.getMouseY()),
                screen.getMenu().getCarried().isEmpty(), settings.rmbDrag());
    }

    private static void onRelease(ScreenEvent.MouseButtonReleased.Pre event) {
        if (screenOf(event) != null) {
            DRAG.release(event.getButton());
        }
    }

    private static void onDrag(ScreenEvent.MouseDragged.Pre event) {
        AbstractContainerScreen<?> screen = screenOf(event);
        if (screen == null || Minecraft.getInstance().player == null) {
            return;
        }
        Step<Slot> step = DRAG.drag(event.getMouseButton(), slotAt(screen, event.getMouseX(), event.getMouseY()));
        if (step == null) {
            return;
        }
        ScreenSlots slots = new ScreenSlots(screen, inventory(), step.entered());
        ItemStack carried = screen.getMenu().getCarried();
        int button = event.getMouseButton();
        if (step.takeOverRight()) {
            stopVanillaSpread((AbstractContainerScreenAccess) screen);
            if (step.original() != null) {
                click(slots, step.original(), GesturePolicy.rightSpread(facts(screen, step.original()), cursor(carried)));
            }
        }
        Slot entered = step.entered();
        if (entered == null || ignored(screen, entered)) {
            return;
        }
        if (button == GesturePolicy.RIGHT_BUTTON && DRAG.rightDragActive()) {
            click(slots, entered, GesturePolicy.rightSpread(facts(screen, entered), cursor(carried)));
        } else if (button == GesturePolicy.LEFT_BUTTON) {
            List<Click> clicks = GesturePolicy.leftDrag(facts(screen, entered), cursor(carried), Screen.hasShiftDown(),
                    DRAG.leftDragActive(), settings);
            click(slots, entered, clicks);
        }
    }

    /** Hand the right-button drag over to us: vanilla's even spread must not also fire on release. */
    private static void stopVanillaSpread(AbstractContainerScreenAccess access) {
        access.evileye$setSkipNextRelease(true);
        if (access.evileye$isQuickCrafting() && access.evileye$quickCraftingButton() == GesturePolicy.RIGHT_BUTTON) {
            access.evileye$setQuickCrafting(false);
        }
    }

    private static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        AbstractContainerScreen<?> screen = screenOf(event);
        if (screen == null || !settings.wheel() || Minecraft.getInstance().player == null) {
            return;
        }
        Slot hovered = slotAt(screen, event.getMouseX(), event.getMouseY());
        if (hovered == null || hovered.getItem().isEmpty() || ignored(screen, hovered)) {
            return;
        }
        int steps = SCROLL.add(settings.wheelItemScaling().scale(event.getScrollDeltaY()));
        if (steps == 0) {
            event.setCanceled(true);
            return;
        }
        ScreenSlots slots = new ScreenSlots(screen, inventory(), hovered);
        int position = slots.positionOf(hovered);
        if (position >= 0 && new WheelMover(slots, settings).move(position, steps)) {
            event.setCanceled(true);
        }
    }

    private static SlotFacts facts(AbstractContainerScreen<?> screen, Slot slot) {
        return ScreenSlots.facts(slot, screen.getMenu().getCarried(), ItemStack.EMPTY, inventory(),
                ScreenSlots.ignored(screen, slot, slot, inventory()));
    }

    private static Cursor cursor(ItemStack carried) {
        return ScreenSlots.cursorOf(carried);
    }

    private static void click(ScreenSlots slots, Slot slot, List<Click> clicks) {
        for (Click click : clicks) {
            slots.click(slot, click);
        }
    }
}
