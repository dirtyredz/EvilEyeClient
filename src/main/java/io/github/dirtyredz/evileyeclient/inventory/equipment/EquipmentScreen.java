package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorState;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Size;
import io.github.dirtyredz.evileyeclient.inventory.equipment.mixin.SlotPositionAccess;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.InventorySidebar;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The equipment panel over Evil Eye Tweaks' equipment menu: equipped curios, real armour, the player, cosmetic armour
 * and cosmetic curios in one row, crafting and inventory below. Every slot is the menu's own and every click is an
 * ordinary container click; this class only places slots, draws the panel and routes input. It names neither Tweaks
 * nor Curios: what it knows about curio slots comes from the menu description.
 */
public final class EquipmentScreen extends AbstractContainerScreen<AbstractContainerMenu> {
    private static final int OFF_PANEL = -10000;
    private static final String CURIOS_KEY = "key.curios.open.desc";

    private final EquipmentView view = new EquipmentView();
    private final EquipmentControls controls = new EquipmentControls();
    private EquipmentDescription description;
    private List<EquipmentViewport.Cell> cells = List.of();
    private Size size = Size.DEFAULT;
    private EquipmentVisibilityEditor editor;
    private boolean tooSmall;
    private int ticks;

    private EquipmentScreen(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = EquipmentLayout.WIDTH;
        imageHeight = Size.DEFAULT.height();
    }

    /** The screen factory handed to Evil Eye Tweaks. */
    public static Screen create(AbstractContainerMenu menu) {
        Minecraft minecraft = Minecraft.getInstance();
        return new EquipmentScreen(menu, minecraft.player.getInventory(), Component.translatable("evileye_client.equipment.title"));
    }

    EquipmentView view() {
        return view;
    }

    /** Sidebar rectangles the panel must keep clear of, for a screen of this size. */
    static List<Rect> reservations(int width, int height) {
        List<Rect> out = new ArrayList<>();
        for (Rect2i r : InventorySidebar.reservations(width, height)) {
            out.add(new Rect(r.getX(), r.getY(), r.getWidth(), r.getHeight()));
        }
        return out;
    }

    @Override
    protected void init() {
        description = Optional.ofNullable(EquipmentDescription.read(EquipmentTweaksBridge.describe(menu)))
                .orElse(new EquipmentDescription(EquipmentDescription.PROTOCOL, 0, menu.containerId, List.of()));
        Optional<EquipmentLayout.Placement> placement = EquipmentLayout.place(width, height, reservations(width, height));
        tooSmall = placement.isEmpty();
        size = placement.map(EquipmentLayout.Placement::size).orElse(Size.COMPACT);
        imageWidth = EquipmentLayout.WIDTH;
        imageHeight = size.height();
        super.init();
        if (placement.isPresent()) {
            leftPos = placement.get().left();
            topPos = placement.get().top();
        }
        cells = EquipmentViewport.arrange(EquipmentViewport.pair(description.entries()), EquipmentLayout.COLUMNS);
        controls.setRows(EquipmentViewport.rows(cells));
        Rect button = EquipmentLayout.VISIBILITY_BUTTON;
        addRenderableWidget(Button.builder(Component.translatable("evileye_client.equipment.visibility"), b -> openEditor())
                .bounds(leftPos + button.x(), topPos + button.y(), button.width(), button.height())
                .tooltip(Tooltip.create(Component.translatable("evileye_client.equipment.visibility.tooltip")))
                .build());
        if (editor != null) {
            openEditor();
        }
        relocate();
    }

    /** Puts every menu slot where the panel draws it; curio slots outside the viewport leave the panel entirely. */
    private void relocate() {
        List<Slot> slots = menu.slots;
        Kind[] kinds = new Kind[slots.size()];
        boolean[] onScreen = new boolean[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            kinds[i] = EquipmentInteractionPolicy.fixedKind(i);
            Rect r = fixedRect(i);
            if (r != null) {
                move(slots.get(i), r);
                onScreen[i] = true;
            } else {
                moveOff(slots.get(i));
            }
        }
        for (EquipmentDescription.Curio curio : description.curios()) {
            if (curio.menuIndex() < kinds.length) {
                kinds[curio.menuIndex()] = curio.placeholder() ? Kind.PLACEHOLDER : curio.cosmetic() ? Kind.COSMETIC_CURIO : Kind.CURIO;
            }
        }
        int scroll = controls.scroll();
        for (EquipmentViewport.Cell cell : cells) {
            if (!EquipmentViewport.visible(cell, scroll, EquipmentLayout.ROWS)) {
                continue;
            }
            int row = cell.row() - scroll;
            place(slots, onScreen, cell.pair().functional(), EquipmentLayout.functionalCurio(cell.column(), row, size));
            place(slots, onScreen, cell.pair().cosmetic(), EquipmentLayout.cosmeticCurio(cell.column(), row, size));
        }
        view.update(new Rect2i(leftPos, topPos, imageWidth, imageHeight), kinds, onScreen, editor != null);
        resetInput();
    }

    private void place(List<Slot> slots, boolean[] onScreen, int menuIndex, Rect r) {
        if (menuIndex >= 0 && menuIndex < slots.size()) {
            move(slots.get(menuIndex), r);
            onScreen[menuIndex] = true;
        }
    }

    private Rect fixedRect(int i) {
        if (i == 0) {
            return EquipmentLayout.craftingResult(size);
        }
        if (i < 5) {
            return EquipmentLayout.craftingInput(i - 1, size);
        }
        if (i < 9) {
            return EquipmentLayout.armor(i - 5, size);
        }
        if (i < 36) {
            return EquipmentLayout.inventory(i - 9, size);
        }
        if (i < 45) {
            return EquipmentLayout.hotbar(i - 36, size);
        }
        if (i == 45) {
            return EquipmentLayout.offhand(size);
        }
        if (i < 50) {
            return EquipmentLayout.cosmeticArmor(i - 46, size);
        }
        return null;
    }

    private static void move(Slot slot, Rect frame) {
        ((SlotPositionAccess) slot).evileye$setX(frame.x() + 1);
        ((SlotPositionAccess) slot).evileye$setY(frame.y() + 1);
    }

    private static void moveOff(Slot slot) {
        ((SlotPositionAccess) slot).evileye$setX(OFF_PANEL);
        ((SlotPositionAccess) slot).evileye$setY(OFF_PANEL);
    }

    /** Drops gesture and vanilla drag state that may point at slots that just moved or went under the editor. */
    private void resetInput() {
        MouseGestures.resetInput();
        isQuickCrafting = false;
        quickCraftSlots.clear();
    }

    private void openEditor() {
        Rect area = new Rect(leftPos + 4, topPos + 22, imageWidth - 8, imageHeight - 26);
        editor = new EquipmentVisibilityEditor(font, area, description, currentSkinMask(), this::sendVisibility);
        view.setModal(true);
        resetInput();
    }

    private void closeEditor() {
        editor = null;
        view.setModal(false);
        resetInput();
    }

    private int currentSkinMask() {
        CosmeticArmorState.Display display = minecraft.player == null ? null : CosmeticArmorState.get(minecraft.player.getUUID());
        return display == null ? 0 : display.skinMask();
    }

    private void sendVisibility(CompoundTag request) {
        EquipmentTweaksBridge.sendVisibility(request);
        if (minecraft.player != null) {
            CosmeticArmorState.previewSkinMask(minecraft.player.getUUID(), request.getInt("SkinMask"));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (tooSmall) {
            tooSmall = false;
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(Component.translatable("evileye_client.equipment.too_small"), false);
                minecraft.player.closeContainer();
            }
            return;
        }
        if (++ticks % 10 == 0) {
            EquipmentDescription next = EquipmentDescription.read(EquipmentTweaksBridge.describe(menu));
            if (next != null) {
                description = next;
                if (editor != null) {
                    editor.refresh(next);
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (editor != null) {
            editor.render(g, mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) {
            EquipmentDescription.Curio curio = description.curio(hoveredSlot.index);
            if (curio != null) {
                Component name = Component.translatable(curio.nameKey());
                g.renderTooltip(font, curio.cosmetic() ? Component.translatable("evileye_client.equipment.cosmetic_slot", name) : name,
                        mouseX, mouseY);
            }
        }
        headingTooltip(g, mouseX - leftPos, mouseY - topPos, mouseX, mouseY);
    }

    private void headingTooltip(GuiGraphics g, int px, int py, int mouseX, int mouseY) {
        int y = EquipmentLayout.upperHeadingY(size);
        if (py < y - 1 || py > y + 9) {
            return;
        }
        String key = null;
        if (px >= 8 && px < 76) {
            key = "curios";
        } else if (px >= 92 && px < 140) {
            key = "worn";
        } else if (px >= 160 && px < 214) {
            key = "cosmetic_armor";
        } else if (px >= 224 && px < 296) {
            key = "cosmetics";
        }
        if (key != null) {
            g.renderTooltip(font, Component.translatable("evileye_client.equipment.heading." + key + ".tooltip"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;
        EquipmentPainter.panel(g, left, top, size);
        EquipmentPainter.heading(g, font, title, left + EquipmentLayout.TITLE_X, top + EquipmentLayout.TITLE_Y);
        int headingY = top + EquipmentLayout.upperHeadingY(size);
        EquipmentPainter.heading(g, font, Component.translatable("evileye_client.equipment.heading.curios"), left + 8, headingY);
        EquipmentPainter.heading(g, font, Component.translatable("evileye_client.equipment.heading.worn"), left + 92, headingY);
        Component cosmeticArmor = Component.translatable("evileye_client.equipment.heading.cosmetic_armor");
        EquipmentPainter.heading(g, font, cosmeticArmor, left + 212 - font.width(cosmeticArmor), headingY);
        EquipmentPainter.heading(g, font, Component.translatable("evileye_client.equipment.heading.cosmetics"), left + 224, headingY);
        EquipmentPainter.heading(g, font, Component.translatable("evileye_client.equipment.heading.crafting"), left + 8, top + size.height() - 84);
        EquipmentPainter.heading(g, font, Component.translatable("evileye_client.equipment.heading.inventory"), left + 71, top + size.height() - 92);
        EquipmentPainter.heading(g, font, Component.translatable("evileye_client.equipment.heading.offhand"), left + 8, top + size.height() - 34);

        for (int i = 0; i < Math.min(50, menu.slots.size()); i++) {
            Rect r = fixedRect(i);
            if (r != null) {
                EquipmentPainter.slot(g, left, top, r);
            }
        }
        int scroll = controls.scroll();
        for (EquipmentViewport.Cell cell : cells) {
            if (!EquipmentViewport.visible(cell, scroll, EquipmentLayout.ROWS)) {
                continue;
            }
            int row = cell.row() - scroll;
            frame(g, cell.pair().functional(), EquipmentLayout.functionalCurio(cell.column(), row, size));
            frame(g, cell.pair().cosmetic(), EquipmentLayout.cosmeticCurio(cell.column(), row, size));
        }
        EquipmentPainter.player(g, left, top, size, mouseX, mouseY, minecraft.player);
        EquipmentPainter.scrollbar(g, left, top, EquipmentLayout.leftGutter(size), scroll, controls.scrollable() ? EquipmentViewport.rows(cells) : 0, EquipmentLayout.ROWS);
        EquipmentPainter.scrollbar(g, left, top, EquipmentLayout.rightGutter(size), scroll, controls.scrollable() ? EquipmentViewport.rows(cells) : 0, EquipmentLayout.ROWS);
    }

    private void frame(GuiGraphics g, int menuIndex, Rect r) {
        EquipmentDescription.Curio curio = menuIndex < 0 ? null : description.curio(menuIndex);
        if (curio == null || curio.placeholder()) {
            EquipmentPainter.placeholder(g, leftPos, topPos, r);
            return;
        }
        EquipmentPainter.slot(g, leftPos, topPos, r);
        if (!curio.active()) {
            EquipmentPainter.inactive(g, leftPos, topPos, r);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Headings are drawn with the panel; vanilla's fixed title and "Inventory" positions do not apply here.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (editor != null) {
            if (!editor.mouseClicked(mouseX, mouseY)) {
                closeEditor();
            }
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && controls.press(size, mouseX - leftPos, mouseY - topPos)) {
            relocate();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (editor != null) {
            return true;
        }
        if (controls.drag(size, mouseY - topPos)) {
            relocate();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (editor != null || controls.release()) {
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (editor != null) {
            editor.mouseScrolled(scrollY);
            return true;
        }
        if (EquipmentControls.overAccessories(size, mouseX - leftPos, mouseY - topPos)) {
            if (controls.wheel(scrollY)) {
                relocate();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (editor != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                closeEditor();
            }
            return true;
        }
        KeyMapping curios = curiosKey();
        if (curios != null && curios.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private KeyMapping curiosKey() {
        for (KeyMapping mapping : minecraft.options.keyMappings) {
            if (CURIOS_KEY.equals(mapping.getName())) {
                return mapping;
            }
        }
        return null;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return editor == null && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }

    @Override
    public void removed() {
        super.removed();
        MouseGestures.resetInput();
    }
}
