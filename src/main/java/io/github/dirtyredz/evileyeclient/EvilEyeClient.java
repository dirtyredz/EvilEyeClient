package io.github.dirtyredz.evileyeclient;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Mod entry. Everything this mod does is client presentation; on a dedicated server it loads and does
 * nothing, and {@link ClientBootstrap} (which touches client classes) is never loaded there.
 */
@Mod(EvilEyeClient.MOD_ID)
public final class EvilEyeClient {
    public static final String MOD_ID = "evileye_client";

    public EvilEyeClient(IEventBus modBus, ModContainer container, Dist dist) {
        if (dist.isClient()) {
            ClientBootstrap.init(modBus, container);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
