package io.github.dirtyredz.evileyeclient.config.sections;

import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings;
import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings.ItemScaling;
import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings.ScrollDirection;
import io.github.dirtyredz.evileyeclient.inventory.gestures.GestureSettings.SearchOrder;
import net.neoforged.neoforge.common.ModConfigSpec;

/** {@code [gestures]}: drag and wheel item moves in inventory screens. */
public final class GesturesSection {
    private final ModConfigSpec.BooleanValue rmbDrag;
    private final ModConfigSpec.BooleanValue lmbDragWithItem;
    private final ModConfigSpec.BooleanValue lmbDragWithoutItem;
    private final ModConfigSpec.BooleanValue wheel;
    private final StringChoice<SearchOrder> wheelSearchOrder;
    private final StringChoice<ScrollDirection> wheelScrollDirection;
    private final StringChoice<ItemScaling> wheelItemScaling;

    public GesturesSection(ModConfigSpec.Builder builder) {
        GestureSettings d = GestureSettings.DEFAULT;
        builder.comment("Inventory gestures: drag to spread or gather items, scroll to move them.").push("gestures");
        rmbDrag = builder.comment("Hold the right button with an item on the cursor and drag over slots to drop one item into each.")
                .define("rmbDrag", d.rmbDrag());
        lmbDragWithItem = builder.comment("Hold the left button with an item and drag over slots to pick up matching stacks (with shift: quick-move them).")
                .define("lmbDragWithItem", d.lmbDragWithItem());
        lmbDragWithoutItem = builder.comment("Hold shift and the left button with an empty cursor and drag over slots to quick-move each.")
                .define("lmbDragWithoutItem", d.lmbDragWithoutItem());
        wheel = builder.comment("Scroll over a slot to move items between inventories one at a time.")
                .define("wheel", d.wheel());
        wheelSearchOrder = StringChoice.define(builder.comment("Slot order searched for a stack to pull from: FIRST_TO_LAST or LAST_TO_FIRST."),
                "wheelSearchOrder", d.wheelSearchOrder());
        wheelScrollDirection = StringChoice.define(builder.comment("NORMAL: scroll down pushes items away. INVERTED: scroll up pushes. "
                        + "INVENTORY_POSITION_AWARE: scrolling towards the other inventory pushes. INVENTORY_POSITION_AWARE_INVERTED: the opposite."),
                "wheelScrollDirection", d.wheelScrollDirection());
        wheelItemScaling = StringChoice.define(builder.comment("PROPORTIONAL: the wheel amount decides how many items move. ALWAYS_ONE: one item per step."),
                "wheelItemScaling", d.wheelItemScaling());
        builder.pop();
    }

    public GestureSettings read() {
        return new GestureSettings(rmbDrag.get(), lmbDragWithItem.get(), lmbDragWithoutItem.get(), wheel.get(),
                wheelSearchOrder.get(), wheelScrollDirection.get(), wheelItemScaling.get());
    }
}
