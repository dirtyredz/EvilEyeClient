package io.github.dirtyredz.evileyeclient.inventory.sidebar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** One sidebar button: an item icon or texture on a faint square; clicking sends the button's command as the player. */
public final class SidebarWidget extends AbstractButton {
    private static final int BACKGROUND = 0x40000000;
    private static final int HOVER = 0x60FFFFFF;

    private final SidebarButton button;
    private final ItemStack icon;
    private final ResourceLocation texture;

    public SidebarWidget(SidebarLayout.Placed placed) {
        super(placed.x(), placed.y(), SidebarLayout.SIZE, SidebarLayout.SIZE, Component.translatable(placed.button().translationKey()));
        this.button = placed.button();
        this.icon = button.icon() == null ? ItemStack.EMPTY
                : new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(button.icon())));
        this.texture = button.texture() == null ? null : ResourceLocation.parse(button.texture());
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    public void onPress() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null
                || player.connection.getCommands().getRoot().getChild(button.rootCommand()) == null) {
            return;
        }
        player.connection.sendCommand(button.command(new SidebarButton.World(player.isCreative(), minecraft.level.isRaining())));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(getX(), getY(), getX() + width, getY() + height, isHoveredOrFocused() ? HOVER : BACKGROUND);
        if (texture != null) {
            graphics.blit(texture, getX() + 1, getY() + 1, 0, 0, 16, 16, 16, 16);
        } else {
            graphics.renderItem(icon, getX() + 1, getY() + 1);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
