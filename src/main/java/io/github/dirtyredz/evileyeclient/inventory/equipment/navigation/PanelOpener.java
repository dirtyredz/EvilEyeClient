package io.github.dirtyredz.evileyeclient.inventory.equipment.navigation;

/**
 * What {@link EquipmentEntry} needs to open the equipment panel, owned here so {@code navigation/} imports no
 * integration code: whether the server-side menu contract is present and the request that asks for the menu. The
 * integration bridge registers the implementation through {@link EquipmentPanel#useOpener}; until then ({@link #NONE})
 * the panel is unavailable and callers keep their own screen.
 */
public interface PanelOpener {
    /** The panel is unavailable: nothing to open. */
    PanelOpener NONE = new PanelOpener() {
        @Override
        public boolean available() {
            return false;
        }

        @Override
        public boolean request() {
            return false;
        }
    };

    /** True when the whole menu contract with the server side is present. */
    boolean available();

    /** Asks for the panel menu; true when the request went out. */
    boolean request();
}
