package io.github.term4.cuttlefish.mixin.pose;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.move.Moving;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PoseMixin {

    @Shadow private Pose getDesiredPose() { throw new AssertionError(); }

    @ModifyReturnValue(method = "getDesiredPose", at = @At("RETURN"))
    private Pose cuttlefish$upright(Pose pose) {
        if (pose == Pose.SWIMMING && cuttlefish$on(Rule.SWIM_POSE_OFF) || pose == Pose.FALL_FLYING && cuttlefish$on(Rule.GLIDE_POSE_OFF)) {
            Player self = (Player) (Object) this;
            return self.isShiftKeyDown() && !self.getAbilities().flying ? Pose.CROUCHING : Pose.STANDING;
        }
        return pose;
    }

    // ordinal 0 asks whether there is room even for crawling
    @ModifyExpressionValue(method = "updatePlayerPose", at = @At(value = "INVOKE", ordinal = 0, target =
            "Lnet/minecraft/world/entity/player/Player;canPlayerFitWithinBlocksAndEntitiesWhen(Lnet/minecraft/world/entity/Pose;)Z"))
    private boolean cuttlefish$anyRoom(boolean fits) { return fits || cuttlefish$on(Rule.CRAWL_POSE_OFF); }

    @ModifyArg(method = "updatePlayerPose", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/player/Player;setPose(Lnet/minecraft/world/entity/Pose;)V"))
    private Pose cuttlefish$keep(Pose pose) {
        if (pose == Pose.SWIMMING && cuttlefish$on(Rule.CRAWL_POSE_OFF) || pose == Pose.CROUCHING && cuttlefish$on(Rule.AUTO_SNEAK_OFF)) return getDesiredPose();
        return pose;
    }

    @Inject(method = "tryToStartFallFlying", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$glide(CallbackInfoReturnable<Boolean> cir) {
        if (cuttlefish$on(Rule.GLIDE_OFF)) cir.setReturnValue(false);
    }

    private boolean cuttlefish$on(Rule rule) { return rule.on() && this instanceof Moving; }
}
