package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class CollisionMixin {

    @Shadow public boolean noPhysics;

    @WrapOperation(method = "move", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 cuttlefish$collide(Entity self, Vec3 motion, Operation<Vec3> original) {
        Moves moves = Moves.on(Rule.LEGACY_COLLISION, self);
        return moves == null ? original.call(self, motion) : moves.collide(motion);
    }

    // newer versions skip a step too small to matter
    @ModifyExpressionValue(method = "move", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/phys/Vec3;lengthSqr()D"))
    private double cuttlefish$anyStep(double length) {
        return Moves.on(Rule.LEGACY_COLLISION, this) == null ? length : Math.max(length, 1.0E-6);
    }

    @WrapOperation(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setPos(Lnet/minecraft/world/phys/Vec3;)V"))
    private void cuttlefish$settle(Entity self, Vec3 position, Operation<Void> original) {
        Moves moves = Moves.on(Rule.LEGACY_COLLISION, self);
        if (moves == null) original.call(self, position);
        else moves.settle();
    }

    @WrapOperation(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;equal(DD)Z"))
    private boolean cuttlefish$hit(double wanted, double went, Operation<Boolean> original) {
        return Moves.on(Rule.LEGACY_COLLISION, this) == null ? original.call(wanted, went) : wanted == went;
    }

    @Inject(method = "move", at = @At("TAIL"))
    private void cuttlefish$web(MoverType mover, Vec3 motion, CallbackInfo ci) {
        Moves moves = Moves.on(Rule.LEGACY_COLLISION, this);
        if (moves != null && !noPhysics) moves.web();
    }

    @Inject(method = "moveRelative", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$push(float speed, Vec3 input, CallbackInfo ci) {
        Moves moves = Moves.on(Rule.LEGACY_FRICTION, this);
        if (moves == null) return;
        moves.push(speed, input);
        ci.cancel();
    }
}
