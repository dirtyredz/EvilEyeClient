package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStrip;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTabPolicy;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

/**
 * Which tabs the strip shows and with which icon (the actual backpack, pouch or bag for storage tabs). Resolves state
 * only; {@link EquipmentPanelTabs} turns it into buttons and selections.
 */
public final class PanelTabState {
    private PanelTabState() {
    }

    /** The visible tabs and their icons, in strip order; storage tabs only while embedded storage is negotiated. */
    public static Map<PanelTab, ItemStack> visible(Player player, PanelTab selected) {
        StorageTabSource storage = EquipmentPanel.storage();
        boolean embedded = player != null && storage.available();
        ItemStack backpack = embedded ? storage.icon(PanelTab.BACKPACK, player) : ItemStack.EMPTY;
        ItemStack ender = embedded ? storage.icon(PanelTab.ENDER, player) : ItemStack.EMPTY;
        Map<PanelTab, ItemStack> icons = new EnumMap<>(PanelTab.class);
        for (PanelTab tab : EquipmentTabPolicy.visible(!backpack.isEmpty() || selected == PanelTab.BACKPACK,
                !ender.isEmpty() || selected == PanelTab.ENDER)) {
            icons.put(tab, switch (tab) {
                case EQUIPMENT -> new ItemStack(Items.IRON_CHESTPLATE);
                case COSMETICS -> new ItemStack(Items.LEATHER_CHESTPLATE);
                case INFO -> new ItemStack(Items.ENCHANTED_BOOK);
                case BACKPACK -> backpack.isEmpty() ? new ItemStack(Items.CHEST) : backpack;
                case ENDER -> ender.isEmpty() ? new ItemStack(Items.ENDER_CHEST) : ender;
                case TRASH -> ItemStack.EMPTY;
            });
        }
        return icons;
    }

    /** The selected tab's rectangle (panel-relative), for the frame's open join; null when no strip tab is selected. */
    public static Rect selectedRect(Map<PanelTab, ItemStack> visible, PanelTab selected) {
        int index = new ArrayList<>(visible.keySet()).indexOf(selected);
        return index < 0 ? null : EquipmentStrip.tab(index, true);
    }
}
