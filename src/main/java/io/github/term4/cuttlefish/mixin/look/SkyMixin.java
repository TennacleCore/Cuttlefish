package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.Sky;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import net.minecraft.client.renderer.state.level.SkyRenderState;
//?} else {
/*import net.minecraft.client.renderer.state.SkyRenderState;
*///?}
//? if >=26.4 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
//? if >=26.3 <26.4 {
/*import com.mojang.renderpearl.api.commands.RenderPass;
*///?}
//? if <26.3 {
/*import net.minecraft.util.ARGB;
*///?}
//? if <26.2 {
/*import org.joml.Vector4fc;
*///?} else if <26.4 {
/*import org.joml.Vector4f;
*///?}

@Mixin(SkyRenderer.class)
abstract class SkyMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void cuttlefish$horizon(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (state.skybox != DimensionType.Skybox.OVERWORLD) return;
        // 26.4 dropped the horizon; it stays 63, or the floor of a flat world
        double horizon = ((FlatAccessor) level.getLevelData()).cuttlefish$flat() ? level.getMinY() : 63;
        double depth = Minecraft.getInstance().player.getEyePosition(partialTicks).y - horizon;
        //? if >=26.4 {
        boolean below = depth < 0 && !Minecraft.getInstance().player.isUnderWater();
        //?} else {
        /*boolean below = state.shouldRenderDarkDisc;
        if (Sky.legacy()) state.shouldRenderDarkDisc = true;
        *///?}
        //? if >=26.3 {
        Sky.extract(depth, below, state.skyColor.x(), state.skyColor.y(), state.skyColor.z());
        //?} else {
        /*Sky.extract(depth, below, ARGB.redFloat(state.skyColor), ARGB.greenFloat(state.skyColor), ARGB.blueFloat(state.skyColor));
        *///?}
    }

    //? if >=26.4 {
    @Shadow @Final private GpuBuffer topSkyBuffer;

    // 26.4 has no dark disc of its own: the sky disc turned over is one
    @Inject(method = "render", at = @At("TAIL"))
    private void cuttlefish$void(SkyRenderState state, RenderPass pass, Vector4f fog, CallbackInfo ci) {
        if (state.skybox != DimensionType.Skybox.OVERWORLD || !Sky.legacy()) return;
        if (Sky.below()) cuttlefish$disc(pass, 12, new Vector4f(0, 0, 0, 1));
        cuttlefish$disc(pass, Sky.lift(), Sky.color());
    }

    @Unique
    private void cuttlefish$disc(RenderPass pass, float lift, Vector4f color) {
        Matrix4f view = RenderSystem.getModelViewMatrixCopy().translate(0, lift, 0).rotateZ((float) Math.PI);
        pass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.SKY_DISC)), pass.activeSubpass()));
        pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(view, color));
        pass.setVertexBuffer(0, topSkyBuffer.slice());
        pass.draw(10, 1, 0, 0);
    }
    //?}

    // once as vanilla's black disc when under the horizon, then again as the blue one
    //? if >=26.3 <26.4 {
    /*@WrapMethod(method = "renderDarkDisc")
    private void cuttlefish$void(RenderPass pass, Operation<Void> original) {
        if (!Sky.legacy()) {
            original.call(pass);
            return;
        }
        if (Sky.below()) original.call(pass);
        Sky.blue = true;
        try {
            original.call(pass);
        } finally {
            Sky.blue = false;
        }
    }
    *///?}
    //? if <26.3 {
    /*@WrapMethod(method = "renderDarkDisc")
    private void cuttlefish$void(Operation<Void> original) {
        if (!Sky.legacy()) {
            original.call();
            return;
        }
        if (Sky.below()) original.call();
        Sky.blue = true;
        try {
            original.call();
        } finally {
            Sky.blue = false;
        }
    }
    *///?}

    //? if <26.4 {
    /*@ModifyArg(method = "renderDarkDisc", index = 1, at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4fStack;translate(FFF)Lorg/joml/Matrix4f;"))
    private float cuttlefish$lift(float lift) { return Sky.blue ? Sky.lift() : lift; }
    *///?}

    //? if >=26.3 <26.4 {
    /*@ModifyArg(method = "renderDarkDisc", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"))
    private Vector4f cuttlefish$blue(Vector4f black) { return Sky.blue ? Sky.color() : black; }
    *///?}
    //? if >=26.2 <26.3 {
    /*@ModifyArg(method = "renderDarkDisc", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Vector4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    private Vector4f cuttlefish$blue(Vector4f black) { return Sky.blue ? Sky.color() : black; }
    *///?}
    //? if <26.2 {
    /*@ModifyArg(method = "renderDarkDisc", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"))
    private Vector4fc cuttlefish$blue(Vector4fc black) { return Sky.blue ? Sky.color() : black; }
    *///?}
}
