package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.move.Moving;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** From the keys to what the player wants, and what it tells the server. */
@Mixin(LocalPlayer.class)
abstract class ControlMixin implements Moving {

    @Unique private final Moves cuttlefish$moves = new Moves((LocalPlayer) (Object) this);

    @Override public Moves cuttlefish$moves() { return cuttlefish$moves; }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void cuttlefish$start(CallbackInfo ci) {
        if (Rule.LEGACY_SPRINT.on()) cuttlefish$moves.ageSprint();
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void cuttlefish$end(CallbackInfo ci) { cuttlefish$moves.ageAirSpeed(); }

    @Inject(method = "modifyInput", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$input(Vec2 input, CallbackInfoReturnable<Vec2> cir) {
        if (Rule.LEGACY_INPUT.on()) cir.setReturnValue(cuttlefish$moves.input());
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z"))
    private boolean cuttlefish$sprint(LocalPlayer self, Operation<Boolean> original) {
        if (!Rule.LEGACY_SPRINT.on()) return original.call(self);
        cuttlefish$moves.sprint();
        return false;
    }

    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$unstick(double x, double z, CallbackInfo ci) {
        if (!Rule.LEGACY_COLLISION.on()) return;
        cuttlefish$moves.unstick(x, z);
        ci.cancel();
    }

    // newer versions hop when flight starts on the ground
    @WrapWithCondition(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;jumpFromGround()V"))
    private boolean cuttlefish$hopIntoFlight(LocalPlayer self) { return !Rule.LEGACY_FLIGHT.on(); }

    @WrapWithCondition(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;goDownInWater()V"))
    private boolean cuttlefish$sink(LocalPlayer self) { return !Rule.LEGACY_FLUIDS.on(); }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;square(D)D"))
    private double cuttlefish$distance(double squared) {
        double distance = Rule.LEGACY_MOVE_PACKETS.get("distance");
        return Rule.LEGACY_MOVE_PACKETS.on() ? distance * distance : squared;
    }

    // 1.8 counts up after it sends, not before
    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "CONSTANT", args = "intValue=20"))
    private int cuttlefish$reminder(int ticks) { return Rule.LEGACY_MOVE_PACKETS.on() ? ticks + 1 : ticks; }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target =
            "Lnet/minecraft/client/player/LocalPlayer;lastOnGround:Z"))
    private boolean cuttlefish$everyTick(boolean last) {
        return Rule.LEGACY_MOVE_PACKETS.on() ? !((LocalPlayer) (Object) this).onGround() : last;
    }
}
