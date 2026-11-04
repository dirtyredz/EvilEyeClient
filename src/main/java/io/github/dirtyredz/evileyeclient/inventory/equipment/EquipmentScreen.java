package io.github.dirtyredz.evileyeclient.inventory.equipment;

import io.github.dirtyredz.evileyeclient.integration.tweaks.EquipmentTweaksBridge;
import io.github.dirtyredz.evileyeclient.inventory.cosmeticarmor.CosmeticArmorState;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentInteractionPolicy.Kind;
import io.github.dirtyredz.evileyeclient.inventory.equipment.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.mixin.SlotPositionAccess;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroup;
import io.github.dirtyredz.evileyeclient.inventory.equipment.slotgrid.SlotGroupPainter;
import io.github.dirtyredz.evileyeclient.inventory.gestures.MouseGestures;
import io.github.dirtyredz.evileyeclient.inventory.sidebar.InventorySidebar;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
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
 * Tabbed equipment presentation over Evil Eye Tweaks' menu, with crafting and inventory below.
 * Every slot is the menu's own and every click is an
 * ordinary container click; this class only places slots, draws the panel and routes input. It names neither Tweaks
 * nor Curios: what it knows about curio slots comes from the menu description.
 */
public final class EquipmentScreen extends AbstractContainerScreen<AbstractContainerMenu> {
    private static final int OFF_PANEL = -10000;
    private static final String CURIOS_KEY = "key.curios.open.desc";

    private final EquipmentView view = new EquipmentView();
    private EquipmentTab tab=EquipmentTab.EQUIPMENT;
    private EquipmentGridLayout grid;
    private int page;
    private final EquipmentInfoPanel info=new EquipmentInfoPanel();
    private EquipmentDescription description;
    private List<EquipmentDescription.Curio> shownCurios=List.of();
    private EquipmentVisibilityEditor editor;
    private boolean tooSmall;
    private int ticks;

    private EquipmentScreen(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = EquipmentLayout.WIDTH;
        imageHeight = 236;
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
        int count=(int)description.curios().stream().filter(c->!c.placeholder() && c.cosmetic()==(tab==EquipmentTab.COSMETICS)).count();
        grid=EquipmentGridLayout.of(width,height,count);
        var placement=grid.place(width,height,reservations(width,height));
        tooSmall=placement.isEmpty();
        imageWidth=grid.width();imageHeight=grid.height();
        super.init();
        if(placement.isPresent()){leftPos=placement.get().x();topPos=placement.get().y();}
        shownCurios=description.curios().stream().filter(c->!c.placeholder() && c.cosmetic()==(tab==EquipmentTab.COSMETICS)).toList();
        info.refresh(minecraft.player);
        page=Math.clamp(page,0,pageCount()-1);
        for(var choice:EquipmentTab.values()){
            addRenderableWidget(new EquipmentTabButton(leftPos,topPos,imageWidth,choice,tab==choice,()->{
                if(tab!=choice){tab=choice;page=0;closeEditor();rebuildWidgets();}
            }));
        }
        if(tab==EquipmentTab.COSMETICS)addRenderableWidget(Button.builder(Component.literal("Visibility"),b->openEditor())
            .bounds(leftPos+8,topPos+32,84,18).build());
        if(pageCount()>1){
            addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);relocate();})
                .bounds(leftPos+imageWidth-94,topPos+pageControlY(),20,18).build());
            addRenderableWidget(Button.builder(Component.literal(">"),b->{page=Math.min(pageCount()-1,page+1);relocate();})
                .bounds(leftPos+imageWidth-28,topPos+pageControlY(),20,18).build());
        }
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
        if(tab!=EquipmentTab.INFO)for(int i=page*grid.capacity();i<Math.min(shownCurios.size(),(page+1)*grid.capacity());i++){
            place(slots,onScreen,shownCurios.get(i).menuIndex(),grid.cell(i-page*grid.capacity()));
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

    private int pageCount(){return tab==EquipmentTab.INFO?info.pages(imageHeight):grid.pages(shownCurios.size());}
    private int pageControlY(){return tab==EquipmentTab.INFO?imageHeight-24:32;}
    private Rect fixedRect(int i){return grid.fixed(i,tab);}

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
        Rect area = new Rect(leftPos + 4, topPos + 32, imageWidth - 8, imageHeight - 36);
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
        if (tab==EquipmentTab.INFO) {
            int previousPages=pageCount();
            info.refresh(minecraft.player);
            page=Math.min(page,pageCount()-1);
            if(previousPages!=pageCount())rebuildWidgets();
        }
        if (++ticks % 10 == 0) {
            EquipmentDescription next = EquipmentDescription.read(EquipmentTweaksBridge.describe(menu));
            if (next != null) {
                description = next;
                shownCurios=next.curios().stream().filter(c->!c.placeholder() && c.cosmetic()==(tab==EquipmentTab.COSMETICS)).toList();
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
        if(tab==EquipmentTab.INFO)info.tooltip(g,font,leftPos,topPos,imageWidth,imageHeight,page,mouseX,mouseY);
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) {
            EquipmentDescription.Curio curio = description.curio(hoveredSlot.index);
            if (curio != null) {
                Component name = Component.translatable(curio.nameKey());
                g.renderTooltip(font, curio.cosmetic() ? Component.translatable("evileye_client.equipment.cosmetic_slot", name) : name,
                        mouseX, mouseY);
            }
        }
    }

    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
        int frameTop=topPos+EquipmentTab.FRAME_TOP;
        g.fill(leftPos,frameTop,leftPos+imageWidth,topPos+imageHeight,EquipmentTabButton.PANEL);
        // Leave the selected tab's join open; the rest of the top edge remains visible.
        Rect selected=tab.bounds(imageWidth);
        g.fill(leftPos,frameTop,leftPos+selected.x()+1,frameTop+1,EquipmentTabButton.BORDER);
        g.fill(leftPos+selected.right()-1,frameTop,leftPos+imageWidth,frameTop+1,EquipmentTabButton.BORDER);
        g.fill(leftPos,frameTop,leftPos+1,topPos+imageHeight,EquipmentTabButton.BORDER);
        g.fill(leftPos+imageWidth-1,frameTop,leftPos+imageWidth,topPos+imageHeight,EquipmentTabButton.BORDER);
        g.fill(leftPos,topPos+imageHeight-1,leftPos+imageWidth,topPos+imageHeight,EquipmentTabButton.BORDER);
        List<SlotGroup> groups=new ArrayList<>(grid.fixedGroups(tab));
        for(SlotGroup group:groups)SlotGroupPainter.cells(g,leftPos,topPos,group);
        Rect result=fixedRect(0);
        if(result!=null)SlotGroupPainter.arrow(g,leftPos,topPos,result);
        if(tab==EquipmentTab.INFO)info.render(g,font,leftPos,topPos,imageWidth,imageHeight,page);
        else {
            net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(g,
                leftPos+32,topPos+54,leftPos+96,topPos+126,30,0.0625F,mouseX,mouseY,minecraft.player);
            int shown=Math.max(0,Math.min(shownCurios.size()-page*grid.capacity(),grid.capacity()));
            List<SlotGroup> curioGroups=grid.curioGroups(shown);
            groups.addAll(curioGroups);
            for(SlotGroup group:curioGroups)SlotGroupPainter.cells(g,leftPos,topPos,group);
            for(int i=0;i<shown;i++)
                frame(g,shownCurios.get(page*grid.capacity()+i).menuIndex(),grid.cell(i));
            g.drawString(font,tab==EquipmentTab.COSMETICS?"Cosmetic curios":"Equipped curios",leftPos+104,topPos+38,0xffb1eee1,false);
        }
        for(SlotGroup group:groups)SlotGroupPainter.outline(g,leftPos,topPos,group);
        if(pageCount()>1)g.drawCenteredString(font,(page+1)+" / "+pageCount(),leftPos+imageWidth-51,topPos+pageControlY()+5,0xffffffff);
        if(tab!=EquipmentTab.INFO)g.drawString(font,"Inventory",leftPos+112,topPos+imageHeight-94,0xffb1eee1,false);
    }

    private void frame(GuiGraphics g, int menuIndex, Rect r) {
        EquipmentDescription.Curio curio = menuIndex < 0 ? null : description.curio(menuIndex);
        if (curio == null || curio.placeholder()) {
            EquipmentPainter.placeholder(g, leftPos, topPos, r);
            return;
        }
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
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (editor != null) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (editor != null) {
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
