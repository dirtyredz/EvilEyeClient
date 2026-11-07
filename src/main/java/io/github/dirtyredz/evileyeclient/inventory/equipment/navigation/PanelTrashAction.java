package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;

/**
 * The panel's trash button: when it shows and what a press does. It shows while the server offers this player
 * {@code /trashcan} (Evil Eye Essentials; the same command-tree test the old rail button used), and always on the
 * Trash Can itself, where it is the way back. A press opens the Trash Can inside the panel when Evil Eye Tweaks
 * negotiated it (a pending switch, like a storage tab); against an older Tweaks or none it runs {@code /trashcan},
 * which opens the standalone screen as before. On the Trash Can it returns to the Equipment tab.
 */
public final class PanelTrashAction {
    public static final String COMMAND = "trashcan";

    private PanelTrashAction() {
    }

    /** True when the trash button belongs on a panel screen showing {@code shown}. */
    public static boolean available(PanelTab shown) {
        if (shown == PanelTab.TRASH) {
            return true;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.getCommands().getRoot().getChild(COMMAND) != null;
    }

    /** Presses the trash button on a panel screen showing {@code shown}. */
    public static void press(PanelTab shown) {
        if (shown == PanelTab.TRASH) {
            EquipmentPanelTabs.select(PanelTab.TRASH, PanelTab.EQUIPMENT, ignored -> { });
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || PanelTransitions.CLIENT.pending()) {
            return;
        }
        if (EquipmentPanel.storage().request(PanelTab.TRASH.target())) {
            PanelTransitions.CLIENT.started(PanelTab.TRASH, player.tickCount);
        } else if (available(shown)) {
            player.connection.sendCommand(COMMAND);
        }
    }
}
