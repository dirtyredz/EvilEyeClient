package io.github.dirtyredz.evileyeclient.placement;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.placement.mixin.MultiPlayerGameModeAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FastBreakingController {
    private final PlacementSequencePolicy sequence = new PlacementSequencePolicy();
    private BlockPos pending;

    public void observe(PlayerInteractEvent.LeftClickBlock event) {
        var game = Minecraft.getInstance();
        if (!PlacementInput.ready(game) || event.getEntity() != game.player || !PlacementInput.fastEnabled()
                || !game.player.getAbilities().instabuild || !game.options.keyAttack.isDown()) return;
        if (ClientConfig.placement().excluded(BuiltInRegistries.BLOCK.getKey(game.level.getBlockState(event.getPos()).getBlock()).toString())) {
            clear(); return;
        }
        pending = event.getPos().immutable();
    }

    public void tick(Minecraft game, boolean enabled) {
        if (!sequence.maintain(enabled, game.options.keyAttack.isDown(), true, game.player.getAbilities().instabuild)) {
            clear(); return;
        }
        if (pending != null) {
            if (!game.level.isEmptyBlock(pending)) { clear(); return; }
            sequence.confirmed(pending);
            pending = null;
        }
        if (!sequence.active()) return;
        game.gameRenderer.pick(1);
        if (game.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(sequence.target())) {
            ((MultiPlayerGameModeAccessor) game.gameMode).evileye_client$breakingDelay(0);
        } else clear();
    }

    public void clear() { sequence.clear(); pending = null; }
}
