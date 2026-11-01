package io.github.dirtyredz.evileyeclient.integration.professions;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfessionRecipesTest {
    private static ResourceLocation id(String path) {
        return ResourceLocation.parse(path);
    }

    @Test
    void groupsDistinctItemsPerProfessionInOrder() {
        Map<ResourceLocation, List<ResourceLocation>> poiItems = Map.of(
                id("a:bed_poi"), List.of(id("a:red_bed"), id("a:blue_bed")),
                id("a:extra"), List.of(id("a:blue_bed"), id("a:pillow")));
        Map<ResourceLocation, List<ResourceLocation>> professions = new LinkedHashMap<>();
        professions.put(id("a:sleeper"), List.of(id("a:bed_poi"), id("a:extra")));
        Map<ResourceLocation, List<ResourceLocation>> out = ProfessionRecipes.group(poiItems, professions);
        assertEquals(List.of(id("a:red_bed"), id("a:blue_bed"), id("a:pillow")), out.get(id("a:sleeper")));
    }

    @Test
    void dropsProfessionsWithoutItems() {
        Map<ResourceLocation, List<ResourceLocation>> professions = Map.of(
                id("a:empty"), List.of(),
                id("a:unknown"), List.of(id("a:missing")));
        assertTrue(ProfessionRecipes.group(Map.of(), professions).isEmpty());
    }
}
