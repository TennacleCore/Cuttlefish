package io.github.term4.cuttlefish.mixin.move;

import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WebBlock.class)
abstract class WebMixin {

    // 1.8 is caught at the end of a move, by its own idea of touching
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$caughtAlready(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise, CallbackInfo ci) {
        if (Moves.on(Rule.LEGACY_COLLISION, entity) != null) ci.cancel();
    }
}
