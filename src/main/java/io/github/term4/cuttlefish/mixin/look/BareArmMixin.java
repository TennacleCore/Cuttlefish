package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.ArmAngle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else {
/*import net.minecraft.client.renderer.ItemInHandRenderer;

@Mixin(ItemInHandRenderer.class)
*///?}
abstract class BareArmMixin {

    //? if >=26.4 {
    @Inject(method = "submitPlayerArm", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "renderPlayerArm", at = @At("HEAD"))
    *///?}
    private void cuttlefish$start(CallbackInfo ci) { ArmAngle.bareArm(true); }

    //? if >=26.4 {
    @Inject(method = "submitPlayerArm", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "renderPlayerArm", at = @At("RETURN"))
    *///?}
    private void cuttlefish$end(CallbackInfo ci) { ArmAngle.bareArm(false); }
}
