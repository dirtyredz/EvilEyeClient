package io.github.dirtyredz.evileyeclient.hud.pickup;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composes an entry's text: "(held) Name x3", mirrored ("3x Name (held)") on the right-hand corners.
 * Built once per entry change and cached on the entry, so the inventory is counted at most then.
 */
final class PickupText {
    private PickupText() {
    }

    static Component compose(PickupVisual visual, int amount, PickupSettings settings, Player player) {
        boolean mirrored = settings.corner().right();
        List<Component> parts = new ArrayList<>(3);
        if (settings.inventoryCount() && player != null && visual instanceof PickupVisual.Item item) {
            int held = ContainerHelper.clearOrCountMatchingItems(player.getInventory(),
                    other -> other.getItem() == item.stack().getItem()
                            && other.getItem().getName(other).equals(item.stack().getItem().getName(item.stack())),
                    Integer.MAX_VALUE, true);
            if (held > 0) {
                parts.add(Component.literal("(" + held + ")"));
            }
        }
        if (settings.itemName()) {
            parts.add(visual.name(settings));
        }
        int shown = settings.amount().text() ? amount : 0;
        if (shown > 1 || shown == 1 && settings.singleCount()) {
            parts.add(Component.literal(mirrored ? shown + "x" : "x" + shown));
        }
        if (mirrored) {
            Collections.reverse(parts);
        }
        MutableComponent line = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                line.append(" ");
            }
            line.append(parts.get(i));
        }
        ChatFormatting rarity = visual.rarityColor();
        ChatFormatting color = !settings.ignoreRarity() && rarity != null ? rarity : settings.textColor();
        return Component.empty().append(line).setStyle(Style.EMPTY.withColor(color));
    }
}
