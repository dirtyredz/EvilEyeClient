package io.github.dirtyredz.evileyeclient.inventory.equipment.menu;

/**
 * Which equipment-panel slots input may reach. Pure.
 *
 * <ul>
 *   <li>A slot is interactable only when it is on screen (inside the curio viewport, for curio slots), is a real
 *       server slot, and no modal editor covers the panel.</li>
 *   <li>Automatic searches (wheel moves, drag gathering) may use the inventory, hotbar and crafting grid only.
 *       Armour, offhand, cosmetic armour and curio slots take part only when the player targets them directly, so a
 *       gesture never fills a cosmetic slot or strips hidden equipment.</li>
 * </ul>
 */
public final class EquipmentInteractionPolicy {
    /** What a menu index holds, from the presentation's point of view. */
    public enum Kind { RESULT, CRAFTING, ARMOR, INVENTORY, OFFHAND, COSMETIC_ARMOR, CURIO, COSMETIC_CURIO, PLACEHOLDER }

    private EquipmentInteractionPolicy() {
    }

    public static boolean interactable(Kind kind, boolean onScreen, boolean modal) {
        return !modal && onScreen && kind != Kind.PLACEHOLDER;
    }

    public static boolean automaticTarget(Kind kind) {
        return kind == Kind.INVENTORY || kind == Kind.CRAFTING;
    }

    /** Gesture and vanilla quick-craft state must be dropped whenever slots move or the panel goes modal. */
    public static boolean resetsInput(boolean slotsMoved, boolean modalChanged) {
        return slotsMoved || modalChanged;
    }

    /** The fixed (non-curio) kind of a menu index; curio indices are classified by the description. */
    public static Kind fixedKind(int menuIndex) {
        if (menuIndex == 0) {
            return Kind.RESULT;
        }
        if (menuIndex < 5) {
            return Kind.CRAFTING;
        }
        if (menuIndex < 9) {
            return Kind.ARMOR;
        }
        if (menuIndex < 45) {
            return Kind.INVENTORY;
        }
        if (menuIndex == 45) {
            return Kind.OFFHAND;
        }
        if (menuIndex < 50) {
            return Kind.COSMETIC_ARMOR;
        }
        return Kind.PLACEHOLDER;
    }
}
