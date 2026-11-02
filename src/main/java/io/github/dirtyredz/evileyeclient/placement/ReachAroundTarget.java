package io.github.dirtyredz.evileyeclient.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;

/** Geometry shared by the world adapter and boundary tests. */
public final class ReachAroundTarget {
    private ReachAroundTarget() {}

    public static boolean eligible(boolean miss, float pitch, boolean support) {
        return miss && pitch >= 45.0F && support;
    }

    public static Optional<Vec3> entry(Vec3 eye, Vec3 end, BlockPos cell) {
        AABB bounds = new AABB(cell);
        // Match vanilla voxel traversal's endpoint tolerance: a ray ending on a cell face enters it.
        return bounds.contains(eye) ? Optional.of(eye) : bounds.clip(eye, end.add(end.subtract(eye).scale(1.0E-7)));
    }

    public static Vec3 facePoint(BlockPos support, Direction facing, double minY, double maxY, double feetY) {
        double height = Double.isFinite(minY) && Double.isFinite(maxY)
                ? minY + (maxY - minY) * .75
                : Math.abs(2 * (feetY - Math.floor(feetY)) - 1);
        return new Vec3(support.getX() + .5 + facing.getStepX() * .5,
                support.getY() + height, support.getZ() + .5 + facing.getStepZ() * .5);
    }

    public static Vec3 repeatPoint(BlockPos support, Vec3 original) {
        return new Vec3(support.getX() + original.x - Math.floor(original.x),
                support.getY() + original.y - Math.floor(original.y),
                support.getZ() + original.z - Math.floor(original.z));
    }
}
