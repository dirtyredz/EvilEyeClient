package io.github.dirtyredz.evileyeclient.screens.advancements;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.ConnectionLines.Segment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

import java.util.List;

/** Draws connection segments: rectangles for straight runs, one rotated quad for diagonals. */
final class LinePainter {
    private LinePainter() {
    }

    /** Draws every segment {@code thickness} pixels wide in 0xRRGGBB. Call {@link #finish} when the batch is done. */
    static void draw(GuiGraphics graphics, List<Segment> segments, int rgb, int thickness) {
        int argb = 0xFF000000 | rgb;
        for (Segment segment : segments) {
            if (segment.isAxisAligned()) {
                int half = thickness / 2;
                graphics.fill(Math.min(segment.x1(), segment.x2()) - half, Math.min(segment.y1(), segment.y2()) - half,
                        Math.max(segment.x1(), segment.x2()) + half + 1, Math.max(segment.y1(), segment.y2()) + half + 1,
                        argb);
            } else {
                diagonal(graphics, segment, argb, thickness);
            }
        }
    }

    /** Pushes any quads still waiting in the buffer, so a scissor or pose change afterwards cannot move them. */
    static void finish(GuiGraphics graphics) {
        graphics.flush();
    }

    private static void diagonal(GuiGraphics graphics, Segment segment, int argb, int thickness) {
        float dx = segment.x2() - segment.x1();
        float dy = segment.y2() - segment.y1();
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        float nx = -dy / length * thickness / 2F;
        float ny = dx / length * thickness / 2F;
        float x1 = segment.x1() + 0.5F;
        float y1 = segment.y1() + 0.5F;
        float x2 = segment.x2() + 0.5F;
        float y2 = segment.y2() + 0.5F;
        Matrix4f pose = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        // Same winding as GuiGraphics.fill, so back-face culling treats it alike.
        buffer.addVertex(pose, x1 + nx, y1 + ny, 0F).setColor(argb);
        buffer.addVertex(pose, x2 + nx, y2 + ny, 0F).setColor(argb);
        buffer.addVertex(pose, x2 - nx, y2 - ny, 0F).setColor(argb);
        buffer.addVertex(pose, x1 - nx, y1 - ny, 0F).setColor(argb);
    }
}
