package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.look.CameraLook;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
abstract class CameraLookMixin {

    //? if >=26.1 {
    private static final String PLACES = "alignWithEntity";
    //?} else {
    /*private static final String PLACES = "setup";
    *///?}

    @Shadow private Level level;
    @Shadow private Entity entity;
    @Shadow private Vec3 position;
    @Shadow @Final private Vector3f forwards;
    @Shadow private boolean detached;

    @Shadow protected abstract void move(float forwards, float up, float right);

    @Inject(method = PLACES, at = @At("TAIL"))
    private void cuttlefish$behindEyes(CallbackInfo ci) {
        if (!detached && CameraLook.legacy() && !(entity instanceof LivingEntity living && living.isSleeping())) move(-0.1F, 0, 0);
    }

    @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$legacy(float distance, CallbackInfoReturnable<Float> cir) {
        if (CameraLook.legacy()) cir.setReturnValue(CameraLook.zoom(level, entity, position, forwards, distance));
    }
}
