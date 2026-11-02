package io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorRenderPolicy.Choice;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The game glue between the render mixin, the received displays and the render scope. */
public final class CosmeticArmorRendering {
    private static final CosmeticArmorRenderScope<ItemStack> SCOPE = new CosmeticArmorRenderScope<>();

    private CosmeticArmorRendering() {
    }

    /** Runs one player render with cosmetic substitution when that player has a display; plain otherwise. */
    public static void render(Player player, Runnable body) {
        CosmeticArmorState.Display display = CosmeticArmorState.get(player.getUUID());
        if (display == null) {
            body.run();
            return;
        }
        boolean show = ClientConfig.cosmeticArmor().showCosmetics();
        SCOPE.run(player, player.getInventory().armor, slot -> {
            ItemStack cosmetic = display.stack(slot);
            Choice choice = CosmeticArmorRenderPolicy.choose(!cosmetic.isEmpty(), display.skin(slot), show);
            return switch (choice) {
                case REAL -> null;
                case COSMETIC -> cosmetic;
                case HIDDEN -> ItemStack.EMPTY;
            };
        }, body);
    }
}
