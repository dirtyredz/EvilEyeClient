package io.github.dirtyredz.evileyeclient.hud.magnet;

import io.github.dirtyredz.evileyeclient.integration.curios.CuriosStacks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Finds the Ender IO Electromagnet to show, with no compile dependency on Ender IO. Read from the synced stack:
 * the item is {@code enderio:electromagnet}; it is on when its {@code enderio:toggled} boolean component is true
 * (Ender IO's {@code PoweredToggledItem.isEnabled}; the default is false); its energy comes from the NeoForge
 * item energy capability, which Ender IO backs with its {@code enderio:energy} component.
 */
final class MagnetScanner {
    private static final ResourceLocation MAGNET = ResourceLocation.fromNamespaceAndPath("enderio", "electromagnet");
    private static final ResourceLocation TOGGLED = ResourceLocation.fromNamespaceAndPath("enderio", "toggled");

    /** The chosen magnet. */
    record Found(ItemStack stack, int stored, int max) {
    }

    private MagnetScanner() {
    }

    /** @return the active magnet with the least energy, or empty when Ender IO is absent or none is on */
    static Optional<Found> scan(Player player) {
        if (!BuiltInRegistries.ITEM.containsKey(MAGNET)) {
            return Optional.empty();
        }
        DataComponentType<?> toggled = BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(TOGGLED).orElse(null);
        if (toggled == null) {
            return Optional.empty();
        }
        List<ItemStack> stacks = new ArrayList<>();
        // Main inventory, hotbar, armour and offhand are all slots of the player's inventory.
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            stacks.add(player.getInventory().getItem(i));
        }
        if (ModList.get().isLoaded(CuriosStacks.MOD_ID)) {
            curios(player, stacks);
        }
        List<ItemStack> magnets = new ArrayList<>();
        List<MagnetPick.Candidate> candidates = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty() || !BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(MAGNET)) {
                continue;
            }
            IEnergyStorage energy = stack.getCapability(Capabilities.EnergyStorage.ITEM);
            if (energy == null) {
                continue;
            }
            magnets.add(stack);
            candidates.add(new MagnetPick.Candidate(Boolean.TRUE.equals(stack.get(toggled)),
                    energy.getEnergyStored(), energy.getMaxEnergyStored()));
        }
        int index = MagnetPick.select(candidates);
        if (index < 0) {
            return Optional.empty();
        }
        MagnetPick.Candidate chosen = candidates.get(index);
        return Optional.of(new Found(magnets.get(index), chosen.stored(), chosen.max()));
    }

    /** Separate method so the Curios class is only resolved when Curios is loaded. */
    private static void curios(Player player, List<ItemStack> out) {
        CuriosStacks.collect(player, out);
    }
}
