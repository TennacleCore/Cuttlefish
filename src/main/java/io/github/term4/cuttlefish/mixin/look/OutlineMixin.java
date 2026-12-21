package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.look.Outline;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelRenderer.class)
abstract class OutlineMixin {

    //? if >=26.2 {
    @ModifyExpressionValue(method = "submitHitOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;shape()Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    //?} else {
    /*@ModifyExpressionValue(method = "renderHitOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/BlockOutlineRenderState;shape()Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    *///?}
    private VoxelShape cuttlefish$box(VoxelShape shape) { return Outline.shape(shape); }

    // 7 is the high contrast outline's
    //? if >=26.2 {
    @ModifyVariable(method = "submitHitOutline", at = @At("HEAD"), argsOnly = true)
    //?} else {
    /*@ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
    *///?}
    private float cuttlefish$width(float width) { return Outline.legacy() && width != 7 ? 2 : width; }
}
