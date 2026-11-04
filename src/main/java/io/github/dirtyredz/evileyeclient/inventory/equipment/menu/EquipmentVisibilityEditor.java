package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentViewport;
import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The in-panel visibility editor: one labelled list instead of per-slot buttons. Armour positions switch between
 * "Show equipment" and "Show skin" (skin hides real and cosmetic armour there); the local switch shows real
 * equipment instead of cosmetics on this client; each curio type shows Shown / Hidden / Mixed and expands to its
 * slots. Types Curios does not allow toggling are listed as locked. Every change sends the complete desired state.
 * While open it takes all panel input; nothing falls through to slots.
 */
public final class EquipmentVisibilityEditor {
    private static final int ROW = 12;
    private static final int BACKGROUND = 0xF0181818;
    private static final int BORDER = 0xFF8B8B8B;
    private static final int TEXT = 0xFFE0E0E0;
    private static final int DIM = 0xFF909090;
    private static final int SHOWN = 0xFF80E080;
    private static final int HIDDEN = 0xFFE08080;
    private static final int MIXED = 0xFFE0D080;
    private static final String[] ARMOR_KEYS = {"head", "chest", "legs", "feet"};

    private enum Type { HEADING, ARMOR, LOCAL, GROUP, ENTRY }

    private record Row(Type type, int armor, String identifier, int index) {
    }

    private final Font font;
    private final Rect area;
    private final Consumer<CompoundTag> sender;
    private final Map<String, Boolean> renders = new LinkedHashMap<>();
    private final Map<String, List<EquipmentDescription.Curio>> groups = new LinkedHashMap<>();
    private final Set<String> expanded = new HashSet<>();
    private EquipmentDescription description;
    private int skinMask;
    private int scroll;

    public EquipmentVisibilityEditor(Font font, Rect area, EquipmentDescription description, int skinMask, Consumer<CompoundTag> sender) {
        this.font = font;
        this.area = area;
        this.sender = sender;
        this.skinMask = skinMask;
        refresh(description);
    }

    /** Takes fresh render flags from the menu without discarding choices the server has not echoed yet. */
    public void refresh(EquipmentDescription next) {
        description = next;
        groups.clear();
        for (EquipmentDescription.Curio curio : next.curios()) {
            if (!curio.cosmetic() && !curio.placeholder()) {
                groups.computeIfAbsent(curio.identifier(), id -> new ArrayList<>()).add(curio);
                renders.putIfAbsent(key(curio.identifier(), curio.index()), curio.render());
            }
        }
    }

    public int skinMask() {
        return skinMask;
    }

    private static String key(String identifier, int index) {
        return identifier + '#' + index;
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(Type.HEADING, -1, "armor", 0));
        for (int k = 0; k < 4; k++) {
            rows.add(new Row(Type.ARMOR, k, null, 0));
        }
        rows.add(new Row(Type.LOCAL, -1, null, 0));
        if (!groups.isEmpty()) {
            rows.add(new Row(Type.HEADING, -1, "curios", 0));
        }
        groups.forEach((identifier, slots) -> {
            rows.add(new Row(Type.GROUP, -1, identifier, 0));
            if (expanded.contains(identifier)) {
                for (EquipmentDescription.Curio curio : slots) {
                    rows.add(new Row(Type.ENTRY, -1, identifier, curio.index()));
                }
            }
        });
        return rows;
    }

    private int visibleRows() {
        return (area.height() - 22) / ROW;
    }

    public void render(GuiGraphics g, int mouseX, int mouseY) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(area.x(), area.y(), area.right(), area.bottom(), BACKGROUND);
        g.renderOutline(area.x(), area.y(), area.width(), area.height(), BORDER);
        g.drawString(font, Component.translatable("evileye_client.equipment.visibility.title"), area.x() + 6, area.y() + 6, TEXT, false);
        Component done = Component.translatable("gui.done");
        Rect doneBox = doneBox();
        g.fill(doneBox.x(), doneBox.y(), doneBox.right(), doneBox.bottom(), doneBox.contains(mouseX, mouseY) ? 0xFF505050 : 0xFF383838);
        g.renderOutline(doneBox.x(), doneBox.y(), doneBox.width(), doneBox.height(), BORDER);
        g.drawCenteredString(font, done, doneBox.x() + doneBox.width() / 2, doneBox.y() + 3, TEXT);

        List<Row> rows = rows();
        scroll = EquipmentViewport.clamp(scroll, rows.size(), visibleRows());
        int y = area.y() + 20;
        for (int i = scroll; i < rows.size() && i < scroll + visibleRows(); i++) {
            renderRow(g, rows.get(i), area.x() + 6, y, mouseX, mouseY);
            y += ROW;
        }
        if (rows.size() > visibleRows()) {
            g.drawString(font, Component.literal((scroll + 1) + "-" + Math.min(rows.size(), scroll + visibleRows()) + "/" + rows.size()),
                    area.right() - 46, area.y() + 6, DIM, false);
        }
        g.pose().popPose();
    }

    private void renderRow(GuiGraphics g, Row row, int x, int y, int mouseX, int mouseY) {
        int stateX = area.right() - 92;
        switch (row.type()) {
            case HEADING -> g.drawString(font, Component.translatable("evileye_client.equipment.visibility." + row.identifier()), x, y, DIM, false);
            case ARMOR -> {
                g.drawString(font, Component.translatable("evileye_client.equipment.armor." + ARMOR_KEYS[row.armor()]), x + 6, y, TEXT, false);
                boolean skin = (skinMask & (1 << storage(row.armor()))) != 0;
                state(g, Component.translatable(skin ? "evileye_client.equipment.visibility.show_skin"
                        : "evileye_client.equipment.visibility.show_equipment"), stateX, y, skin ? HIDDEN : SHOWN, mouseX, mouseY);
            }
            case LOCAL -> {
                boolean show = ClientConfig.cosmeticArmor().showCosmetics();
                g.drawString(font, Component.translatable("evileye_client.equipment.visibility.local"), x + 6, y, TEXT, false);
                state(g, Component.translatable(show ? "evileye_client.equipment.visibility.cosmetics"
                        : "evileye_client.equipment.visibility.real"), stateX, y, show ? SHOWN : MIXED, mouseX, mouseY);
            }
            case GROUP -> {
                List<EquipmentDescription.Curio> slots = groups.get(row.identifier());
                String marker = expanded.contains(row.identifier()) ? "- " : "+ ";
                g.drawString(font, Component.literal(marker).append(Component.translatable(slots.get(0).nameKey()))
                        .append(" (" + slots.size() + ")"), x + 6, y, TEXT, false);
                state(g, groupState(row.identifier()), stateX, y, groupColor(row.identifier()), mouseX, mouseY);
            }
            case ENTRY -> {
                EquipmentDescription.Curio curio = find(row.identifier(), row.index());
                g.drawString(font, Component.translatable(curio.nameKey()).append(" " + (row.index() + 1)), x + 18, y, TEXT, false);
                if (!curio.toggle()) {
                    g.drawString(font, Component.translatable("evileye_client.equipment.visibility.locked"), stateX, y, DIM, false);
                } else {
                    boolean shown = renders.getOrDefault(key(row.identifier(), row.index()), true);
                    state(g, Component.translatable(shown ? "evileye_client.equipment.visibility.shown"
                            : "evileye_client.equipment.visibility.hidden"), stateX, y, shown ? SHOWN : HIDDEN, mouseX, mouseY);
                }
            }
        }
    }

    private void state(GuiGraphics g, Component text, int x, int y, int color, int mouseX, int mouseY) {
        int width = 86;
        if (mouseX >= x - 2 && mouseX < x + width && mouseY >= y - 2 && mouseY < y + ROW - 2) {
            g.fill(x - 2, y - 2, x + width, y + ROW - 2, 0xFF303030);
        }
        g.drawString(font, text, x, y, color, false);
    }

    private Rect doneBox() {
        return new Rect(area.right() - 46, area.bottom() - 18, 40, 14);
    }

    /** Storage index (0 feet .. 3 head) of armour row {@code k} (0 head .. 3 feet). */
    private static int storage(int headToFeet) {
        return 3 - headToFeet;
    }

    private EquipmentDescription.Curio find(String identifier, int index) {
        for (EquipmentDescription.Curio curio : groups.get(identifier)) {
            if (curio.index() == index) {
                return curio;
            }
        }
        throw new IllegalStateException(identifier + "#" + index);
    }

    private Component groupState(String identifier) {
        return switch (groupValue(identifier)) {
            case 1 -> Component.translatable("evileye_client.equipment.visibility.shown");
            case 0 -> Component.translatable("evileye_client.equipment.visibility.hidden");
            case -2 -> Component.translatable("evileye_client.equipment.visibility.locked");
            default -> Component.translatable("evileye_client.equipment.visibility.mixed");
        };
    }

    private int groupColor(String identifier) {
        return switch (groupValue(identifier)) {
            case 1 -> SHOWN;
            case 0 -> HIDDEN;
            case -2 -> DIM;
            default -> MIXED;
        };
    }

    /** 1 all shown, 0 all hidden, -1 mixed, -2 nothing toggleable. */
    private int groupValue(String identifier) {
        boolean any = false;
        boolean shown = false;
        boolean hidden = false;
        for (EquipmentDescription.Curio curio : groups.get(identifier)) {
            if (curio.toggle()) {
                any = true;
                if (renders.getOrDefault(key(identifier, curio.index()), true)) {
                    shown = true;
                } else {
                    hidden = true;
                }
            }
        }
        if (!any) {
            return -2;
        }
        return shown && hidden ? -1 : shown ? 1 : 0;
    }

    /** Handles a click inside the editor; false means "close the editor" (Done). Clicks never reach slots. */
    public boolean mouseClicked(double mouseX, double mouseY) {
        if (doneBox().contains(mouseX, mouseY) || !area.contains(mouseX, mouseY)) {
            return false;
        }
        int rowIndex = (int) Math.floor((mouseY - (area.y() + 20)) / ROW);
        List<Row> rows = rows();
        if (mouseY < area.y() + 20 || rowIndex < 0 || rowIndex >= visibleRows() || scroll + rowIndex >= rows.size()) {
            return true;
        }
        Row row = rows.get(scroll + rowIndex);
        boolean onState = mouseX >= area.right() - 94;
        switch (row.type()) {
            case ARMOR -> {
                skinMask ^= 1 << storage(row.armor());
                send();
            }
            case LOCAL -> ClientConfig.setShowCosmeticArmor(!ClientConfig.cosmeticArmor().showCosmetics());
            case GROUP -> {
                if (onState) {
                    int value = groupValue(row.identifier());
                    if (value != -2) {
                        boolean target = value != 1;
                        for (EquipmentDescription.Curio curio : groups.get(row.identifier())) {
                            if (curio.toggle()) {
                                renders.put(key(row.identifier(), curio.index()), target);
                            }
                        }
                        send();
                    }
                } else if (!expanded.remove(row.identifier())) {
                    expanded.add(row.identifier());
                }
            }
            case ENTRY -> {
                EquipmentDescription.Curio curio = find(row.identifier(), row.index());
                if (curio.toggle()) {
                    renders.compute(key(row.identifier(), row.index()), (k, v) -> v == null || !v);
                    send();
                }
            }
            default -> {
            }
        }
        return true;
    }

    public void mouseScrolled(double delta) {
        scroll = Math.max(0, scroll - (int) Math.signum(delta));
    }

    /** The whole desired state: skin mask and every toggleable functional slot. */
    private void send() {
        CompoundTag request = new CompoundTag();
        request.putInt("Container", description.container());
        request.putInt("Session", description.session());
        request.putInt("SkinMask", skinMask);
        ListTag entries = new ListTag();
        groups.forEach((identifier, slots) -> {
            for (EquipmentDescription.Curio curio : slots) {
                if (curio.toggle()) {
                    CompoundTag entry = new CompoundTag();
                    entry.putString("Id", identifier);
                    entry.putInt("Index", curio.index());
                    entry.putBoolean("Render", renders.getOrDefault(key(identifier, curio.index()), true));
                    entries.add(entry);
                }
            }
        });
        request.put("Entries", entries);
        sender.accept(request);
    }
}
