package io.github.term4.cuttlefish.mixin.block;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.block.LegacyMining;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.class)
abstract class HardnessMixin {

    @ModifyExpressionValue(method = "getDestroyProgress", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float cuttlefish$hardness(float hardness, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) Player player) {
        return Rule.LEGACY_MINING.on() && player instanceof LocalPlayer ? LegacyMining.hardness(state, hardness) : hardness;
    }
}
