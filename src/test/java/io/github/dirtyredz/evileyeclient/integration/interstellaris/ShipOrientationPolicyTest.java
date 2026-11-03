package io.github.dirtyredz.evileyeclient.integration.interstellaris;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ShipOrientationPolicyTest {
    @Test void sceneCameraHasNoOrientationButNormalCamerasKeepTilt(){
        assertTrue(ShipOrientationPolicy.skipCustomOrientation(null));
        assertFalse(ShipOrientationPolicy.skipCustomOrientation(new Object()));
    }
}
