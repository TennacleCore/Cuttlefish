package io.github.term4.cuttlefish.mixin.hud;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.rule.Rule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** VanillaHUD draws the stat bars itself, behind its own copies of the game-mode checks. */
@Pseudo
@Mixin(targets = "org.polyfrost.vanillahud.hud.ElementsKt")
abstract class VanillaHudBarsMixin {

    @ModifyExpressionValue(method = "statusBarsShown", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"))
    private static boolean cuttlefish$stats(boolean shown) { return shown && !Rule.HUD_BARS_OFF.on(); }

    @ModifyExpressionValue(method = "experienceShown", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;hasExperience()Z"))
    private static boolean cuttlefish$experience(boolean shown) { return shown && !Rule.HUD_BARS_OFF.on(); }
}
