package io.github.dirtyredz.evileyeclient.screens.controls;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Read-only list of keyboard keys that no binding uses, shown in place of the Key Binds list. */
final class FreeKeysList extends ContainerObjectSelectionList<FreeKeysList.Row> {
    /** GLFW key codes that vanilla names: printable keys, then function, navigation and keypad keys. */
    private static final int[][] KEY_RANGES = {
            {32, 32}, {39, 39}, {44, 57}, {59, 59}, {61, 61}, {65, 93}, {96, 96}, {161, 162},
            {256, 269}, {280, 284}, {290, 314}, {320, 336}, {340, 348}
    };

    FreeKeysList(Minecraft minecraft, int width, HeaderAndFooterLayout layout) {
        super(minecraft, width, layout.getContentHeight(), layout.getHeaderHeight(), 20);
    }

    /** Rebuilds the rows from the current bindings. Event driven, never per frame. */
    void refresh(KeyMapping[] mappings) {
        Set<InputConstants.Key> used = new HashSet<>();
        for (KeyMapping mapping : mappings) {
            if (!mapping.isUnbound()) {
                used.add(mapping.getKey());
            }
        }
        clearEntries();
        for (int[] range : KEY_RANGES) {
            for (int code = range[0]; code <= range[1]; code++) {
                InputConstants.Key key = InputConstants.Type.KEYSYM.getOrCreate(code);
                if (!used.contains(key)) {
                    addEntry(new Row(key.getDisplayName()));
                }
            }
        }
        setScrollAmount(0);
    }

    @Override
    public int getRowWidth() {
        return 340;
    }

    final class Row extends ContainerObjectSelectionList.Entry<Row> {
        private final Component name;

        Row(Component name) {
            this.name = name;
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovered, float partialTick) {
            graphics.drawString(FreeKeysList.this.minecraft.font, name, left, top + height / 2 - 9 / 2, -1);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of();
        }
    }
}
