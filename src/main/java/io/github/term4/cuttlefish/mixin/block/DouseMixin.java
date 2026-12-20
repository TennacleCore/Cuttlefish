package io.github.term4.cuttlefish.mixin.block;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BaseFireBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.8 cannot aim at fire: a creative hit puts out the one on the face it hits, and leaves the block. */
@Mixin(MultiPlayerGameMode.class)
abstract class DouseMixin {

    @Shadow @Final private Minecraft minecraft;
    @Unique private Direction cuttlefish$face;

    @Inject(method = {"startDestroyBlock", "continueDestroyBlock"}, at = @At("HEAD"))
    private void cuttlefish$face(BlockPos pos, Direction face, CallbackInfoReturnable<Boolean> cir) { cuttlefish$face = face; }

    @WrapMethod(method = "destroyBlock")
    private boolean cuttlefish$douse(BlockPos pos, Operation<Boolean> original) {
        if (!Rule.LEGACY_BLOCKS.on() || cuttlefish$face == null || !minecraft.player.getAbilities().instabuild) return original.call(pos);
        BlockPos at = pos.relative(cuttlefish$face);
        if (!(minecraft.level.getBlockState(at).getBlock() instanceof BaseFireBlock)) return original.call(pos);
        minecraft.level.removeBlock(at, false);
        return false;
    }
}
