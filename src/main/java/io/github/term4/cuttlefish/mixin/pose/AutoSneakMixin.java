package io.github.term4.cuttlefish.mixin.pose;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class AutoSneakMixin {

    private static final String FITS = "Lnet/minecraft/client/player/LocalPlayer;canPlayerFitWithinBlocksAndEntitiesWhen(Lnet/minecraft/world/entity/Pose;)Z";

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", ordinal = 0, target = FITS))
    private boolean cuttlefish$crouches(boolean fits) { return fits || Rule.CRAWL_POSE_OFF.on(); }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", ordinal = 1, target = FITS))
    private boolean cuttlefish$stands(boolean fits) { return fits || Rule.AUTO_SNEAK_OFF.on(); }
}
