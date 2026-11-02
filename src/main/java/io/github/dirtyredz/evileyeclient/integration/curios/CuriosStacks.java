package io.github.dirtyredz.evileyeclient.integration.curios;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;

/** Reads the stacks in a player's Curios slots. Loaded only when Curios is present (see {@code MagnetScanner}). */
public final class CuriosStacks {
    public static final String MOD_ID = "curios";

    private CuriosStacks() {
    }

    public static void collect(Player player, List<ItemStack> out) {
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            var handler = inventory.getEquippedCurios();
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    out.add(stack);
                }
            }
        });
    }
}
