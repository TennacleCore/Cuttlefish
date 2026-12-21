package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Glint;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
//?} else {
/*import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
//? if >=26.3 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.DynamicGpuData;
//?} else if >=26.2 {
/*import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.DynamicUniforms;
*///?}

/** Each pass's tint, which the glint shader multiplies in. */
@Mixin(RenderType.class)
abstract class GlintColorMixin {

    //? if >=26.3 {
    @WrapOperation(method = "writeDynamicTransforms", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"))
    private GpuBufferSlice cuttlefish$tint(DynamicGpuData data, Matrix4f view, Matrix4f texture, Operation<GpuBufferSlice> original) {
        Vector4f color = Glint.color((RenderType) (Object) this);
        return color == null ? original.call(data, view, texture) : data.writeTransform(view, new Vector4f(color), new Vector3f(), texture);
    }
    //?} else if >=26.2 {
    /*@WrapOperation(method = "writeDynamicTransforms", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    private GpuBufferSlice cuttlefish$tint(DynamicUniforms data, Matrix4f view, Matrix4f texture, Operation<GpuBufferSlice> original) {
        Vector4f color = Glint.color((RenderType) (Object) this);
        return color == null ? original.call(data, view, texture) : data.writeTransform(view, new Vector4f(color), new Vector3f(), texture);
    }
    *///?} else {
    /*@ModifyArg(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"), index = 1)
    private Vector4fc cuttlefish$tint(Vector4fc white) {
        Vector4f color = Glint.color((RenderType) (Object) this);
        return color == null ? white : color;
    }
    *///?}
}
