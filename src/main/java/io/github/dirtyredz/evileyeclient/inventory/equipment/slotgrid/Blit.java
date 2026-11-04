package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

/**
 * One textured draw: destination ({@code x},{@code y},{@code w},{@code h}) in panel-relative logical pixels,
 * sampled from the 256x256 logical texture at ({@code u},{@code v}) over {@code uw}x{@code vh} (stretched when the
 * source size differs). Pure data so the exact draw list can be verified offline without Minecraft.
 */
public record Blit(int x, int y, int w, int h, int u, int v, int uw, int vh) {
    public static Blit copy(int x, int y, int w, int h, int u, int v) {
        return new Blit(x, y, w, h, u, v, w, h);
    }

    public Blit shifted(int dx, int dy) {
        return new Blit(x + dx, y + dy, w, h, u, v, uw, vh);
    }
}
