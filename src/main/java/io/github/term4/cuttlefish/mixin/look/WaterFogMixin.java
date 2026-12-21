package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.term4.cuttlefish.look.Water;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import org.joml.Vector3f;
import org.joml.Vector3fc;
//?} else {
/*import net.minecraft.util.ARGB;
*///?}

@Mixin(WaterFogEnvironment.class)
abstract class WaterFogMixin {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private void cuttlefish$dense(CallbackInfo ci, @Local(argsOnly = true) FogData fog, @Local(argsOnly = true) Camera camera) {
        if (!Water.legacy() || !(camera.entity() instanceof LivingEntity viewer)) return;
        fog.environmentalStart = 0;
        fog.environmentalEnd = Water.end(viewer);
        fog.skyEnd = fog.environmentalEnd;
        fog.cloudEnd = fog.environmentalEnd;
    }

    //? if >=26.3 {
    @ModifyReturnValue(method = "getBaseColor", at = @At("RETURN"))
    private Vector3fc cuttlefish$color(Vector3fc color, @Local(argsOnly = true) Camera camera) {
        if (!Water.legacy() || !(camera.entity() instanceof LivingEntity viewer)) return color;
        float[] old = Water.color(viewer);
        return new Vector3f(old[0], old[1], old[2]);
    }
    //?} else {
    /*@ModifyReturnValue(method = "getBaseColor", at = @At("RETURN"))
    private int cuttlefish$color(int color, @Local(argsOnly = true) Camera camera) {
        if (!Water.legacy() || !(camera.entity() instanceof LivingEntity viewer)) return color;
        float[] old = Water.color(viewer);
        return ARGB.colorFromFloat(1, old[0], old[1], old[2]);
    }
    *///?}
}
