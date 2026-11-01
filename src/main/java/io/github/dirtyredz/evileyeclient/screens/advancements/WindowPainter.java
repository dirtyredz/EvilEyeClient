package io.github.dirtyredz.evileyeclient.screens.advancements;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.TabPlacement.Slot;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.WindowLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** Draws the window frame and tab buttons from the vanilla advancements sprites, stretched to any size. */
final class WindowPainter {
    private static final ResourceLocation WINDOW = ResourceLocation.withDefaultNamespace("textures/gui/advancements/window.png");
    private static final int CORNER = 30;
    private static final Map<String, ResourceLocation> SPRITES = new HashMap<>();

    private WindowPainter() {
    }

    /** The frame: four 30 pixel corners joined by tiled edges. The middle is left open for the tree. */
    static void drawFrame(GuiGraphics graphics, Rect window) {
        RenderSystem.enableBlend();
        int left = window.left();
        int top = window.top();
        int right = window.right() - CORNER;
        int bottom = window.bottom() - CORNER;
        int spanX = window.width() - 2 * CORNER;
        int spanY = window.height() - 2 * CORNER;
        graphics.blit(WINDOW, left, top, 0, 0, CORNER, CORNER);
        graphics.blit(WINDOW, right, top, 222, 0, CORNER, CORNER);
        graphics.blit(WINDOW, left, bottom, 0, 110, CORNER, CORNER);
        graphics.blit(WINDOW, right, bottom, 222, 110, CORNER, CORNER);
        tile(graphics, left + CORNER, top, spanX, CORNER, CORNER, 0, 192, CORNER);
        tile(graphics, left + CORNER, bottom, spanX, CORNER, CORNER, 110, 192, CORNER);
        tile(graphics, left, top + CORNER, CORNER, spanY, 0, CORNER, CORNER, 80);
        tile(graphics, right, top + CORNER, CORNER, spanY, 222, CORNER, CORNER, 80);
    }

    /** Fills a region by repeating a texture piece, clipping the last repeat. */
    private static void tile(GuiGraphics graphics, int x, int y, int width, int height, int u, int v,
                             int pieceWidth, int pieceHeight) {
        for (int dy = 0; dy < height; dy += pieceHeight) {
            for (int dx = 0; dx < width; dx += pieceWidth) {
                graphics.blit(WINDOW, x + dx, y + dy, u, v, Math.min(pieceWidth, width - dx),
                        Math.min(pieceHeight, height - dy));
            }
        }
    }

    static void drawTab(GuiGraphics graphics, Rect window, Slot slot, boolean selected) {
        String path = slot.side().spritePath(slot.first(), slot.last(), selected);
        ResourceLocation sprite = SPRITES.computeIfAbsent(path, ResourceLocation::withDefaultNamespace);
        graphics.blitSprite(sprite, window.left() + slot.x(), window.top() + slot.y(), slot.width(), slot.height());
    }

    static void drawTabIcon(GuiGraphics graphics, Rect window, Slot slot, ItemStack icon) {
        graphics.renderFakeItem(icon, window.left() + slot.x() + slot.side().iconX(),
                window.top() + slot.y() + slot.side().iconY());
    }
}
