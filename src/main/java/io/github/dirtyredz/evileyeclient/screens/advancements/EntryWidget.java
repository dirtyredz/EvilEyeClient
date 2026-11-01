package io.github.dirtyredz.evileyeclient.screens.advancements;

import io.github.dirtyredz.evileyeclient.screens.advancements.layout.ConnectionLines;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.ConnectionLines.Segment;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementWidgetType;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;
import java.util.List;

/**
 * One advancement in a tab: its place in the tree, its progress, the line leading in from its parent and
 * the hover box. Positions and lines are fixed when the advancement arrives, never recomputed per frame.
 */
final class EntryWidget {
    static final int FRAME = 26;
    private static final int FRAME_OFFSET = 3;

    private final DisplayInfo display;
    private final AdvancementSettings settings;
    private final EntryTooltip tooltip;
    private final int x;
    private final int y;
    @Nullable
    private AdvancementProgress progress;
    private List<Segment> inbound = List.of();
    private int lineMinX;
    private int lineMinY;
    private int lineMaxX;
    private int lineMaxY;

    EntryWidget(Minecraft minecraft, AdvancementNode node, DisplayInfo display, AdvancementSettings settings,
                int gridMaxWidth) {
        this.display = display;
        this.settings = settings;
        this.x = Mth.floor(display.getX() * 28F);
        this.y = Mth.floor(display.getY() * 27F);
        this.tooltip = new EntryTooltip(minecraft, node, display, settings, gridMaxWidth);
    }

    int x() {
        return x;
    }

    int y() {
        return y;
    }

    EntryTooltip tooltip() {
        return tooltip;
    }

    boolean done() {
        return progress != null && progress.isDone();
    }

    /** Hidden advancements stay invisible until they are finished. */
    boolean visible() {
        return !display.isHidden() || done();
    }

    void setProgress(@Nullable AdvancementProgress progress) {
        this.progress = progress;
        tooltip.refresh(progress);
    }

    /** Records the line from {@code parent} to this widget. */
    void connectTo(EntryWidget parent) {
        inbound = ConnectionLines.between(parent.x, parent.y, x, y, settings.drawDirectLines());
        lineMinX = Integer.MAX_VALUE;
        lineMinY = Integer.MAX_VALUE;
        lineMaxX = Integer.MIN_VALUE;
        lineMaxY = Integer.MIN_VALUE;
        for (Segment segment : inbound) {
            lineMinX = Math.min(lineMinX, Math.min(segment.x1(), segment.x2()));
            lineMaxX = Math.max(lineMaxX, Math.max(segment.x1(), segment.x2()));
            lineMinY = Math.min(lineMinY, Math.min(segment.y1(), segment.y2()));
            lineMaxY = Math.max(lineMaxY, Math.max(segment.y1(), segment.y2()));
        }
    }

    List<Segment> inbound() {
        return inbound;
    }

    int lineColor() {
        return done() ? settings.completedLineColor() : settings.uncompletedLineColor();
    }

    /** Whether the inbound line can touch the viewport {@code [0, width) x [0, height)} when scrolled. */
    boolean lineInView(int scrollX, int scrollY, int width, int height) {
        return !inbound.isEmpty() && lineMaxX + scrollX + 2 >= 0 && lineMinX + scrollX - 2 < width
                && lineMaxY + scrollY + 2 >= 0 && lineMinY + scrollY - 2 < height;
    }

    boolean inView(int scrollX, int scrollY, int width, int height) {
        return x + scrollX + FRAME + FRAME_OFFSET >= 0 && x + scrollX < width
                && y + scrollY + FRAME >= 0 && y + scrollY < height;
    }

    /** Hit test in viewport coordinates. */
    boolean mouseOver(int scrollX, int scrollY, double mouseX, double mouseY) {
        if (!visible()) {
            return false;
        }
        int left = x + scrollX + FRAME_OFFSET;
        int top = y + scrollY;
        return mouseX >= left && mouseX <= left + FRAME && mouseY >= top && mouseY <= top + FRAME;
    }

    /** The resting frame and icon. */
    void draw(GuiGraphics graphics, int scrollX, int scrollY) {
        if (!visible()) {
            return;
        }
        boolean done = done();
        AdvancementWidgetType state = done ? AdvancementWidgetType.OBTAINED : AdvancementWidgetType.UNOBTAINED;
        Tint.apply(graphics, done ? settings.completedIconColor() : settings.uncompletedIconColor());
        graphics.blitSprite(state.frameSprite(display.getType()), x + scrollX + FRAME_OFFSET, y + scrollY, FRAME, FRAME);
        Tint.reset(graphics);
        graphics.renderFakeItem(display.getIcon(), x + scrollX + 8, y + scrollY + 5);
    }
}
