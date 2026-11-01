package io.github.dirtyredz.evileyeclient.integration.professions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Client-only villager entities, one per profession, created lazily and never added to a level. */
public final class VillagerRenderCache {
    private static final Map<ResourceLocation, Villager> VILLAGERS = new HashMap<>();
    private static ClientLevel cachedLevel;

    private VillagerRenderCache() {
    }

    /** Returns a villager wearing the profession, or null when no level is loaded or the profession is gone. */
    @Nullable
    public static Villager get(ResourceLocation professionId) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        if (level != cachedLevel) {
            VILLAGERS.clear();
            cachedLevel = level;
        }
        Villager villager = VILLAGERS.get(professionId);
        if (villager != null) {
            return villager;
        }
        VillagerProfession profession = BuiltInRegistries.VILLAGER_PROFESSION.getOptional(professionId).orElse(null);
        if (profession == null) {
            return null;
        }
        villager = EntityType.VILLAGER.create(level);
        if (villager == null) {
            return null;
        }
        villager.setVillagerData(villager.getVillagerData().setProfession(profession));
        VILLAGERS.put(professionId, villager);
        return villager;
    }
}
