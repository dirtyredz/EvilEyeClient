package io.github.dirtyredz.evileyeclient.tooltips.enchantments;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The description key convention mods and resource packs already ship translations for. */
class DescriptionKeysTest {
    @Test
    void vanillaEnchantmentTriesEachSuffixPlainThenPerLevel() {
        assertEquals(List.of(
                        "enchantment.minecraft.sharpness.desc", "enchantment.minecraft.sharpness.desc.5",
                        "enchantment.minecraft.sharpness.description", "enchantment.minecraft.sharpness.description.5",
                        "enchantment.minecraft.sharpness.info", "enchantment.minecraft.sharpness.info.5"),
                DescriptionKeys.candidates("minecraft", "sharpness", "enchantment.minecraft.sharpness", 5));
    }

    @Test
    void nestedPathsUseDotsAndADifferentNameKeyIsTriedSecond() {
        List<String> keys = DescriptionKeys.candidates("examplemod", "tools/vein", "enchantment.examplemod.vein_miner", 2);
        assertEquals(12, keys.size());
        assertEquals("enchantment.examplemod.tools.vein.desc", keys.get(0));
        assertEquals("enchantment.examplemod.vein_miner.desc", keys.get(6));
        assertEquals("enchantment.examplemod.vein_miner.info.2", keys.get(11));
    }

    @Test
    void missingNameKeyOnlyUsesTheRegistryId() {
        assertEquals(6, DescriptionKeys.candidates("mod", "x", null, 1).size());
    }
}
