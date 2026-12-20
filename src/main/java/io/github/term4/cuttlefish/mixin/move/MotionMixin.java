package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.move.Moving;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Jumping, walking and climbing. */
@Mixin(LivingEntity.class)
abstract class MotionMixin extends Entity {

    private MotionMixin(EntityType<?> type, Level level) { super(type, level); }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V"))
    private void cuttlefish$cut(LivingEntity self, double x, double y, double z, Operation<Void> original) {
        Moves moves = Moves.on(Rule.LEGACY_MOMENTUM, self);
        if (moves == null) {
            original.call(self, x, y, z);
        } else {
            Vec3 left = moves.cut();
            original.call(self, left.x, left.y, left.z);
        }
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$jump(CallbackInfo ci) {
        Moves moves = Moves.on(Rule.LEGACY_JUMP, this);
        if (moves == null) return;
        moves.jump(getBlockJumpFactor());
        ci.cancel();
    }

    @WrapOperation(method = "travelInAir", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/LivingEntity;getBlockPosBelowThatAffectsMyMovement()Lnet/minecraft/core/BlockPos;"))
    private BlockPos cuttlefish$floor(LivingEntity self, Operation<BlockPos> original) {
        Moves moves = Moves.on(Rule.LEGACY_FRICTION, self);
        return moves == null ? original.call(self) : moves.floor();
    }

    @Inject(method = "getFrictionInfluencedSpeed", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$groundSpeed(float slipperiness, CallbackInfoReturnable<Float> cir) {
        Moves moves = Moves.on(Rule.LEGACY_FRICTION, this);
        if (moves != null && onGround()) cir.setReturnValue(moves.groundSpeed(slipperiness));
    }

    @ModifyReturnValue(method = "onClimbable", at = @At("RETURN"))
    private boolean cuttlefish$trapdoor(boolean climbable) {
        return climbable && (Moves.on(Rule.LEGACY_CLIMBING, this) == null || !(getInBlockState().getBlock() instanceof TrapDoorBlock));
    }

    @Inject(method = "handleOnClimbable", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$climb(Vec3 motion, CallbackInfoReturnable<Vec3> cir) {
        Moves moves = Moves.on(Rule.LEGACY_CLIMBING, this);
        if (moves != null && ((LivingEntity) (Object) this).onClimbable()) cir.setReturnValue(moves.climb(motion));
    }

    @ModifyExpressionValue(method = "handleRelativeFrictionAndCalculateMovement", at = @At(value = "FIELD", target =
            "Lnet/minecraft/world/entity/LivingEntity;jumping:Z"))
    private boolean cuttlefish$climbByJumping(boolean jumping) { return jumping && Moves.on(Rule.LEGACY_CLIMBING, this) == null; }

    @ModifyReturnValue(method = "isPushable", at = @At("RETURN"))
    private boolean cuttlefish$pushable(boolean pushable) { return pushable && !(Rule.ENTITY_PUSH_OFF.on() && this instanceof Moving); }
}
