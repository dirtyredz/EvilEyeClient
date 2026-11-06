package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentViewport;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/**
 * The menu description Evil Eye Tweaks hands over (contract version 1): session identity and each curio slot's menu
 * index, identity and display facts. Read-only; refreshed from the live menu, so render flags follow Curios's sync.
 */
public record EquipmentDescription(int protocol, int session, int container, List<Curio> curios) {
    public static final int PROTOCOL = 1;

    /** One curio slot. */
    public record Curio(int menuIndex, String identifier, int index, boolean cosmetic, boolean toggle, boolean render,
                        boolean active, boolean placeholder, String nameKey) {
        public EquipmentViewport.Entry entry() {
            return new EquipmentViewport.Entry(menuIndex, identifier, index, cosmetic);
        }
    }

    /** Reads the document; {@code null} when it is absent or of another protocol. */
    public static EquipmentDescription read(CompoundTag tag) {
        if (tag == null || tag.getInt("Protocol") != PROTOCOL) {
            return null;
        }
        ListTag list = tag.getList("Curios", Tag.TAG_COMPOUND);
        List<Curio> curios = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            curios.add(new Curio(e.getInt("Menu"), e.getString("Id"), e.getInt("Index"), e.getBoolean("Cosmetic"),
                    e.getBoolean("Toggle"), !e.contains("Render") || e.getBoolean("Render"),
                    !e.contains("Active") || e.getBoolean("Active"), e.getBoolean("Placeholder"), e.getString("Name")));
        }
        return new EquipmentDescription(tag.getInt("Protocol"), tag.getInt("Session"), tag.getInt("Container"), List.copyOf(curios));
    }

    public List<EquipmentViewport.Entry> entries() {
        return curios.stream().map(Curio::entry).toList();
    }

    /** The curios a tab lists in its grid: real (not placeholder) slots of the tab's kind, in menu order. */
    public List<Curio> shownOn(EquipmentTab tab) {
        boolean cosmetic = tab == EquipmentTab.COSMETICS;
        return curios.stream().filter(c -> !c.placeholder() && c.cosmetic() == cosmetic).toList();
    }

    /**
     * The translation key of the note a grid tab shows in place of an empty grid, or null when it has slots. Curios only
     * gives a slot type a cosmetic slot when its slot data sets {@code add_cosmetic} (default off), so a pack that never
     * sets it has no cosmetic curios at all; without the note the Cosmetics tab is a heading over empty space.
     */
    public String emptyNoteKey(EquipmentTab tab) {
        if (tab == EquipmentTab.INFO || !shownOn(tab).isEmpty()) {
            return null;
        }
        return tab == EquipmentTab.COSMETICS ? "evileye_client.equipment.empty.cosmetics" : "evileye_client.equipment.empty.equipment";
    }

    public Curio curio(int menuIndex) {
        for (Curio curio : curios) {
            if (curio.menuIndex() == menuIndex) {
                return curio;
            }
        }
        return null;
    }
}
