package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class SwingSpeedMixin {

    //? if >=26.3 {
    @ModifyReturnValue(method = "getModifiedSwingDuration", at = @At("RETURN"))
    //?} else {
    /*@ModifyReturnValue(method = "getCurrentSwingDuration", at = @At("RETURN"))
    *///?}
    private int cuttlefish$speed(int ticks) {
        if (!((Object) this instanceof LocalPlayer)) return ticks;
        return Math.max(1, (int) Math.round(ticks / Setting.SWING_SPEED.number()));
    }
}
