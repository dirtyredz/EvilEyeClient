package io.github.dirtyredz.evileyeclient.hud.health.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.health.HealthSettings;
import io.github.dirtyredz.evileyeclient.hud.health.HealthSettings.Palette;
import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites;
import io.github.dirtyredz.evileyeclient.hud.health.HeartSprites.Status;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.sources.LazyLoadedImage;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * GUI atlas source (listed in {@code assets/minecraft/atlases/gui.json}) that derives coloured hearts
 * from the heart sprites the active resource packs provide, so coloured rows keep New Hearts' shapes and
 * shading. Runs on every resource reload with the current palette; each base sprite is decoded once.
 * Also derives the half-heart containers vanilla does not have.
 */
public record TintedHeartSource() implements SpriteSource {
    public static final MapCodec<TintedHeartSource> CODEC = MapCodec.unit(TintedHeartSource::new);
    private static final Logger LOGGER = LoggerFactory.getLogger(EvilEyeClient.MOD_ID);
    private static final String[] CONTAINERS = {"container", "container_blinking", "container_hardcore", "container_hardcore_blinking"};
    private static SpriteSourceType type;

    public static void register(net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent event) {
        type = new SpriteSourceType(CODEC);
        event.register(EvilEyeClient.id("tinted_hearts"), type);
    }

    /** Sprite id of the half container matching a vanilla container variant name. */
    public static ResourceLocation halfContainer(String containerVariant) {
        return EvilEyeClient.id("heart/" + containerVariant.replace("container", "container_half")
                .replace("container_half_hardcore", "container_hardcore_half"));
    }

    @Override
    public SpriteSourceType type() {
        return type;
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        HealthSettings settings = ClientConfig.health();
        // base sprite -> (tinted sprite id -> pixel transform)
        Map<ResourceLocation, Map<ResourceLocation, UnaryOperator<int[]>>> plan = new LinkedHashMap<>();
        planFamily(plan, settings.health(), true);
        planFamily(plan, settings.absorption(), false);
        for (String container : CONTAINERS) {
            plan.computeIfAbsent(ResourceLocation.withDefaultNamespace("hud/heart/" + container), k -> new LinkedHashMap<>())
                    .put(halfContainer(container), null);
        }
        plan.forEach((base, targets) -> emit(resources, output, base, targets));
    }

    private static void planFamily(Map<ResourceLocation, Map<ResourceLocation, UnaryOperator<int[]>>> plan, Palette palette,
                                   boolean health) {
        for (Status status : Status.values()) {
            List<Integer> colors = switch (status) {
                case NORMAL -> palette.rows();
                case POISONED -> palette.poisoned();
                case WITHERED -> palette.withered();
                case FROZEN -> palette.frozen();
            };
            for (int color : colors) {
                String base = HeartSprites.tintedBase(health, status, color);
                for (String variant : HeartSprites.VARIANTS) {
                    plan.computeIfAbsent(HeartSprites.tintSource(health, status, variant), k -> new LinkedHashMap<>())
                            .put(EvilEyeClient.id(base + variant), pixels -> HeartTint.tint(pixels, color));
                }
            }
        }
    }

    private static void emit(ResourceManager resources, Output output, ResourceLocation base,
                             Map<ResourceLocation, UnaryOperator<int[]>> targets) {
        ResourceLocation file = TEXTURE_ID_CONVERTER.idToFile(base);
        Optional<Resource> resource = resources.getResource(file);
        if (resource.isEmpty()) {
            LOGGER.warn("Missing heart sprite {}; its coloured variants are skipped", file);
            return;
        }
        LazyLoadedImage image = new LazyLoadedImage(file, resource.get(), targets.size());
        targets.forEach((id, transform) -> output.add(id, new Supplier(image, id, transform)));
    }

    /** Builds one derived sprite from the shared base image. A {@code null} transform means "left half". */
    private record Supplier(LazyLoadedImage image, ResourceLocation id, UnaryOperator<int[]> transform)
            implements SpriteSource.SpriteSupplier {
        @Override
        public SpriteContents apply(net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader loader) {
            try {
                NativeImage source = image.get();
                int width = source.getWidth();
                int height = source.getHeight();
                int[] pixels = new int[width * height];
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        pixels[y * width + x] = source.getPixelRGBA(x, y);
                    }
                }
                int[] result = transform == null ? HeartTint.leftHalf(pixels, width) : transform.apply(pixels);
                NativeImage out = new NativeImage(width, height, false);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        out.setPixelRGBA(x, y, result[y * width + x]);
                    }
                }
                return new SpriteContents(id, new FrameSize(width, height), out, ResourceMetadata.EMPTY);
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Could not build heart sprite {}", id, e);
                return null;
            } finally {
                image.release();
            }
        }

        @Override
        public void discard() {
            image.release();
        }
    }

}
