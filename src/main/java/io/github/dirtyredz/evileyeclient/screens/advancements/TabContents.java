package io.github.dirtyredz.evileyeclient.screens.advancements;

import io.github.dirtyredz.evileyeclient.screens.advancements.layout.ScrollMath;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.WindowLayout.Rect;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/** One advancement tab: its widgets, their bounds, the scroll position and drawing of the tree. */
final class TabContents {
    private static final int TILE = 16;
    private static final float MAX_FADE = 0.3F;

    private final AdvancementNode root;
    private final DisplayInfo display;
    private final Minecraft minecraft;
    private final AdvancementSettings settings;
    private final int viewWidth;
    private final int viewHeight;
    private final int gridMaxWidth;
    private final Map<ResourceLocation, EntryWidget> widgets = new LinkedHashMap<>();
    private double scrollX;
    private double scrollY;
    private boolean positioned;
    private int minX = Integer.MAX_VALUE;
    private int minY = Integer.MAX_VALUE;
    private int maxX = Integer.MIN_VALUE;
    private int maxY = Integer.MIN_VALUE;
    private float fade;

    TabContents(Minecraft minecraft, AdvancementNode root, DisplayInfo display, AdvancementSettings settings, Rect view) {
        this.minecraft = minecraft;
        this.root = root;
        this.display = display;
        this.settings = settings;
        this.viewWidth = view.width();
        this.viewHeight = view.height();
        this.gridMaxWidth = Math.max(150, view.width() / 2);
        addAdvancement(root);
    }

    AdvancementNode rootNode() {
        return root;
    }

    AdvancementHolder holder() {
        return root.holder();
    }

    Component title() {
        return display.getTitle();
    }

    ItemStack icon() {
        return display.getIcon();
    }

    /** Adds a widget for an advancement that has display info, linked to its nearest visible ancestor. */
    void addAdvancement(AdvancementNode node) {
        DisplayInfo info = node.advancement().display().orElse(null);
        if (info == null) {
            return;
        }
        EntryWidget widget = new EntryWidget(minecraft, node, info, settings, gridMaxWidth);
        widgets.put(node.holder().id(), widget);
        EntryWidget parent = nearestParent(node);
        if (parent != null) {
            widget.connectTo(parent);
        }
        minX = Math.min(minX, widget.x());
        maxX = Math.max(maxX, widget.x() + 28);
        minY = Math.min(minY, widget.y());
        maxY = Math.max(maxY, widget.y() + 27);
    }

    @Nullable
    private EntryWidget nearestParent(AdvancementNode node) {
        for (AdvancementNode parent = node.parent(); parent != null; parent = parent.parent()) {
            EntryWidget widget = widgets.get(parent.holder().id());
            if (widget != null) {
                return widget;
            }
        }
        return null;
    }

    void setProgress(AdvancementNode node, AdvancementProgress progress) {
        EntryWidget widget = widgets.get(node.holder().id());
        if (widget != null) {
            widget.setProgress(progress);
        }
    }

    double scrollX() {
        return scrollX;
    }

    double scrollY() {
        return scrollY;
    }

    /** Restores a remembered scroll position, kept inside the current bounds. */
    void setScroll(double x, double y) {
        scrollX = ScrollMath.clamp(x, minX, maxX, viewWidth);
        scrollY = ScrollMath.clamp(y, minY, maxY, viewHeight);
        positioned = true;
    }

    void scroll(double dx, double dy) {
        center();
        scrollX = ScrollMath.clamp(scrollX + dx, minX, maxX, viewWidth);
        scrollY = ScrollMath.clamp(scrollY + dy, minY, maxY, viewHeight);
    }

    /** The first time a tab is shown it opens centred on its content. */
    private void center() {
        if (!positioned && minX != Integer.MAX_VALUE) {
            scrollX = ScrollMath.center(minX, maxX, viewWidth);
            scrollY = ScrollMath.center(minY, maxY, viewHeight);
            positioned = true;
        }
    }

    /** Background, connection lines and widgets, clipped to the viewport. */
    void drawContents(GuiGraphics graphics, Rect view) {
        center();
        graphics.enableScissor(view.left(), view.top(), view.right(), view.bottom());
        graphics.pose().pushPose();
        graphics.pose().translate((float) view.left(), (float) view.top(), 0F);
        int sx = Mth.floor(scrollX);
        int sy = Mth.floor(scrollY);
        drawBackground(graphics, sx, sy);
        if (!settings.hideLines()) {
            drawLines(graphics, sx, sy, 0x000000, 3, false);
            drawLines(graphics, sx, sy, 0, 1, true);
        }
        for (EntryWidget widget : widgets.values()) {
            if (widget.inView(sx, sy, viewWidth, viewHeight)) {
                widget.draw(graphics, sx, sy);
            }
        }
        graphics.pose().popPose();
        graphics.disableScissor();
    }

    private void drawBackground(GuiGraphics graphics, int sx, int sy) {
        ResourceLocation texture = display.getBackground().orElse(TextureManager.INTENTIONAL_MISSING_TEXTURE);
        int offsetX = sx % TILE;
        int offsetY = sy % TILE;
        for (int column = -1; column <= viewWidth / TILE + 1; column++) {
            for (int row = -1; row <= viewHeight / TILE + 1; row++) {
                graphics.blit(texture, offsetX + TILE * column, offsetY + TILE * row, 0F, 0F, TILE, TILE, TILE, TILE);
            }
        }
    }

    /** One pass over every line: an outline pass in black, then the coloured pass. */
    private void drawLines(GuiGraphics graphics, int sx, int sy, int fixedColor, int thickness, boolean coloured) {
        graphics.pose().pushPose();
        graphics.pose().translate((float) sx, (float) sy, 0F);
        for (EntryWidget widget : widgets.values()) {
            if (widget.lineInView(sx, sy, viewWidth, viewHeight)) {
                LinePainter.draw(graphics, widget.inbound(), coloured ? widget.lineColor() : fixedColor, thickness);
            }
        }
        LinePainter.finish(graphics);
        graphics.pose().popPose();
    }

    /**
     * Fade and hover box. Call with the pose translated to the viewport corner and raised in z, after the
     * contents; {@code mouseX/mouseY} are relative to that corner.
     */
    void drawHover(GuiGraphics graphics, Rect view, int mouseX, int mouseY, int screenWidth, int screenHeight) {
        graphics.pose().pushPose();
        graphics.pose().translate(0F, 0F, -200F);
        if (fade > 0F) {
            graphics.fill(0, 0, viewWidth, viewHeight, Mth.floor(fade * 255F) << 24);
        }
        EntryWidget hovered = null;
        int sx = Mth.floor(scrollX);
        int sy = Mth.floor(scrollY);
        if (mouseX > 0 && mouseX < viewWidth && mouseY > 0 && mouseY < viewHeight) {
            for (EntryWidget widget : widgets.values()) {
                if (widget.mouseOver(sx, sy, mouseX, mouseY)) {
                    hovered = widget;
                    break;
                }
            }
        }
        if (hovered != null) {
            hovered.tooltip().draw(graphics, hovered.x() + sx, hovered.y() + sy, view.left(), view.top(),
                    screenWidth, screenHeight);
        }
        graphics.pose().popPose();
        if (settings.backgroundFade()) {
            fade = hovered != null ? Mth.clamp(fade + 0.02F, 0F, MAX_FADE) : Mth.clamp(fade - 0.04F, 0F, MAX_FADE);
        }
    }

    /** The tree coordinate under a viewport position, for the debug overlay. */
    int[] treePosition(double mouseX, double mouseY) {
        return new int[]{(int) Math.floor(mouseX - scrollX - 3), (int) Math.floor(mouseY - scrollY)};
    }
}
