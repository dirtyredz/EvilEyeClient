package io.github.dirtyredz.evileyeclient.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** A sequence is learned from two confirmed neighboring edits, not from held input alone. */
public final class PlacementSequencePolicy {
    private BlockPos last;
    private Direction direction;

    public void confirmed(BlockPos position) {
        Direction next = null;
        if (last != null && last.distManhattan(position) == 1) {
            for (Direction candidate : Direction.values()) {
                if (last.relative(candidate).equals(position)) next = candidate;
            }
        }
        last = position.immutable();
        direction = next;
    }

    public boolean maintain(boolean enabled, boolean held, boolean sameContext, boolean eligible) {
        boolean keep = enabled && held && sameContext && eligible;
        if (!keep) clear();
        return keep;
    }

    public boolean active() { return direction != null; }
    public BlockPos last() { return last; }
    public Direction direction() { return direction; }
    public BlockPos target() { return active() ? last.relative(direction) : null; }
    public void clear() { last = null; direction = null; }
}
