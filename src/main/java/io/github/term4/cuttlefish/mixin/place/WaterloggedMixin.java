package io.github.term4.cuttlefish.mixin.place;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
abstract class WaterloggedMixin {

    @ModifyReturnValue(method = "getPlacementState", at = @At("RETURN"))
    private BlockState cuttlefish$dry(BlockState state, BlockPlaceContext place) {
        if (state == null || !Rule.WATERLOGGING_OFF.on() || !place.getLevel().isClientSide()) return state;
        return state.getValueOrElse(BlockStateProperties.WATERLOGGED, false) ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
    }
}
