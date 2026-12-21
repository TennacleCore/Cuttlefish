package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.Grass;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
//? if >=26.2 {
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
//?} else {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
*///?}

@Mixin(ModelBlockRenderer.class)
abstract class FastGrassMixin {

    //? if >=26.2 {
    @WrapOperation(method = {"tesselateAmbientOcclusion", "tesselateFlat"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModelPart;getQuads(Lnet/minecraft/core/Direction;)Ljava/util/List;"))
    private List<BakedQuad> cuttlefish$sides(BlockStateModelPart part, Direction direction, Operation<List<BakedQuad>> original, @Local(argsOnly = true) BlockState state) {
        List<BakedQuad> quads = original.call(part, direction);
        return direction == null ? quads : Grass.sides(quads, state, direction, quad -> quad.materialInfo().isTinted());
    }
    //?} else {
    /*@WrapOperation(method = {"tesselateWithAO", "tesselateWithoutAO"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/BlockModelPart;getQuads(Lnet/minecraft/core/Direction;)Ljava/util/List;"))
    private List<BakedQuad> cuttlefish$sides(BlockModelPart part, Direction direction, Operation<List<BakedQuad>> original, @Local(argsOnly = true) BlockState state) {
        List<BakedQuad> quads = original.call(part, direction);
        return direction == null ? quads : Grass.sides(quads, state, direction, BakedQuad::isTinted);
    }
    *///?}
}
