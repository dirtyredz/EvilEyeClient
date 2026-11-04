package io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Draws {@link SlotGroup}s from the active theme's {@code container/inventory.png}. What to sample is decided by
 * {@link SlotGroupArt}; this class only issues the blits, at 256x256 logical UVs so higher-resolution replacements
 * (CozyUI's is 1024) work. A vanilla texture yields vanilla slots, so the fallback needs no separate path.
 */
public final class SlotGroupPainter {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
    private static final int TEX = 256;

    private SlotGroupPainter() {
    }

    /** All cells of {@code group} at panel offset ({@code left},{@code top}). */
    public static void cells(GuiGraphics g, int left, int top, SlotGroup group) {
        draw(g, left, top, SlotGroupArt.cells(group));
    }

    /** The crafting arrow between the grid and the result slot, themed like the cells. */
    public static void arrow(GuiGraphics g, int left, int top, Rect resultCell) {
        draw(g, left, top, SlotGroupArt.arrow(resultCell));
    }

    /** The rounded outline; draw after the cells so it sits on top of the corner cells. */
    public static void outline(GuiGraphics g, int left, int top, SlotGroup group) {
        draw(g, left, top, SlotGroupArt.outline(group));
    }

    private static void draw(GuiGraphics g, int left, int top, List<Blit> blits) {
        for (Blit b : blits) {
            g.blit(TEXTURE, left + b.x(), top + b.y(), b.w(), b.h(), b.u(), b.v(), b.uw(), b.vh(), TEX, TEX);
        }
    }
}
