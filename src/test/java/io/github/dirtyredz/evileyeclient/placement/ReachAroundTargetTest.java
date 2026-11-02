package io.github.dirtyredz.evileyeclient.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReachAroundTargetTest {
    @Test void pitchAndSupportBoundaries() {
        assertFalse(ReachAroundTarget.eligible(true, 44.999F, true));
        assertTrue(ReachAroundTarget.eligible(true, 45, true));
        assertFalse(ReachAroundTarget.eligible(false, 90, true));
        assertFalse(ReachAroundTarget.eligible(true, 90, false));
    }

    @Test void rayMustEnterCellWithinRangeIncludingNegativeCoordinates() {
        var cell = new BlockPos(-2, 0, -1);
        var eye = new Vec3(-.5, .5, -.5);
        assertTrue(ReachAroundTarget.entry(eye, new Vec3(-.99, .5, -.5), cell).isEmpty());
        assertTrue(ReachAroundTarget.entry(eye, new Vec3(-1.01, .5, -.5), cell).isPresent());
        assertTrue(ReachAroundTarget.entry(eye, new Vec3(-1, .5, -.5), cell).isPresent());
        assertTrue(ReachAroundTarget.entry(eye, new Vec3(-3, 1.01, -.5), cell).isPresent());
        assertTrue(ReachAroundTarget.entry(new Vec3(-.5, 1.001, -.5), new Vec3(-3, 1.001, -.5), cell).isEmpty());
    }

    @Test void faceHeightUsesCollisionShapeAndFractionUsesFloor() {
        assertEquals(new Vec3(-1, .375, -.5), ReachAroundTarget.facePoint(new BlockPos(-2, 0, -1), Direction.EAST, 0, .5, 0));
        assertEquals(.5, ReachAroundTarget.facePoint(BlockPos.ZERO, Direction.NORTH, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -.25).y);
        assertEquals(new Vec3(2.8, 3.7, 4.6), ReachAroundTarget.repeatPoint(new BlockPos(2, 3, 4), new Vec3(-.2, -.3, -.4)));
    }
}
