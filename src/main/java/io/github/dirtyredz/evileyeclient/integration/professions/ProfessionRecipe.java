package io.github.dirtyredz.evileyeclient.integration.professions;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** One JEI entry: a villager profession, its display name and the job-site block items that unlock it. */
public record ProfessionRecipe(ResourceLocation profession, Component display, List<ItemStack> workstations) {
}
