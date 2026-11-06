package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRail;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentView;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentScreen;
import io.github.dirtyredz.evileyeclient.inventory.equipment.navigation.EquipmentPanel;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.obstacles.ScreenObstacles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Storage tabs on the player inventory and the equipment panel: one opens the equipped Sophisticated Backpack, the
 * other the Ender Pouch, by sending the request each mod's own key sends. Server-side nothing is added. A tab is
 * shown only while its target exists (re-checked once per client tick) and is placed in the equipment panel's tab strip or,
 * on the inventory, in a row clear of the panel, sidebar, effect widgets and action rail; recipe viewers read the same rectangles through {@link #areas}.
 */
public final class StorageTabs {
    private static final Map<Screen, State> STATES = new WeakHashMap<>();

    private static final class State {
        final List<StorageTabWidget> widgets = new ArrayList<>();
        final Map<StorageTab, ItemStack> icons = new EnumMap<>(StorageTab.class);
        int checkedTick = -1;
    }

    private StorageTabs() {
    }

    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        STATES.remove(screen);
        if (!eligible(screen)) {
            return;
        }
        State state = new State();
        for (StorageTab tab : StorageTab.values()) {
            if (ModList.get().isLoaded(tab.modId())) {
                StorageTabWidget widget = new StorageTabWidget(tab, () -> open(tab));
                state.widgets.add(widget);
                event.addListener(widget);
            }
        }
        if (state.widgets.isEmpty()) {
            return;
        }
        STATES.put(screen, state);
        refresh(screen);
    }

    public static void onRender(ScreenEvent.Render.Pre event) {
        refresh(event.getScreen());
    }

    public static void onClosing(ScreenEvent.Closing event) {
        STATES.remove(event.getScreen());
    }

    /** Visible tab rectangles on {@code screen} (empty when it carries none), for recipe-viewer exclusion zones. */
    public static List<Rect2i> areas(Screen screen) {
        refresh(screen);
        State state = STATES.get(screen);
        if (state == null) {
            return List.of();
        }
        return state.widgets.stream().filter(w -> w.visible)
                .map(w -> new Rect2i(w.getX(), w.getY(), w.getWidth(), w.getHeight())).toList();
    }

    private static boolean eligible(Screen screen) {
        // With embedded storage negotiated the panel has real Backpack and Ender tabs; the squares stay on the inventory
        // (and on the panel only as the fallback for servers without it).
        return screen instanceof InventoryScreen
                || EquipmentView.of(screen) != null && !EquipmentPanel.embeddedStorageNegotiated() && screen instanceof EquipmentScreen;
    }

    private static void refresh(Screen current) {
        State state = STATES.get(current);
        LocalPlayer player = Minecraft.getInstance().player;
        if (state == null || player == null || !(current instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        if (state.checkedTick != player.tickCount) {
            state.checkedTick = player.tickCount;
            state.icons.clear();
            for (StorageTabWidget widget : state.widgets) {
                widget.tab().target().find(player).ifPresent(stack -> state.icons.put(widget.tab(), stack));
            }
        }
        EquipmentView view = EquipmentView.of(screen);
        List<StorageTab> visible = StorageTabPolicy.visible(state.icons.keySet(), view != null && view.modal());
        // The equipment panel has its own tab strip, which always has room; other screens need a free row around them.
        Optional<List<StorageTabLayout.Slot>> placement = StorageTabLayout.slots(view != null,
                view != null ? fromRect(view.bounds()) : new Rect(screen.getGuiLeft(), screen.getGuiTop(), screen.getXSize(), screen.getYSize()),
                new Rect(0, 0, screen.width, screen.height), visible.size(), visible.isEmpty() ? List.of() : occupied(screen, state));
        for (StorageTabWidget widget : state.widgets) {
            int index = placement.isPresent() ? visible.indexOf(widget.tab()) : -1;
            if (index < 0 || index >= placement.get().size()) {
                widget.show(null, null);
            } else {
                widget.show(state.icons.get(widget.tab()), placement.get().get(index));
            }
        }
    }

    private static Rect fromRect(Rect2i r) {
        return new Rect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
    }

    private static List<Rect> occupied(AbstractContainerScreen<?> screen, State state) {
        // The rail is placed first and ignores these widgets, so its areas are read here, never the other way round.
        List<Rect> occupied = new ArrayList<>();
        for (List<Rect2i> areas : List.of(ScreenObstacles.of(screen, state.widgets, false), ActionRail.areas(screen))) {
            for (Rect2i r : areas) {
                occupied.add(new Rect(r.getX(), r.getY(), r.getWidth(), r.getHeight()));
            }
        }
        return occupied;
    }

    private static void open(StorageTab tab) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        tab.target().open(player);
    }
}
