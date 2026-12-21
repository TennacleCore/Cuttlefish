package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
abstract class MinimalBobMixin {

    // the hand's bob is a separate call
    //? if >=26.2 {
    @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private boolean cuttlefish$world(GameRenderer self, net.minecraft.client.renderer.state.level.CameraRenderState camera, com.mojang.blaze3d.vertex.PoseStack pose) {
        return !Setting.MINIMAL_BOB.on();
    }
    //?} else {
    /*@WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"))
    private boolean cuttlefish$world(GameRenderer self, com.mojang.blaze3d.vertex.PoseStack pose, float partialTicks) {
        return !Setting.MINIMAL_BOB.on();
    }
    *///?}
}
