package io.github.term4.cuttlefish.mixin.move;

import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlimeBlock.class)
abstract class SlimeMixin {

    // 1.8 slows while landing, before gravity pulls again
    @Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$slowedAlready(Level level, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
        if (Moves.on(Rule.LEGACY_SLIME, entity) != null) ci.cancel();
    }
}
