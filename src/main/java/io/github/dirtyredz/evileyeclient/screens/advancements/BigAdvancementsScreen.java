package io.github.dirtyredz.evileyeclient.screens.advancements;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.TabPlacement;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.WindowLayout;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.TabPlacement.Slot;
import io.github.dirtyredz.evileyeclient.screens.advancements.layout.WindowLayout.Rect;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The advancements screen at any size. It reads the vanilla {@link ClientAdvancements} and changes nothing
 * in it except the selected tab, which it reports to the server exactly as vanilla does.
 */
public final class BigAdvancementsScreen extends Screen implements ClientAdvancements.Listener {
    private static final Component TITLE = Component.translatable("gui.advancements");
    private static final Component EMPTY = Component.translatable("advancements.empty");
    private static final Component SAD = Component.translatable("advancements.sad_label");
    private static final double WHEEL_STEP = 16.0;

    private final ClientAdvancements advancements;
    @Nullable
    private final Screen lastScreen;
    private final Map<ResourceLocation, TabContents> tabsById = new LinkedHashMap<>();
    private final Map<ResourceLocation, double[]> savedScroll = new HashMap<>();
    private final List<TabContents> tabs = new ArrayList<>();
    private AdvancementSettings settings = AdvancementSettings.DEFAULT;
    private Rect window = new Rect(0, 0, 0, 0);
    private Rect inside = window;
    @Nullable
    private TabContents selected;
    private int tabPage;
    private boolean dragging;

    public BigAdvancementsScreen(ClientAdvancements advancements, @Nullable Screen lastScreen) {
        super(TITLE);
        this.advancements = advancements;
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        rememberScroll();
        settings = ClientConfig.advancements();
        window = WindowLayout.window(width, height, settings.uiScaling());
        inside = WindowLayout.inside(window);
        tabsById.clear();
        tabs.clear();
        selected = null;
        advancements.setListener(this);
        if (selected == null && !tabs.isEmpty()) {
            advancements.setSelectedTab(tabs.get(0).holder(), true);
        } else {
            advancements.setSelectedTab(selected == null ? null : selected.holder(), true);
        }
        addPageButtons();
    }

    private void addPageButtons() {
        int pages = TabPlacement.pageCount(tabs.size(), window.width(), window.height());
        tabPage = Math.min(tabPage, pages - 1);
        if (pages > 1) {
            int y = window.bottom() + 4;
            addRenderableWidget(Button.builder(Component.literal("<"), button -> tabPage = Math.max(tabPage - 1, 0))
                    .pos(window.left(), y).size(20, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"),
                            button -> tabPage = Math.min(tabPage + 1, pages - 1))
                    .pos(window.right() - 20, y).size(20, 20).build());
        }
    }

    private void rememberScroll() {
        for (TabContents tab : tabsById.values()) {
            savedScroll.put(tab.holder().id(), new double[]{tab.scrollX(), tab.scrollY()});
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(lastScreen);
    }

    @Override
    public void removed() {
        advancements.setListener(null);
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            connection.send(ServerboundSeenAdvancementsPacket.closedScreen());
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (minecraft.options.keyAdvancements.matches(keyCode, scanCode)) {
            minecraft.setScreen(null);
            minecraft.mouseHandler.grabMouse();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            TabContents hit = tabAt(mouseX, mouseY);
            if (hit != null) {
                advancements.setSelectedTab(hit.holder(), true);
                return true;
            }
            dragging = inside.contains(mouseX, mouseY);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button != 0 || !dragging || selected == null) {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        selected.scroll(dragX, dragY);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (selected == null) {
            return false;
        }
        selected.scroll(scrollX * WHEEL_STEP, scrollY * WHEEL_STEP);
        return true;
    }

    @Nullable
    private TabContents tabAt(double mouseX, double mouseY) {
        if (tabs.size() <= 1) {
            return null;
        }
        int perPage = TabPlacement.perPage(window.width(), window.height());
        int first = tabPage * perPage;
        for (int i = first; i < Math.min(tabs.size(), first + perPage); i++) {
            Slot slot = TabPlacement.slot(i - first, window.width(), window.height());
            if (slot.contains(window.left(), window.top(), mouseX, mouseY)) {
                return tabs.get(i);
            }
        }
        return null;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int pages = TabPlacement.pageCount(tabs.size(), window.width(), window.height());
        if (pages > 1) {
            Component label = Component.literal((tabPage + 1) + " / " + pages);
            graphics.drawCenteredString(font, label, (window.left() + window.right()) / 2, window.bottom() + 10, -1);
        }
        renderInside(graphics);
        WindowPainter.drawFrame(graphics, window);
        renderTabs(graphics);
        graphics.drawString(font, windowTitle(), window.left() + 8, window.top() + 6, 0x404040, false);
        renderHover(graphics, mouseX, mouseY);
        renderTabTooltip(graphics, mouseX, mouseY);
    }

    private Component windowTitle() {
        return selected == null ? TITLE : Component.empty().append(TITLE).append(" - ").append(selected.title());
    }

    private void renderInside(GuiGraphics graphics) {
        if (selected == null) {
            graphics.fill(inside.left(), inside.top(), inside.right(), inside.bottom(), 0xFF000000);
            int centre = (inside.left() + inside.right()) / 2;
            graphics.drawCenteredString(font, EMPTY, centre, (inside.top() + inside.bottom()) / 2 - 4, -1);
            graphics.drawCenteredString(font, SAD, centre, inside.bottom() - 9, -1);
        } else {
            selected.drawContents(graphics, inside);
        }
    }

    private void renderTabs(GuiGraphics graphics) {
        if (tabs.size() <= 1) {
            return;
        }
        int perPage = TabPlacement.perPage(window.width(), window.height());
        int first = tabPage * perPage;
        int last = Math.min(tabs.size(), first + perPage);
        for (int i = first; i < last; i++) {
            Slot slot = TabPlacement.slot(i - first, window.width(), window.height());
            WindowPainter.drawTab(graphics, window, slot, tabs.get(i) == selected);
        }
        for (int i = first; i < last; i++) {
            WindowPainter.drawTabIcon(graphics, window, TabPlacement.slot(i - first, window.width(), window.height()),
                    tabs.get(i).icon());
        }
    }

    private void renderHover(GuiGraphics graphics, int mouseX, int mouseY) {
        if (selected == null) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate((float) inside.left(), (float) inside.top(), 400F);
        RenderSystem.enableDepthTest();
        selected.drawHover(graphics, inside, mouseX - inside.left(), mouseY - inside.top(), width, height);
        RenderSystem.disableDepthTest();
        graphics.pose().popPose();
        if (settings.showDebugCoordinates() && inside.contains(mouseX, mouseY)) {
            int[] position = selected.treePosition(mouseX - inside.left(), mouseY - inside.top());
            graphics.drawString(font, position[0] + "," + position[1], mouseX + 8, mouseY - 9, -1);
        }
    }

    private void renderTabTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        TabContents hit = tabAt(mouseX, mouseY);
        if (hit != null) {
            graphics.renderTooltip(font, hit.title(), mouseX, mouseY);
        }
    }

    // ClientAdvancements.Listener: tabs and widgets are built as advancements arrive, never per frame.

    @Override
    public void onAddAdvancementRoot(AdvancementNode root) {
        DisplayInfo info = root.advancement().display().orElse(null);
        if (info == null) {
            return;
        }
        TabContents tab = new TabContents(minecraft, root, info, settings, inside);
        double[] scroll = savedScroll.get(root.holder().id());
        if (scroll != null) {
            tab.setScroll(scroll[0], scroll[1]);
        }
        tabsById.put(root.holder().id(), tab);
        tabs.add(tab);
        if (settings.orderTabsAlphabetically()) {
            tabs.sort(Comparator.comparing(candidate -> candidate.title().getString(), String.CASE_INSENSITIVE_ORDER));
        }
    }

    @Override
    public void onRemoveAdvancementRoot(AdvancementNode root) {
    }

    @Override
    public void onAddAdvancementTask(AdvancementNode node) {
        TabContents tab = tabOf(node);
        if (tab != null) {
            tab.addAdvancement(node);
        }
    }

    @Override
    public void onRemoveAdvancementTask(AdvancementNode node) {
    }

    @Override
    public void onUpdateAdvancementProgress(AdvancementNode node, AdvancementProgress progress) {
        TabContents tab = tabOf(node);
        if (tab != null) {
            tab.setProgress(node, progress);
        }
    }

    @Override
    public void onSelectedTabChanged(@Nullable AdvancementHolder holder) {
        selected = holder == null ? null : tabsById.get(holder.id());
        if (selected != null) {
            int perPage = TabPlacement.perPage(window.width(), window.height());
            tabPage = Math.max(0, tabs.indexOf(selected)) / perPage;
        }
    }

    @Override
    public void onAdvancementsCleared() {
        tabsById.clear();
        tabs.clear();
        selected = null;
    }

    @Nullable
    private TabContents tabOf(AdvancementNode node) {
        return tabsById.get(node.root().holder().id());
    }
}
