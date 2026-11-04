package io.github.dirtyredz.evileyeclient.integration.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentRecipeTransferLayout;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * EMI recipe filling for the equipment panel's 2x2 grid (Evil Eye Tweaks' {@code evileye_tweaks:equipment} menu,
 * looked up by id so there is no compile dependency). Inputs come from the inventory and hotbar only; armour, offhand,
 * cosmetic and curio slots are never used as ingredients. Recipes larger than 2x2 are refused. Kept apart from the
 * exclusion-area plugin; the player inventory's own handling is unchanged.
 */
@EmiEntrypoint
public final class EquipmentEmiPlugin implements EmiPlugin {
    @Override
    @SuppressWarnings("unchecked")
    public void register(EmiRegistry registry) {
        Optional<MenuType<?>> type = BuiltInRegistries.MENU.getOptional(ResourceLocation.parse(EquipmentRecipeTransferLayout.MENU_ID));
        type.ifPresent(menuType -> registry.addRecipeHandler((MenuType<AbstractContainerMenu>) menuType, new Handler()));
    }

    private static final class Handler implements StandardRecipeHandler<AbstractContainerMenu> {
        @Override
        public List<Slot> getInputSources(AbstractContainerMenu menu) {
            List<Slot> slots = new ArrayList<>();
            for (int index : EquipmentRecipeTransferLayout.inputSources()) {
                slots.add(menu.getSlot(index));
            }
            return slots;
        }

        @Override
        public List<Slot> getCraftingSlots(AbstractContainerMenu menu) {
            List<Slot> slots = new ArrayList<>();
            for (int index : EquipmentRecipeTransferLayout.shapedGrid()) {
                slots.add(index < 0 ? null : menu.getSlot(index));
            }
            return slots;
        }

        @Override
        public List<Slot> getCraftingSlots(EmiRecipe recipe, AbstractContainerMenu menu) {
            if (recipe instanceof EmiCraftingRecipe crafting && crafting.shapeless) {
                List<Slot> slots = new ArrayList<>();
                for (int index : EquipmentRecipeTransferLayout.grid()) {
                    slots.add(menu.getSlot(index));
                }
                return slots;
            }
            return getCraftingSlots(menu);
        }

        @Override
        public Slot getOutputSlot(AbstractContainerMenu menu) {
            return menu.getSlot(EquipmentRecipeTransferLayout.RESULT);
        }

        @Override
        public boolean supportsRecipe(EmiRecipe recipe) {
            return recipe.getCategory() == VanillaEmiRecipeCategories.CRAFTING && recipe.supportsRecipeTree()
                    && recipe instanceof EmiCraftingRecipe crafting && crafting.canFit(2, 2);
        }
    }
}
