package io.github.dirtyredz.evileyeclient.options.resourcepacks;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.options.resourcepacks.PackPolicy.PackOverride;
import io.github.dirtyredz.evileyeclient.options.resourcepacks.mixin.PackAccessor;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackRepository;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Applies {@link PackPolicy} to the client's resource-pack repository (Resource Pack Overrides
 * replacement): overrides on every discovered pack, the first-launch selection, and the fallback
 * selection after a failed resource reload. The policy file is read once per session; the mod never
 * writes it.
 */
public final class PackOverrides {
    public static final String FILE = "evileye_client/resourcepacks.json";
    private static final Logger LOGGER = LoggerFactory.getLogger(EvilEyeClient.MOD_ID);

    private static volatile PackPolicy policy;
    private static int failuresLeft = -1;

    private PackOverrides() {
    }

    public static PackPolicy policy() {
        PackPolicy current = policy;
        if (current == null) {
            current = load(FMLPaths.CONFIGDIR.get().resolve(FILE));
            policy = current;
        }
        return current;
    }

    static PackPolicy load(Path file) {
        if (!Files.isRegularFile(file)) {
            return PackPolicy.EMPTY;
        }
        try {
            return PackPolicy.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Ignoring the resource-pack policy {}: {}", file, e.getMessage());
            return PackPolicy.EMPTY;
        }
    }

    /** Called before the repository rebuilds its selection: overrides every discovered pack. */
    public static void applyAll(Iterable<Pack> packs) {
        PackPolicy current = policy();
        for (Pack pack : packs) {
            apply(pack, current.overrideFor(pack.getId()));
        }
    }

    private static void apply(Pack pack, PackOverride override) {
        if (override.isEmpty()) {
            return;
        }
        PackAccessor access = (PackAccessor) pack;
        if (override.required() != null || override.fixedPosition() != null || override.defaultPosition() != null) {
            PackSelectionConfig old = pack.selectionConfig();
            access.evileye$setSelectionConfig(new PackSelectionConfig(
                    override.required() != null ? override.required() : old.required(),
                    override.defaultPosition() != null ? override.defaultPosition() : old.defaultPosition(),
                    override.fixedPosition() != null ? override.fixedPosition() : old.fixedPosition()));
        }
        if (Boolean.TRUE.equals(override.forceCompatible())) {
            Pack.Metadata old = access.evileye$getMetadata();
            access.evileye$setMetadata(new Pack.Metadata(old.description(), PackCompatibility.COMPATIBLE,
                    old.requestedFeatures(), old.overlays(), old.isHidden()));
        }
    }

    /** The first-launch selection, in order. */
    public static List<String> defaultPacks() {
        return policy().defaultPacks();
    }

    /**
     * The selection to fall back to after a failed reload: the defaults while this session's budget lasts,
     * then nothing (vanilla behaviour), so a broken default pack cannot loop forever.
     */
    public static List<String> afterFailedReload() {
        if (failuresLeft < 0) {
            failuresLeft = policy().failedReloads();
        }
        return failuresLeft-- > 0 ? defaultPacks() : List.of();
    }

    /** Ids the repository knows, accepting the {@code file/} prefix being omitted as vanilla options do. */
    public static Pack find(PackRepository repository, String id) {
        Pack pack = repository.getPack(id);
        return pack == null && !id.startsWith("file/") ? repository.getPack("file/" + id) : pack;
    }
}
