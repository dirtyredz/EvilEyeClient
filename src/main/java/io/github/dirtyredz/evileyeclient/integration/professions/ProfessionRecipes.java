package io.github.dirtyredz.evileyeclient.integration.professions;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Builds the Professions recipe list from the live registries (vanilla and modded), so nothing is hardcoded.
 * The registry walk is thin; the grouping is a pure function over resource locations so it can be unit tested.
 */
public final class ProfessionRecipes {
    private ProfessionRecipes() {
    }

    /** Reads VILLAGER_PROFESSION and POINT_OF_INTEREST_TYPE; professions without a job-site item are omitted. */
    public static List<ProfessionRecipe> build() {
        Map<ResourceLocation, List<ResourceLocation>> poiItems = new LinkedHashMap<>();
        Map<ResourceLocation, ItemStack> stacks = new LinkedHashMap<>();
        for (Map.Entry<ResourceKey<PoiType>, PoiType> poi : BuiltInRegistries.POINT_OF_INTEREST_TYPE.entrySet()) {
            List<ResourceLocation> items = new ArrayList<>();
            for (BlockState state : poi.getValue().matchingStates()) {
                Item item = state.getBlock().asItem();
                if (item == Items.AIR) {
                    continue;
                }
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                items.add(itemId);
                stacks.putIfAbsent(itemId, new ItemStack(item));
            }
            poiItems.put(poi.getKey().location(), items);
        }

        Map<ResourceLocation, List<ResourceLocation>> professionPois = new LinkedHashMap<>();
        for (Map.Entry<ResourceKey<VillagerProfession>, VillagerProfession> entry
                : BuiltInRegistries.VILLAGER_PROFESSION.entrySet()) {
            VillagerProfession profession = entry.getValue();
            if (profession == VillagerProfession.NONE) {
                continue;
            }
            List<ResourceLocation> pois = new ArrayList<>();
            for (ResourceLocation poiId : poiItems.keySet()) {
                Holder<PoiType> holder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolder(poiId).orElse(null);
                if (holder != null && profession.acquirableJobSite().test(holder)) {
                    pois.add(poiId);
                }
            }
            professionPois.put(entry.getKey().location(), pois);
        }

        List<ProfessionRecipe> recipes = new ArrayList<>();
        for (Map.Entry<ResourceLocation, List<ResourceLocation>> group : group(poiItems, professionPois).entrySet()) {
            List<ItemStack> workstations = new ArrayList<>();
            for (ResourceLocation itemId : group.getValue()) {
                workstations.add(stacks.get(itemId).copy());
            }
            recipes.add(new ProfessionRecipe(group.getKey(), displayName(group.getKey()), workstations));
        }
        return recipes;
    }

    /**
     * Pure grouping: profession to its distinct, ordered job-site item ids. Professions whose points of interest
     * are unknown or carry no items are dropped.
     */
    public static Map<ResourceLocation, List<ResourceLocation>> group(
            Map<ResourceLocation, List<ResourceLocation>> poiItems,
            Map<ResourceLocation, List<ResourceLocation>> professionPois) {
        Map<ResourceLocation, List<ResourceLocation>> result = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, List<ResourceLocation>> entry : professionPois.entrySet()) {
            Set<ResourceLocation> distinct = new LinkedHashSet<>();
            for (ResourceLocation poi : entry.getValue()) {
                distinct.addAll(poiItems.getOrDefault(poi, List.of()));
            }
            if (!distinct.isEmpty()) {
                result.put(entry.getKey(), new ArrayList<>(distinct));
            }
        }
        return result;
    }

    /** Vanilla translation when the pack provides one, else a title-cased form of the id path. */
    static Component displayName(ResourceLocation id) {
        String suffix = "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toLanguageKey();
        String key = "entity.minecraft.villager." + suffix;
        if (Language.getInstance().has(key)) {
            return Component.translatable(key);
        }
        StringBuilder out = new StringBuilder();
        for (String word : id.getPath().split("[_/]")) {
            if (word.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return Component.literal(out.toString());
    }
}
