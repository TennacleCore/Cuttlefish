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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
abstract class CritMixin {

    @ModifyVariable(method = "attackVisualEffects", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean cuttlefish$crits(boolean critical, Entity target, boolean sameCritical, boolean sweep, boolean fullStrength, boolean stab, float magic) {
        if (stab || !Rule.LEGACY_CRITS.shown() || !((Object) this instanceof LocalPlayer self)) return critical;
        return target instanceof LivingEntity && self.fallDistance > 0 && !self.onGround() && !self.onClimbable() && !self.isInWater()
                && !self.hasEffect(MobEffects.BLINDNESS) && !self.isPassenger();
    }

    // a modern client leaves enchantments to the server
    @ModifyVariable(method = "attackVisualEffects", at = @At("HEAD"), argsOnly = true)
    private float cuttlefish$sparkles(float magic, Entity target, boolean critical, boolean sweep, boolean fullStrength, boolean stab, float sameMagic) {
        if (!((Object) this instanceof LocalPlayer self)) return magic;
        if (Setting.ALWAYS_SHARP.on() && target instanceof LivingEntity) return Math.max(magic, 1);
        if (!Rule.LEGACY_CRITS.shown()) return magic;
        var enchantment = self.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SHARPNESS);
        return enchantment.map(e -> Math.max(magic, EnchantmentHelper.getItemEnchantmentLevel(e, self.getMainHandItem()))).orElse(magic);
    }
}
