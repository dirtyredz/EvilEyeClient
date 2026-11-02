package io.github.dirtyredz.evileyeclient.hud.health;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import io.github.dirtyredz.evileyeclient.hud.health.HealthSettings.Palette;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Palettes as sprite lists. Vanilla entries name the active resource pack's own heart sprites (New
 * Hearts in the pack); tinted entries name sprites {@code atlas.TintedHeartSource} derives from those same
 * sprites at resource load.
 */
public final class HeartSprites {
    /** The eight variants every heart drawing has, in sprite-name form. */
    public static final String[] VARIANTS = {"full", "full_blinking", "half", "half_blinking", "hardcore_full",
            "hardcore_full_blinking", "hardcore_half", "hardcore_half_blinking"};

    private HeartSprites() {
    }

    /** Heart statuses with their own look. */
    public enum Status {
        NORMAL(""), POISONED("poisoned_"), WITHERED("withered_"), FROZEN("frozen_");

        private final String vanillaPrefix;

        Status(String vanillaPrefix) {
            this.vanillaPrefix = vanillaPrefix;
        }

        public String folder() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * One drawable heart family member: picks the variant sprite. {@code vanillaBase} is the vanilla sprite
     * path prefix of the same family, used when this drawing's own sprite is not in the atlas.
     */
    public record Drawing(String namespace, String base, String vanillaBase) {
        public ResourceLocation sprite(boolean half, boolean hardcore, boolean blinking) {
            return ResourceLocation.fromNamespaceAndPath(namespace, base + variant(half, hardcore, blinking));
        }

        /** The vanilla heart of the same family and variant; always registered by vanilla. */
        public ResourceLocation fallback(boolean half, boolean hardcore, boolean blinking) {
            return ResourceLocation.withDefaultNamespace(vanillaBase + variant(half, hardcore, blinking));
        }

        private static String variant(boolean half, boolean hardcore, boolean blinking) {
            return (hardcore ? "hardcore_" : "") + (half ? "half" : "full") + (blinking ? "_blinking" : "");
        }
    }

    /** Where resource packs keep GUI atlas sprites; atlas sprite ids are relative to it. */
    public static final String SPRITE_DIRECTORY = "textures/gui/sprites";

    /** The texture file of a GUI atlas sprite id such as {@code minecraft:hud/heart/full}. */
    public static ResourceLocation spriteFile(ResourceLocation spriteId) {
        return spriteId.withPath(SPRITE_DIRECTORY + "/" + spriteId.getPath() + ".png");
    }

    public static Drawing vanilla(String prefix) {
        return new Drawing("minecraft", "hud/heart/" + prefix, "hud/heart/" + prefix);
    }

    /** {@code health} selects the health or absorption family. */
    public static Drawing tinted(boolean health, Status status, int rgb) {
        return new Drawing(EvilEyeClient.MOD_ID, tintedBase(health, status, rgb), "hud/heart/" + vanillaPrefix(health, status));
    }

    /** Sprite path prefix (before the variant) of a tinted drawing. */
    public static String tintedBase(boolean health, Status status, int rgb) {
        return "heart/" + (health ? "health" : "absorbing") + "/" + status.folder() + "/"
                + String.format(Locale.ROOT, "%06x", rgb & 0xFFFFFF) + "/";
    }

    /** The vanilla sprite a tinted drawing is derived from. */
    public static ResourceLocation tintSource(boolean health, Status status, String variant) {
        return ResourceLocation.withDefaultNamespace("hud/heart/" + vanillaPrefix(health, status) + variant);
    }

    private static String vanillaPrefix(boolean health, Status status) {
        return health ? status.vanillaPrefix : "absorbing_";
    }

    /** Health rows: optionally the pack's own hearts first, then one tinted colour per row. */
    public static List<Drawing> rows(Palette palette, boolean health) {
        List<Drawing> drawings = new ArrayList<>();
        if (palette.vanillaFirst() || palette.rows().isEmpty()) {
            drawings.add(vanilla(health ? "" : "absorbing_"));
        }
        for (int color : palette.rows()) {
            drawings.add(tinted(health, Status.NORMAL, color));
        }
        return List.copyOf(drawings);
    }

    /**
     * A status pair (top, bottom). Health with a single colour keeps the pack's own status heart first,
     * as Colorful Hearts did; absorption always uses two tinted colours.
     */
    public static List<Drawing> status(Palette palette, boolean health, Status status) {
        List<Integer> colors = switch (status) {
            case POISONED -> palette.poisoned();
            case WITHERED -> palette.withered();
            case FROZEN -> palette.frozen();
            case NORMAL -> palette.rows();
        };
        if (colors.isEmpty()) {
            Drawing own = vanilla(health ? status.vanillaPrefix : "absorbing_");
            return List.of(own, own);
        }
        if (health && colors.size() == 1) {
            return List.of(vanilla(status.vanillaPrefix), tinted(true, status, colors.get(0)));
        }
        return List.of(tinted(health, status, colors.get(0)), tinted(health, status, colors.get(Math.min(1, colors.size() - 1))));
    }
}
