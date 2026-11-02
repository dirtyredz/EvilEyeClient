package io.github.dirtyredz.evileyeclient.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

/** Common-side, read-only world adapter; the target cell itself may be empty. */
public final class PlacementRay {
    private PlacementRay() {}

    public static boolean reaches(Entity viewer, double range, BlockPos target) {
        var eye = viewer.getEyePosition(0);
        var end = eye.add(viewer.getViewVector(0).scale(range));
        var entry = ReachAroundTarget.entry(eye, end, target);
        if (entry.isEmpty()) return false;
        var obstruction = viewer.level().clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, viewer));
        return obstruction.getType() == HitResult.Type.MISS || obstruction.getBlockPos().equals(target)
                || eye.distanceToSqr(obstruction.getLocation()) > eye.distanceToSqr(entry.get());
    }
}
