package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.place.LegacyPlacement;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Heads, torches, signs and banners ask for themselves. */
@Mixin(StandingAndWallBlockItem.class)
abstract class StandingMixin {

    @WrapOperation(method = "getPlacementState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;isUnobstructed("
            + "Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Z"))
    private boolean cuttlefish$clear(LevelReader reader, BlockState state, BlockPos pos, CollisionContext context, Operation<Boolean> original) {
        return Rule.LEGACY_PLACEMENT.on() && reader instanceof Level level && level.isClientSide()
                ? LegacyPlacement.clear(level, state, pos) : original.call(reader, state, pos, context);
    }
}
