package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.look.Rotations;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;

@Mixin(BlockStateModelSet.class)
//?} else {
/*import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.resources.model.WeightedVariants;

@Mixin(BlockModelShaper.class)
*///?}
abstract class RotationsMixin {

    //? if >=26.2 {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    //?} else {
    /*@ModifyReturnValue(method = "getBlockModel", at = @At("RETURN"))
    *///?}
    private BlockStateModel cuttlefish$unturned(BlockStateModel model, BlockState state) {
        if (!(model instanceof WeightedVariants variants) || Rotations.turns(state)) return model;
        return ((WeightedVariantsAccessor) variants).cuttlefish$list().unwrap().getFirst().value();
    }
}
