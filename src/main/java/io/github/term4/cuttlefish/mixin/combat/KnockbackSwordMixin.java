package io.github.term4.cuttlefish.mixin.combat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class KnockbackSwordMixin {

    // a modern client leaves enchantments to the server
    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/player/Player;getKnockback(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float cuttlefish$enchanted(float knockback) {
        if (!Rule.LEGACY_ATTACK.on() || !((Object) this instanceof LocalPlayer self)) return knockback;
        var enchantment = self.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.KNOCKBACK);
        return enchantment.map(e -> knockback + 0.5F * EnchantmentHelper.getItemEnchantmentLevel(e, self.getMainHandItem())).orElse(knockback);
    }
}
