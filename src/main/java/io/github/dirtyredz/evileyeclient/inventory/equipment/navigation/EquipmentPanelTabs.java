package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentStrip;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentTabButton;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The strip's buttons and what selecting one does (the tabs themselves come from {@link PanelTabState}). Switching
 * between the equipment views stays inside the equipment screen; anything else asks Evil Eye Tweaks, through the
 * {@link StorageTabSource}, for a new server menu and waits for it ({@link PanelTransitions}).
 */
public final class EquipmentPanelTabs {
    private EquipmentPanelTabs() {
    }

    /** Tab names, for tooltips and narration. */
    public static Component label(PanelTab tab, ItemStack icon) {
        return switch (tab) {
            case EQUIPMENT, COSMETICS, INFO -> Component.literal(tab.equipmentTab().label);
            case BACKPACK, ENDER -> icon.getHoverName();
            case TRASH -> Component.translatable("evileye_client.equipment.trash");
        };
    }

    /**
     * The strip's buttons for a panel at ({@code left}, {@code top}); {@code local} switches between equipment views
     * inside the equipment screen. Buttons are inactive unless {@code active} (a switch is still pending); they are
     * painted in {@code theme}.
     */
    public static List<EquipmentTabButton> buttons(PanelTheme theme, int left, int top, Map<PanelTab, ItemStack> visible, PanelTab selected,
                                                   Consumer<EquipmentTab> local, boolean active) {
        List<EquipmentTabButton> buttons = new ArrayList<>();
        int index = 0;
        for (Map.Entry<PanelTab, ItemStack> entry : visible.entrySet()) {
            PanelTab tab = entry.getKey();
            EquipmentTabButton button = new EquipmentTabButton(theme, left, top, EquipmentStrip.tab(index++, tab == selected),
                    entry.getValue(), label(tab, entry.getValue()), tab == selected, () -> select(selected, tab, local));
            button.active = active;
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
        if (EquipmentPanel.storage().request(to.target()) && player != null) {
            PanelTransitions.CLIENT.started(to, player.tickCount);
        }
    }
}
