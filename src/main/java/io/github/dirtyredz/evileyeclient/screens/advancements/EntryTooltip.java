package io.github.dirtyredz.evileyeclient.screens.advancements;

import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Cell;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Criterion;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.CriteriaList.Grid;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementWidgetType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The hover box of one advancement: title bar split by progress, description, and the criteria grid.
 * Text is measured and wrapped once; the criteria are rebuilt only when the advancement's progress changes.
 */
final class EntryTooltip {
    private static final ResourceLocation TITLE_BOX = ResourceLocation.withDefaultNamespace("advancements/title_box");
    private static final int BAR_HEIGHT = 26;
    private static final int BAR_SPRITE_WIDTH = 200;
    private static final int TITLE_MAX_WIDTH = 163;
    private static final int DESCRIPTION_COLOR = 0xFFAAAAAA;
    private static final int MIN_DESCRIPTION_WIDTH = 120;
    private static final int LINE = 9;

    private final Font font;
    private final DisplayInfo display;
    private final AdvancementNode node;
    private final AdvancementSettings settings;
    private final int gridMaxWidth;
    private final FormattedCharSequence title;
    private final List<FormattedCharSequence> description;
    private final int baseBoxWidth;
    private List<Component> cellTexts = List.of();
    private Grid grid = Grid.EMPTY;
    @Nullable
    private AdvancementProgress progress;

    EntryTooltip(Minecraft minecraft, AdvancementNode node, DisplayInfo display, AdvancementSettings settings,
                 int gridMaxWidth) {
        this.font = minecraft.font;
        this.node = node;
        this.display = display;
        this.settings = settings;
        this.gridMaxWidth = gridMaxWidth;
        this.title = Language.getInstance().getVisualOrder(font.substrByWidth(display.getTitle(), TITLE_MAX_WIDTH));
        int steps = node.advancement().requirements().size();
        int progressWidth = steps <= 1 ? 0 : font.width(Component.translatable("advancements.progress", steps, steps)) + 8;
        int titleWidth = 29 + font.width(title) + progressWidth;
        Component text = ComponentUtils.mergeStyles(display.getDescription().copy(),
                Style.EMPTY.withColor(display.getType().getChatColor()));
        List<FormattedText> lines = font.getSplitter().splitLines(text, Math.max(titleWidth, MIN_DESCRIPTION_WIDTH), Style.EMPTY);
        this.description = Language.getInstance().getVisualOrder(lines);
        int textWidth = titleWidth;
        for (FormattedCharSequence line : description) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        this.baseBoxWidth = textWidth + 3 + 5;
    }

    /** Rebuilds the criteria grid for new progress. */
    void refresh(@Nullable AdvancementProgress progress) {
        this.progress = progress;
        int steps = node.advancement().requirements().size();
        if (progress == null || !CriteriaList.applies(settings.criteriaDetail(), steps, progress.isDone())) {
            cellTexts = List.of();
            grid = Grid.EMPTY;
            return;
        }
        List<Criterion> criteria = new ArrayList<>();
        for (String name : node.advancement().requirements().names()) {
            CriterionProgress criterion = progress.getCriterion(name);
            criteria.add(new Criterion(name, criterion != null && criterion.isDone()));
        }
        List<Cell> cells = CriteriaList.cells(settings.criteriaDetail(), criteria);
        List<Component> texts = new ArrayList<>(cells.size());
        int[] widths = new int[cells.size()];
        for (int i = 0; i < cells.size(); i++) {
            texts.add(cellText(cells.get(i)));
            widths[i] = font.width(texts.get(i));
        }
        cellTexts = texts;
        grid = CriteriaList.grid(widths, gridMaxWidth);
    }

    private Component cellText(Cell cell) {
        boolean whole = settings.colorWholeCriteriaText();
        return switch (cell.kind()) {
            case OBTAINED -> marked(" + ", ChatFormatting.GREEN, label(cell.name()), ChatFormatting.GREEN, whole);
            case UNOBTAINED -> marked(" x ", ChatFormatting.DARK_RED, label(cell.name()), ChatFormatting.DARK_RED, whole);
            case REMAINING -> marked(" x ", ChatFormatting.DARK_RED,
                    Component.translatable("evileye_client.advancements.remaining", cell.remaining())
                            .withStyle(ChatFormatting.ITALIC), ChatFormatting.DARK_RED, whole);
        };
    }

    private static Component marked(String mark, ChatFormatting markColor, MutableComponent text,
                                    ChatFormatting textColor, boolean wholeText) {
        return Component.literal(mark).withStyle(markColor).append(text.withStyle(wholeText ? textColor : ChatFormatting.WHITE));
    }

    /** Pack or resource-pack translation if one exists, else a prettified raw name. */
    private MutableComponent label(String name) {
        ResourceLocation id = node.holder().id();
        String own = "evileye_client.advancements.criterion." + id.getNamespace() + "." + id.getPath().replace('/', '.')
                + "." + name.replace(':', '.');
        String upstream = "betteradvancements.criterion." + id + "." + name;
        Language language = Language.getInstance();
        if (language.has(own)) {
            return Component.translatable(own);
        }
        if (language.has(upstream)) {
            return Component.translatable(upstream);
        }
        return Component.literal(CriteriaList.prettyName(name));
    }

    /**
     * Draws the box. {@code nodeX/nodeY} are the widget's position in the viewport (the pose is already
     * translated to the viewport's corner); {@code originX/originY} are that corner on screen.
     */
    void draw(GuiGraphics graphics, int nodeX, int nodeY, int originX, int originY, int screenWidth, int screenHeight) {
        boolean showGrid = grid.rows() > 0
                && CriteriaList.visible(settings.criteriaDetailRequiresShift(), Screen.hasShiftDown());
        int descriptionHeight = description.size() * LINE;
        int maxRows = Math.max(1, (screenHeight - 70 - descriptionHeight) / LINE);
        int pages = showGrid ? CriteriaList.pageCount(grid.rows(), maxRows) : 1;
        int page = CriteriaList.page(Util.getMillis() / 50, pages, settings.criteriaRotationSpeed());
        int reservedRows = showGrid ? Math.min(grid.rows(), maxRows) : 0;
        int footerHeight = pages > 1 ? LINE : 0;
        int width = showGrid ? Math.max(baseBoxWidth, grid.width() + 10) : baseBoxWidth;
        int height = 32 + descriptionHeight + reservedRows * LINE + footerHeight;
        boolean left = originX + nodeX + width + 26 >= screenWidth;
        boolean up = originY + nodeY + height > screenHeight;
        int boxLeft = left ? nodeX - width + 26 + 6 : nodeX;
        int boxTop = up ? nodeY + BAR_HEIGHT - height : nodeY;

        if (!description.isEmpty() || showGrid) {
            graphics.blitSprite(TITLE_BOX, boxLeft, boxTop, width, height);
        }
        drawBar(graphics, boxLeft, nodeX, nodeY, width, left);

        int textY = up ? boxTop + 7 : nodeY + 9 + 17;
        for (int i = 0; i < description.size(); i++) {
            graphics.drawString(font, description.get(i), boxLeft + 5, textY + i * LINE, DESCRIPTION_COLOR, false);
        }
        if (showGrid) {
            drawGrid(graphics, boxLeft + 5, textY + descriptionHeight, maxRows, page, pages);
        }
        graphics.renderFakeItem(display.getIcon(), nodeX + 8, nodeY + 5);
    }

    private void drawBar(GuiGraphics graphics, int boxLeft, int nodeX, int nodeY, int width, boolean left) {
        float percent = progress == null ? 0F : progress.getPercent();
        int split = Mth.floor(percent * width);
        boolean leftDone;
        boolean rightDone;
        boolean iconDone;
        if (percent >= 1F) {
            split = width / 2;
            leftDone = rightDone = iconDone = true;
        } else if (split < 2) {
            split = width / 2;
            leftDone = rightDone = iconDone = false;
        } else if (split > width - 2) {
            split = width / 2;
            leftDone = rightDone = true;
            iconDone = false;
        } else {
            leftDone = true;
            rightDone = false;
            iconDone = false;
        }
        int rest = width - split;
        Tint.apply(graphics, titleColor(leftDone));
        graphics.blitSprite(state(leftDone).boxSprite(), BAR_SPRITE_WIDTH, BAR_HEIGHT, 0, 0, boxLeft, nodeY, split, BAR_HEIGHT);
        Tint.apply(graphics, titleColor(rightDone));
        graphics.blitSprite(state(rightDone).boxSprite(), BAR_SPRITE_WIDTH, BAR_HEIGHT,
                Math.max(0, BAR_SPRITE_WIDTH - rest), 0, boxLeft + split, nodeY, rest, BAR_HEIGHT);
        Tint.apply(graphics, iconDone ? settings.completedIconColor() : settings.uncompletedIconColor());
        graphics.blitSprite(state(iconDone).frameSprite(display.getType()), nodeX + 3, nodeY, 26, BAR_HEIGHT);
        Tint.reset(graphics);

        Component progressText = progress == null ? null : progress.getProgressText();
        int progressWidth = progressText == null ? 0 : font.width(progressText);
        if (left) {
            graphics.drawString(font, title, boxLeft + 5, nodeY + 9, -1);
            if (progressText != null) {
                graphics.drawString(font, progressText, nodeX - progressWidth, nodeY + 9, -1);
            }
        } else {
            graphics.drawString(font, title, nodeX + 32, nodeY + 9, -1);
            if (progressText != null) {
                graphics.drawString(font, progressText, nodeX + width - progressWidth - 5, nodeY + 9, -1);
            }
        }
    }

    private void drawGrid(GuiGraphics graphics, int x, int y, int maxRows, int page, int pages) {
        int firstRow = page * maxRows;
        int lastRow = Math.min(grid.rows(), firstRow + maxRows);
        int columnX = x;
        for (int column = 0; column < grid.columns(); column++) {
            for (int row = firstRow; row < lastRow; row++) {
                int index = grid.cellIndex(column, row);
                if (index < cellTexts.size()) {
                    graphics.drawString(font, cellTexts.get(index), columnX, y + (row - firstRow) * LINE,
                            DESCRIPTION_COLOR, false);
                }
            }
            columnX += grid.columnWidths()[column];
        }
        if (pages > 1) {
            Component footer = Component.translatable("evileye_client.advancements.page", page + 1, pages);
            graphics.drawString(font, footer, x, y + Math.min(grid.rows(), maxRows) * LINE, DESCRIPTION_COLOR, false);
        }
    }

    private int titleColor(boolean done) {
        return done ? settings.completedTitleColor() : settings.uncompletedTitleColor();
    }

    private static AdvancementWidgetType state(boolean done) {
        return done ? AdvancementWidgetType.OBTAINED : AdvancementWidgetType.UNOBTAINED;
    }
}
