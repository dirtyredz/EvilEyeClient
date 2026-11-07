package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * A square icon button inside the panel (the trash can in the bottom-right corner), framed in the screen's
 * {@link PanelTheme}; {@code selected} while the destination it opens is the one shown. What a press does is the
 * caller's.
 */
public final class PanelActionButton extends AbstractButton {
    private final PanelTheme theme;
    private final ResourceLocation icon;
    private final boolean selected;
    private final Runnable action;

    /** @param bounds screen rectangle */
    public PanelActionButton(PanelTheme theme, Rect bounds, ResourceLocation icon, Component label, boolean selected, Runnable action) {
        super(bounds.x(), bounds.y(), bounds.width(), bounds.height(), label);
        this.theme = theme;
        this.icon = icon;
        this.selected = selected;
        this.action = action;
        setTooltip(Tooltip.create(label));
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY(), right = x + width, bottom = y + height;
        g.fill(x, y, right, bottom, isHoveredOrFocused() ? theme.borderHover() : theme.border());
        g.fill(x + 1, y + 1, right - 1, bottom - 1, selected ? theme.panel() : theme.tabIdle());
        g.blit(icon, x + (width - 16) / 2, y + (height - 16) / 2, 0, 0, 16, 16, 16, 16);
        if (!active) {
            g.fill(x + 1, y + 1, right - 1, bottom - 1, 0x60000000);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
