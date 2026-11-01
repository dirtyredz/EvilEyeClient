package io.github.dirtyredz.evileyeclient.options.resourcepacks.mixin;

import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets {@code PackOverrides} replace a discovered pack's selection config and metadata. */
@Mixin(Pack.class)
public interface PackAccessor {
    @Accessor("metadata")
    Pack.Metadata evileye$getMetadata();

    @Mutable
    @Accessor("metadata")
    void evileye$setMetadata(Pack.Metadata metadata);

    @Mutable
    @Accessor("selectionConfig")
    void evileye$setSelectionConfig(PackSelectionConfig config);
}
