package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.panel;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.BackpackControlsLayout;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.BackpackControlsLayout.Viewport;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.EquipmentSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.PanelStorageSlotPlacer;
import io.github.dirtyredz.evileyeclient.inventory.equipment.menu.StorageSlots;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * The backpack menu's slots as the Backpack tab shows them. Sophisticated keeps two collections: {@code menu.slots}
 * (storage, then the player's) and {@code menu.upgradeSlots} (the upgrade installation slots, then every upgrade tab's
 * own slots), numbered after the first; {@code menu.getSlot(int)} resolves both. Nothing is appended or renumbered:
 * every slot keeps its {@code Slot.index}, which is what clicks send.
 *
 * <ul>
 *   <li>Installation slots go to their dock row on the current page, or off the panel.</li>
 *   <li>The open tab's slots stay where its own placement put them when wholly inside the viewport, else leave the
 *       panel (a clipped slot fragment is never clickable). Closed tabs' slots stay where Sophisticated hid them.</li>
 *   <li>All of them are {@link Kind#UPGRADE}: reachable by direct clicks only, never a gesture target.</li>
 * </ul>
 */
final class BackpackUpgradeSlots {
    /** Sophisticated's off-screen x for a slot its tab hides. */
    private static final int NATIVE_HIDDEN_X = -2000;

    private BackpackUpgradeSlots() {
    }

    /** Which of {@code menu.slots} are storage cells and which player cells (by position in that list). */
    static StorageSlots storageSlots(StorageContainerMenuBase<?> menu) {
        int size = menu.slots.size();
        int[] storage = new int[size];
        int[] player = new int[size];
        int capacity = 0;
        for (int i = 0; i < size; i++) {
            storage[i] = -1;
            player[i] = -1;
            Slot slot = menu.slots.get(i);
            if (menu.isStorageInventorySlot(slot.index)) {
                storage[i] = capacity++;
            } else if (slot.container instanceof Inventory) {
                player[i] = StorageSlots.playerPosition(slot.getContainerSlot());
            }
        }
        return new StorageSlots(capacity, storage, player);
    }

    /**
     * Places the installation slots in {@code dock} at {@code page} and keeps or removes the open container's slots by
     * {@code viewport} (null when no tab is open), recording each in {@code out}.
     */
    static void place(StorageContainerMenuBase<?> menu, BackpackControlsLayout dock, int page, Viewport viewport,
                      UpgradeContainerBase<?, ?> open, PanelStorageSlotPlacer.Classification out) {
        int installed = menu.getNumberOfUpgradeSlots();
        List<Slot> upgradeSlots = menu.upgradeSlots;
        Set<Slot> openSlots = Collections.newSetFromMap(new IdentityHashMap<>());
        if (open != null && viewport != null) {
            openSlots.addAll(open.getSlots());
        }
        for (int i = 0; i < upgradeSlots.size(); i++) {
            Slot slot = upgradeSlots.get(i);
            if (i < installed) {
                out.put(slot.index, Kind.UPGRADE, PanelStorageSlotPlacer.put(slot, dock.slotCell(i, page)));
            } else if (openSlots.contains(slot) && slot.x != NATIVE_HIDDEN_X) {
                boolean shown = viewport.shows(new Rect(slot.x - 1, slot.y - 1, BackpackControlsLayout.SIZE, BackpackControlsLayout.SIZE));
                if (!shown) {
                    EquipmentSlotPlacer.moveOff(slot);
                }
                out.put(slot.index, Kind.UPGRADE, shown);
            } else {
                out.put(slot.index, Kind.UPGRADE, false);
            }
        }
    }
}
