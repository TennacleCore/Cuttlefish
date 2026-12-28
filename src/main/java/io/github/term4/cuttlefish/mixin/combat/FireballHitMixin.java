package io.github.term4.cuttlefish.mixin.combat;

import io.github.term4.cuttlefish.legacy.Attacks;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
//?} else {
/*import net.minecraft.world.entity.EntityType;
*///?}
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class FireballHitMixin {

    // 1.20.5+ deflects a hit fireball before the knockback that slows the attacker; 1.8 took it as any hit
    @Inject(method = "attack", at = @At("HEAD"))
    private void cuttlefish$fireballSlows(Entity target, CallbackInfo ci) {
        //? if >=26.2 {
        boolean fireball = target.getType() == EntityTypes.FIREBALL;
        //?} else {
        /*boolean fireball = target.getType() == EntityType.FIREBALL;
        *///?}
        if (!Rule.LEGACY_ATTACK.on() || !((Object) this instanceof LocalPlayer self) || !fireball) return;
        if (Attacks.knockback(self) + (self.isSprinting() ? 1 : 0) > 0) Attacks.slow(self);
    }
}
