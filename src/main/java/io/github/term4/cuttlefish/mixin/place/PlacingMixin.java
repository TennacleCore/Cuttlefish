package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.place.LegacyPlacement;
import io.github.term4.cuttlefish.place.Placing;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
abstract class PlacingMixin implements Placing {

    @Shadow protected abstract BlockState getPlacementState(BlockPlaceContext context);

    @Override
    public BlockState cuttlefish$placementState(BlockPlaceContext context) { return getPlacementState(context); }

    @WrapOperation(method = "canPlace", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isUnobstructed("
            + "Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Z"))
    private boolean cuttlefish$clear(Level level, BlockState state, BlockPos pos, CollisionContext context, Operation<Boolean> original) {
        return Rule.LEGACY_PLACEMENT.on() && level.isClientSide() ? LegacyPlacement.clear(level, state, pos) : original.call(level, state, pos, context);
    }
}
