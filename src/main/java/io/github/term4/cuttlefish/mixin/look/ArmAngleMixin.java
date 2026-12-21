package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.ArmAngle;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class ArmAngleMixin {

    //? if >=26.4 {
    @Inject(method = "submitHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart"))
    //?} else {
    /*@Inject(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart"))
    *///?}
    private void cuttlefish$tilt(CallbackInfo ci, @Local(argsOnly = true) ModelPart arm) { ArmAngle.tilt(arm); }
}
