package io.github.dirtyredz.evileyeclient.integration.interstellaris;
/** Scene cameras have no entity; a real camera retains upstream ship tilt. */
public final class ShipOrientationPolicy {
    private ShipOrientationPolicy() {}
    public static boolean skipCustomOrientation(Object entity) { return entity == null; }
}
