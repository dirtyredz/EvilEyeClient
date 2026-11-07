package io.github.dirtyredz.evileyeclient.inventory.recipefill;

/**
 * One pending recipe fill at a time, bound to the menu and connection it was sent from. Pure: identities are opaque
 * objects and time is passed in, so it is unit-tested directly. A pending fill blocks another click (it never falls
 * back to a second transfer path); it ends with the server's status, a menu or connection change, or a timeout in case
 * the status never arrives. The last refusal is kept for the viewer's tooltip until the next attempt.
 */
public final class RecipeFillRequestState {
    /** How long a request waits for its status before the button frees up again. */
    public static final long TIMEOUT_NANOS = 2_000_000_000L;
    public static final String FILLED = "filled";

    private Object menu;
    private Object connection;
    private long sentAt;
    private boolean pending;
    private String refusal;
    private Object refusalMenu;

    /** True while a request from {@code menu} on {@code connection} still waits for its status. */
    public boolean pending(Object menu, Object connection, long now) {
        if (pending && (menu != this.menu || connection != this.connection || now - sentAt > TIMEOUT_NANOS)) {
            pending = false;
        }
        return pending;
    }

    /** Starts a request; false (nothing changes) when one is already pending for this menu. */
    public boolean begin(Object menu, Object connection, long now) {
        if (pending(menu, connection, now)) return false;
        this.menu = menu;
        this.connection = connection;
        this.sentAt = now;
        this.pending = true;
        this.refusal = null;
        this.refusalMenu = null;
        return true;
    }

    /** The request could not be sent after all. */
    public void cancel() {
        pending = false;
    }

    /** The server's status for the pending request; anything but {@link #FILLED} is kept as the refusal. */
    public void resolve(String status) {
        Object from = menu;
        pending = false;
        refusal = FILLED.equals(status) ? null : status;
        refusalMenu = refusal == null ? null : from;
    }

    /** The last refusal for {@code menu}, or null; a refusal from another menu is not shown. */
    public String refusal(Object menu) {
        return menu != null && menu == refusalMenu ? refusal : null;
    }
}
