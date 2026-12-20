package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
abstract class CapeStateMixin {

    //? if >=26.4 {
    @WrapOperation(method = "extractCapeState", at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(FFF)F", ordinal = 1))
    //?} else {
    /*@WrapOperation(method = "extractCapeState", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 1))
    *///?}
    private float cuttlefish$lean(float lean, float min, float max, Operation<Float> original) {
        return Setting.CAPE.value().equals("1.8") ? Math.max(lean, min) : original.call(lean, min, max);
    }

    //? if >=26.4 {
    @WrapOperation(method = "extractCapeState", at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(FFF)F", ordinal = 2))
    //?} else {
    /*@WrapOperation(method = "extractCapeState", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 2))
    *///?}
    private float cuttlefish$sideways(float lean, float min, float max, Operation<Float> original) {
        return Setting.CAPE.value().equals("1.8") ? lean : original.call(lean, min, max);
    }
}
