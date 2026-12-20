package io.github.term4.cuttlefish.mixin.hook;

import io.github.term4.cuttlefish.hook.Flight;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import net.minecraft.world.entity.PositionPath;
//?} else {
/*import net.minecraft.world.phys.Vec3;

import java.util.Optional;
*///?}

@Mixin(Entity.class)
abstract class HookMoveMixin {

    //? if >=26.3 {
    @Inject(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$moveTo(PositionPath path, float yaw, float pitch, boolean turns, CallbackInfo ci) {
        if (path != null && this instanceof Flight hook && hook.cuttlefish$moveTo(path.endPosition())) ci.cancel();
    }
    //?} else {
    /*@Inject(method = "moveOrInterpolateTo(Ljava/util/Optional;Ljava/util/Optional;Ljava/util/Optional;)V", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$moveTo(Optional<Vec3> position, Optional<Float> yaw, Optional<Float> pitch, CallbackInfo ci) {
        if (position.isPresent() && this instanceof Flight hook && hook.cuttlefish$moveTo(position.get())) ci.cancel();
    }
    *///?}
}
