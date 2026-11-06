package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.integration.storage.enderchests.PouchOpener;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.BackpackOpener;
import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentStorageTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStrip;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTabPolicy;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentTabButton;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The strip every panel screen shares (the equipment screen, the embedded backpack and the Ender tab): which tabs are
 * visible, their icons (the actual backpack, pouch or bag for storage tabs) and what selecting one does. Switching
 * between the equipment views stays inside the equipment screen; anything else asks Evil Eye Tweaks for a new server
 * menu and waits for it ({@link PanelTransitions}).
 */
public final class EquipmentPanelTabs {
    private EquipmentPanelTabs() {
    }

    /** Times out unanswered switches and forgets them on disconnect. */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                PanelTransitions.CLIENT.tick(player.tickCount);
            }
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> PanelTransitions.CLIENT.reset());
    }

    /** The visible tabs and their icons, in strip order; storage tabs only while embedded storage is negotiated. */
    public static Map<PanelTab, ItemStack> visible(Player player, PanelTab selected) {
        boolean embedded = player != null && EquipmentStorageTweaksBridge.available();
        ItemStack backpack = embedded ? BackpackOpener.find(player).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        ItemStack ender = embedded ? PouchOpener.findEnder(player).map(PouchOpener.Hit::stack).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        Map<PanelTab, ItemStack> icons = new EnumMap<>(PanelTab.class);
        for (PanelTab tab : EquipmentTabPolicy.visible(!backpack.isEmpty() || selected == PanelTab.BACKPACK,
                !ender.isEmpty() || selected == PanelTab.ENDER)) {
            icons.put(tab, switch (tab) {
                case EQUIPMENT -> new ItemStack(Items.IRON_CHESTPLATE);
                case COSMETICS -> new ItemStack(Items.LEATHER_CHESTPLATE);
                case INFO -> new ItemStack(Items.ENCHANTED_BOOK);
                case BACKPACK -> backpack.isEmpty() ? new ItemStack(Items.CHEST) : backpack;
                case ENDER -> ender.isEmpty() ? new ItemStack(Items.ENDER_CHEST) : ender;
            });
        }
        return icons;
    }

    /** Tab names, for tooltips and narration. */
    public static Component label(PanelTab tab, ItemStack icon) {
        return switch (tab) {
            case EQUIPMENT, COSMETICS, INFO -> Component.literal(tab.equipmentTab().label);
            case BACKPACK, ENDER -> icon.getHoverName();
        };
    }

    /**
     * The strip's buttons for a panel at ({@code left}, {@code top}); {@code local} switches between equipment views
     * inside the equipment screen. Buttons are inactive while a switch is pending.
     */
    public static List<EquipmentTabButton> buttons(int left, int top, Map<PanelTab, ItemStack> visible, PanelTab selected,
                                                   Consumer<EquipmentTab> local) {
        List<EquipmentTabButton> buttons = new ArrayList<>();
        int index = 0;
        for (Map.Entry<PanelTab, ItemStack> entry : visible.entrySet()) {
            PanelTab tab = entry.getKey();
            EquipmentTabButton button = new EquipmentTabButton(left, top, EquipmentStrip.tab(index++, tab == selected),
                    entry.getValue(), label(tab, entry.getValue()), tab == selected, () -> select(selected, tab, local));
            button.active = !PanelTransitions.CLIENT.pending();
            buttons.add(button);
        }
        return buttons;
    }

    /** Selects {@code to} from {@code from}: a local view change, or a server switch when the menu differs. */
    public static void select(PanelTab from, PanelTab to, Consumer<EquipmentTab> local) {
        if (from == to) {
            return;
        }
        if (!from.needsTransition(to)) {
            local.accept(to.equipmentTab());
            return;
        }
        if (PanelTransitions.CLIENT.pending()) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (EquipmentStorageTweaksBridge.request(to.target()) && player != null) {
            PanelTransitions.CLIENT.started(to, player.tickCount);
        }
    }

    /** The selected tab's rectangle (panel-relative), for the frame's open join. */
    public static Rect selectedRect(Map<PanelTab, ItemStack> visible, PanelTab selected) {
        int index = new ArrayList<>(visible.keySet()).indexOf(selected);
        return EquipmentStrip.tab(Math.max(index, 0), true);
    }
}
