package io.github.dirtyredz.evileyeclient.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlacementSequencePolicyTest {
    @Test void learnsEveryAxisAndChangesDirectionOnlyOnConfirmedNeighbors() {
        for (Direction direction : Direction.values()) {
            var policy = new PlacementSequencePolicy();
            policy.confirmed(BlockPos.ZERO);
            assertFalse(policy.active());
            policy.confirmed(BlockPos.ZERO.relative(direction));
            assertEquals(BlockPos.ZERO.relative(direction, 2), policy.target());
            policy.confirmed(BlockPos.ZERO.relative(direction).above());
            if (direction != Direction.DOWN) assertEquals(Direction.UP, policy.direction());
        }
    }

    @Test void gapsAndDuplicateActionsDoNotTrainASequence() {
        var policy = new PlacementSequencePolicy();
        policy.confirmed(BlockPos.ZERO);
        policy.confirmed(new BlockPos(2, 0, 0));
        assertFalse(policy.active());
        policy.confirmed(new BlockPos(2, 0, 0));
        assertFalse(policy.active());
    }

    @Test void releaseDisableChangedContextOrIneligibleSurvivalClearEverything() {
        for (int failed = 0; failed < 4; failed++) {
            var policy = new PlacementSequencePolicy();
            policy.confirmed(BlockPos.ZERO);
            policy.confirmed(BlockPos.ZERO.above());
            assertTrue(policy.maintain(true, true, true, true));
            assertFalse(policy.maintain(failed != 0, failed != 1, failed != 2, failed != 3));
            assertNull(policy.target());
            assertNull(policy.last());
            policy.confirmed(BlockPos.ZERO.above(2));
            assertFalse(policy.active());
        }
    }

    @Test void rejectedActionResetsRatherThanAdvancing() {
        var policy = new PlacementSequencePolicy();
        policy.confirmed(BlockPos.ZERO);
        policy.confirmed(BlockPos.ZERO.above());
        policy.clear();
        policy.confirmed(BlockPos.ZERO.above(2));
        assertFalse(policy.active());
    }
}
