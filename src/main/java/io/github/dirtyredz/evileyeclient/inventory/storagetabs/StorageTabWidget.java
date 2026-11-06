package io.github.dirtyredz.evileyeclient.inventory.storagetabs;

import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelStyle;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.obstacles.ScreenObstacles;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** One storage tab (framed in the equipment strip, a faint square in a row): the target's item, hidden until its target exists. */
final class StorageTabWidget extends AbstractButton implements ScreenObstacles.PlacedAfterRail {
    private static final int BACKGROUND = 0x40000000;
    private static final int HOVER = 0x60FFFFFF;

    private final StorageTab tab;
    private final Runnable action;
    private ItemStack icon = ItemStack.EMPTY;
    private StorageTabLayout.Style style = StorageTabLayout.Style.ROW;

    StorageTabWidget(StorageTab tab, Runnable action) {
        super(0, 0, StorageTabLayout.SIZE, StorageTabLayout.SIZE, Component.translatable(tab.translationKey()));
        this.tab = tab;
        this.action = action;
        this.visible = false;
        this.active = false;
    }

    StorageTab tab() {
        return tab;
    }

    /** Shows the tab at {@code at} with {@code icon} and its style, or hides it when {@code at} is null. */
    void show(ItemStack icon, StorageTabLayout.Slot at) {
        boolean shown = at != null;
        this.visible = shown;
        this.active = shown;
        if (shown) {
            this.style = at.style();
            setPosition(at.rect().x(), at.rect().y());
            if (!ItemStack.matches(this.icon, icon)) {
                setTooltip(Tooltip.create(Component.translatable(tab.translationKey(), icon.getHoverName())));
            }
            this.icon = icon;
        }
    }

    @Override
    public void onPress() {
        if (visible && active) {
            action.run();
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (style == StorageTabLayout.Style.STRIP) {
            int border = isHoveredOrFocused() ? EquipmentPanelStyle.BORDER_HOVER : EquipmentPanelStyle.BORDER;
            graphics.fill(getX(), getY(), getX() + width, getY() + height, border);
            graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, EquipmentPanelStyle.PANEL);
        } else {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, isHoveredOrFocused() ? HOVER : BACKGROUND);
        }
        graphics.renderItem(icon, getX() + 1, getY() + 1);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
