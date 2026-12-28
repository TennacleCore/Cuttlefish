package io.github.term4.cuttlefish.mixin.combat;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class CritMixin {

    @ModifyVariable(method = "attackVisualEffects", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean cuttlefish$crits(boolean critical, Entity target, boolean sameCritical, boolean sweep, boolean fullStrength, boolean stab, float magic) {
        if (stab || !Rule.LEGACY_CRITS.shown() || !((Object) this instanceof LocalPlayer self)) return critical;
        return target instanceof LivingEntity && self.fallDistance > 0 && !self.onGround() && !self.onClimbable() && !self.isInWater()
                && !self.hasEffect(MobEffects.BLINDNESS) && !self.isPassenger();
    }

    @Unique private boolean cuttlefish$sparkled;

    // a modern client leaves enchantments to the server
    @ModifyVariable(method = "attackVisualEffects", at = @At("HEAD"), argsOnly = true)
    private float cuttlefish$sparkles(float magic, Entity target, boolean critical, boolean sweep, boolean fullStrength, boolean stab, float sameMagic) {
        if (!((Object) this instanceof LocalPlayer self)) return magic;
        float shown = magic;
        if (Rule.LEGACY_CRITS.shown()) {
            var enchantment = self.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SHARPNESS);
            shown = enchantment.map(e -> Math.max(magic, EnchantmentHelper.getItemEnchantmentLevel(e, self.getMainHandItem()))).orElse(magic);
        }
        cuttlefish$sparkled |= shown > 0;
        return shown;
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void cuttlefish$attackStarts(Entity target, CallbackInfo ci) {
        cuttlefish$sparkled = false;
    }

    // the client only draws a hit on a body that says it was hurt, which only a player does
    @Inject(method = "attack", at = @At("RETURN"))
    private void cuttlefish$alwaysSharp(Entity target, CallbackInfo ci) {
        if (Setting.ALWAYS_SHARP.on() && !cuttlefish$sparkled && target.isAttackable() && (Object) this instanceof LocalPlayer self) self.magicCrit(target);
    }
}
