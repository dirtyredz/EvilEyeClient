package io.github.dirtyredz.evileyeclient.hud.pickup.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/**
 * Draws something (an item model) semi-transparent: items render opaque, so they are drawn into an
 * off-screen target first and that target is composited back with the wanted alpha. Used only while an
 * entry is fading; opaque entries draw directly. The target is created lazily and follows the window
 * size.
 */
public final class FadeBuffer {
    private static RenderTarget target;

    private FadeBuffer() {
    }

    /** Runs {@code draw} into the off-screen target, then composites it over the screen at {@code alpha}. */
    public static void drawFaded(GuiGraphics graphics, float alpha, Runnable draw) {
        Minecraft minecraft = Minecraft.getInstance();
        Window window = minecraft.getWindow();
        RenderTarget buffer = target(window);
        graphics.flush();
        int previous = GlStateManager.getBoundFramebuffer();
        buffer.setClearColor(0F, 0F, 0F, 0F);
        buffer.clear(Minecraft.ON_OSX);
        buffer.bindWrite(false);
        draw.run();
        graphics.flush();
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, previous);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
        RenderSystem.setShaderTexture(0, buffer.getColorTextureId());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.disableDepthTest();
        // Full-screen quad in GUI coordinates with an identity pose: the buffer already holds the
        // pose-transformed drawing, and the GUI projection maps these coordinates to the window.
        Matrix4f matrix = new Matrix4f();
        float w = window.getGuiScaledWidth();
        float h = window.getGuiScaledHeight();
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(matrix, 0F, 0F, 0F).setUv(0F, 1F);
        quad.addVertex(matrix, 0F, h, 0F).setUv(0F, 0F);
        quad.addVertex(matrix, w, h, 0F).setUv(1F, 0F);
        quad.addVertex(matrix, w, 0F, 0F).setUv(1F, 1F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static RenderTarget target(Window window) {
        if (target == null) {
            target = new TextureTarget(window.getWidth(), window.getHeight(), true, Minecraft.ON_OSX);
        } else if (target.width != window.getWidth() || target.height != window.getHeight()) {
            target.resize(window.getWidth(), window.getHeight(), Minecraft.ON_OSX);
        }
        return target;
    }
}
