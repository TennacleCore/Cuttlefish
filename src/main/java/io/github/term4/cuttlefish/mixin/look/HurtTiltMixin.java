package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class HurtTiltMixin {

    @Inject(method = "getHurtDir", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$oneWay(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof LocalPlayer && Setting.HURT_TILT.value().equals("1.8")) cir.setReturnValue(0.0F);
    }
}
