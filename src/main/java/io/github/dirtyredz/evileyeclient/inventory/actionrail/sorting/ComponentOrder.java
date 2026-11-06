package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;

import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.saveddata.maps.MapId;
import java.util.List;

/** Supported component families only; opaque mod components deliberately tie. */
public final class ComponentOrder {
    private ComponentOrder() { }
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static int compare(Object a, Object b) {
        if (a == b) return 0;
        if (a == null || b == null) return a == null ? 1 : -1;
        if (a instanceof CustomData x && b instanceof CustomData y) return nbt(x.copyTag(), y.copyTag());
        if (a instanceof Component x && b instanceof Component y) {
            int c = x.getContents().toString().compareTo(y.getContents().toString());
            if (c == 0) c = Integer.compare(x.getSiblings().size(), y.getSiblings().size());
            return c == 0 ? list(x.getSiblings(), y.getSiblings()) : c;
        }
        if (a instanceof MapItemColor x && b instanceof MapItemColor y) return Integer.compare(x.rgb(), y.rgb());
        if (a instanceof DyedItemColor x && b instanceof DyedItemColor y) return Integer.compare(x.rgb(), y.rgb());
        if (a instanceof MapId x && b instanceof MapId y) return Integer.compare(x.id(), y.id());
        if (a instanceof ChargedProjectiles x && b instanceof ChargedProjectiles y) {
            int c = Integer.compare(x.getItems().size(), y.getItems().size());
            return c == 0 ? list(x.getItems(), y.getItems()) : c;
        }
        if (a instanceof ItemStack x && b instanceof ItemStack y) {
            int c = BuiltInRegistries.ITEM.getKey(x.getItem()).toString().compareTo(BuiltInRegistries.ITEM.getKey(y.getItem()).toString());
            return c == 0 ? components(x,y) : c;
        }
        if (a instanceof ItemEnchantments x && b instanceof ItemEnchantments y) return Double.compare(score(x), score(y));
        if (a instanceof PotionContents x && b instanceof PotionContents y) return Double.compare(score(x), score(y));
        if (a.getClass() == b.getClass() && a instanceof Comparable x) return x.compareTo(b);
        return 0;
    }
    private static int components(ItemStack a, ItemStack b) {
        for (var type : a.getComponents().keySet().stream().filter(b.getComponents()::has)
                .sorted(java.util.Comparator.comparing(t -> BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(t).toString())).toList()) {
            int c = compare(a.get(type),b.get(type));
            if (c != 0) return c;
        }
        return Integer.compare(a.getComponents().size(),b.getComponents().size());
    }
    private static int list(List<?> a, List<?> b) {
        for(int i=0;i<Math.min(a.size(),b.size());i++) {
            int c=compare(a.get(i),b.get(i));
            if(c!=0) return c;
        }
        return Integer.compare(a.size(),b.size());
    }
    static int nbt(Tag a, Tag b) {
        if (a instanceof NumericTag x && b instanceof NumericTag y) return Double.compare(x.getAsDouble(),y.getAsDouble());
        if (a instanceof CompoundTag x && b instanceof CompoundTag y) {
            var ak=x.getAllKeys().stream().sorted().toList(); var bk=y.getAllKeys().stream().sorted().toList();
            for(int i=0;i<Math.min(ak.size(),bk.size());i++) {
                int c=ak.get(i).compareTo(bk.get(i));
                if(c==0) c=nbt(x.get(ak.get(i)),y.get(bk.get(i)));
                if(c!=0) return c;
            }
            return Integer.compare(ak.size(),bk.size());
        }
        if(a instanceof CollectionTag<?> x && b instanceof CollectionTag<?> y) {
            for(int i=0;i<Math.min(x.size(),y.size());i++) { int c=nbt(x.get(i),y.get(i)); if(c!=0) return c; }
            return Integer.compare(x.size(),y.size());
        }
        if(a instanceof StringTag && b instanceof StringTag) return a.getAsString().compareTo(b.getAsString());
        return a.getAsString().compareTo(b.getAsString());
    }
    private static double score(ItemEnchantments value) {
        double score=0;
        for(var entry:value.entrySet()) score -= entry.getKey().is(EnchantmentTags.CURSE) ? -0.001
                : (double)entry.getIntValue()/entry.getKey().value().getMaxLevel();
        return score;
    }
    private static double score(PotionContents value) {
        double score=0;
        for(var effect:value.getAllEffects()) {
            double category=switch(effect.getEffect().value().getCategory()) { case BENEFICIAL -> 5; case HARMFUL -> -5; default -> 0; };
            score-= category+effect.getDuration()/20000.0+effect.getAmplifier()*5+(effect.isInfiniteDuration()?5:0);
        }
        return score;
    }
}
