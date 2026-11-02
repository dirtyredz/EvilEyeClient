package io.github.dirtyredz.evileyeclient.placement;

import io.github.dirtyredz.evileyeclient.GameTestFixtures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("evileye_client")
@PrefixGameTestTemplate(false)
public final class PlacementGameTests {
    @GameTest(template = "empty")
    public static void occupiedDestinationRejectsOrdinaryPlacement(GameTestHelper helper) {
        var player = GameTestFixtures.player(helper, "placement_rejected");
        var support = helper.absolutePos(new BlockPos(2, 1, 1));
        var target = support.above();
        helper.getLevel().setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
        helper.getLevel().setBlockAndUpdate(target, Blocks.STONE.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT, 8));
        var hit = new BlockHitResult(Vec3.atCenterOf(support).add(0, .5, 0), Direction.UP, support, false);
        var result = player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        GameTestFixtures.check(!result.consumesAction(), "Blocked placement must be rejected");
        GameTestFixtures.check(player.getMainHandItem().getCount() == 8, "Rejected action consumed items");
        GameTestFixtures.check(helper.getLevel().getBlockState(target).is(Blocks.STONE), "Rejected action changed target");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rayStopsAtAnInterveningBlock(GameTestHelper helper) {
        var player = GameTestFixtures.player(helper, "placement_ray");
        var origin = helper.absolutePos(new BlockPos(0, 1, 0));
        player.moveTo(origin.getX() + .5, origin.getY(), origin.getZ() + .5, 0, 0);
        player.xo = player.getX(); player.yo = player.getY(); player.zo = player.getZ();
        player.xRotO = 0; player.yRotO = 0;
        var target = origin.offset(0, 1, 3);
        GameTestFixtures.check(PlacementRay.reaches(player, 4.5, target), "Empty target should be reachable");
        helper.getLevel().setBlockAndUpdate(origin.offset(0, 1, 1), Blocks.STONE.defaultBlockState());
        GameTestFixtures.check(!PlacementRay.reaches(player, 4.5, target), "Ray crossed intervening stone");
        helper.succeed();
    }
}
