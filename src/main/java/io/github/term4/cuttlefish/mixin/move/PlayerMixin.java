package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerMixin {

    @Inject(method = "maybeBackOffFromEdge", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$holdEdge(Vec3 motion, MoverType mover, CallbackInfoReturnable<Vec3> cir) {
        Moves moves = Moves.on(Rule.SNEAK_EDGE, this);
        if (moves != null && (mover == MoverType.SELF || mover == MoverType.PLAYER)) cir.setReturnValue(moves.holdEdge(motion));
    }

    @ModifyReturnValue(method = "getFlyingSpeed", at = @At("RETURN"))
    private float cuttlefish$airSpeed(float speed) {
        Moves moves = Moves.on(Rule.LEGACY_FRICTION, this);
        return moves == null || ((Player) (Object) this).getAbilities().flying ? speed : moves.airSpeed();
    }

    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$swim(CallbackInfo ci) {
        if (Moves.on(Rule.LEGACY_FLUIDS, this) == null) return;
        ((Player) (Object) this).setSwimming(false);
        ci.cancel();
    }

    @ModifyReturnValue(method = "isPushedByFluid", at = @At("RETURN"))
    private boolean cuttlefish$current(boolean pushed) { return pushed && Moves.on(Rule.LEGACY_FLUIDS, this) == null; }
}
