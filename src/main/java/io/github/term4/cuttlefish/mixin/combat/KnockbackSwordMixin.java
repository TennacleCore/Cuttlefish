package io.github.term4.cuttlefish.mixin.combat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.legacy.Attacks;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class KnockbackSwordMixin {

    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/player/Player;getKnockback(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float cuttlefish$enchanted(float knockback) {
        if (!Rule.LEGACY_ATTACK.on() || !((Object) this instanceof LocalPlayer self)) return knockback;
        return knockback + 0.5F * Attacks.knockback(self);
    }
}
