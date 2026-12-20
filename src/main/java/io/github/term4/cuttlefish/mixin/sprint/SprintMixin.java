package io.github.term4.cuttlefish.mixin.sprint;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class SprintMixin {

    @Shadow public ClientInput input;

    @ModifyReturnValue(method = "canStartSprinting", at = @At("RETURN"))
    private boolean cuttlefish$start(boolean can) {
        return can && !cuttlefish$refused();
    }

    @ModifyReturnValue(method = "shouldStopRunSprinting", at = @At("RETURN"))
    private boolean cuttlefish$stop(boolean stop) {
        return stop && !Rule.LEGACY_SPRINT.on() || cuttlefish$refused();
    }

    @ModifyReturnValue(method = "shouldStopSwimSprinting", at = @At("RETURN"))
    private boolean cuttlefish$stopSwim(boolean stop) {
        return stop && !Rule.LEGACY_SPRINT.on() || Rule.SPRINT_OFF.on();
    }

    // 1.8 sneaking is the key, in the air and flying too, not the crouch pose
    @Unique
    private boolean cuttlefish$refused() {
        LocalPlayer self = (LocalPlayer) (Object) this;
        return Rule.SPRINT_OFF.on()
                || Rule.SPRINT_SNEAK.on() && input.keyPresses.shift()
                || Rule.SPRINT_ITEM_USE.on() && self.isUsingItem() && !self.isPassenger();
    }
}
