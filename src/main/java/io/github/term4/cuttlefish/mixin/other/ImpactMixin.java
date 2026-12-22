package io.github.term4.cuttlefish.mixin.other;

import io.github.term4.cuttlefish.look.LocalBreak;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.8 breaks one on a block by itself, and draws nothing on a body. Pearls do it in every version. */
@Mixin(Projectile.class)
abstract class ImpactMixin implements LocalBreak {

    @Unique
    private boolean cuttlefish$broken;

    @Inject(method = "onHit", at = @At("HEAD"))
    private void cuttlefish$breaks(HitResult hit, CallbackInfo ci) {
        Projectile self = (Projectile) (Object) this;
        if (cuttlefish$broken || !self.level().isClientSide() || hit.getType() != HitResult.Type.BLOCK || !Rule.IMPACT_PARTICLES.shown()) return;
        if (!(self instanceof Snowball) && !(self instanceof ThrownEgg)) return;
        cuttlefish$broken = true;
        self.handleEntityEvent(EntityEvent.DEATH);
    }

    @Override
    public boolean cuttlefish$brokenHere() { return cuttlefish$broken; }
}
