package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import java.util.*;

/** Rebuild against the actual search collection after catalog/registry changes. Names are sampled per action. */
public final class CreativeOrderCache {
    private static Object catalog;
    private static Object connection;
    private static final Map<Item,Integer> RANKS = new IdentityHashMap<>();
    private CreativeOrderCache() { }
    public static void invalidate() { catalog = null; }
    public static void refresh() {
        var client=Minecraft.getInstance();
        CreativeModeTabs.tryRebuildTabContents(client.player.connection.enabledFeatures(), client.player.canUseGameMasterBlocks(), client.level.registryAccess());
        var entries=CreativeModeTabs.searchTab().getDisplayItems();
        if(catalog==entries && connection==client.getConnection()) return;
        catalog=entries; connection=client.getConnection(); RANKS.clear();
        int rank=0;
        for(ItemStack stack:entries) { RANKS.putIfAbsent(stack.getItem(),rank); rank++; }
    }
    public static SortOrder.Facts facts(ItemStack stack) {
        var client=Minecraft.getInstance();
        var enchantments=stack.getOrDefault(DataComponents.ENCHANTMENTS,ItemEnchantments.EMPTY);
        if(enchantments.isEmpty()) enchantments=stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS,ItemEnchantments.EMPTY);
        var ordered=new ArrayList<net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>>();
        client.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.TOOLTIP_ORDER)
                .ifPresent(tag -> tag.forEach(ordered::add));
        var enchantmentFacts=new ArrayList<SortOrder.Enchantment>();
        for(var entry:enchantments.entrySet())
            enchantmentFacts.add(new SortOrder.Enchantment(ordered.indexOf(entry.getKey()),entry.getIntValue()));
        enchantmentFacts.sort(Comparator.comparingInt(SortOrder.Enchantment::rank));
        var effects=new ArrayList<SortOrder.Effect>();
        for(var effect:stack.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY).getAllEffects())
            effects.add(new SortOrder.Effect(BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value()).toString(),effect.getAmplifier(),effect.getDuration()));
        var components=new HashMap<String,Object>();
        stack.getComponents().forEach(c -> components.put(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(c.type()).toString(),c.value()));
        var name=stack.get(DataComponents.CUSTOM_NAME);
        return new SortOrder.Facts(stack.isEmpty(),name==null?"":name.getString(),RANKS.getOrDefault(stack.getItem(),-1),
                enchantmentFacts,stack.getDamageValue(),stack.getHoverName().getString(),effects,components);
    }
}
