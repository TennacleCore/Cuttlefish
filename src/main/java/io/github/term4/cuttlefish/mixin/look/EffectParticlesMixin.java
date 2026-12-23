package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.look.Potions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(LivingEntity.class)
abstract class EffectParticlesMixin {

    // 1.8: a visible body's chance a tick is 1 in 2, modern's 1 in 4; invisible is 1 in 15 in both
    @WrapOperation(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int cuttlefish$oftener(RandomSource random, int bound, Operation<Integer> original) {
        return original.call(random, Potions.legacy() && bound % 15 != 0 ? bound / 2 : bound);
    }

    @WrapOperation(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Util;getRandom(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/lang/Object;"))
    private Object cuttlefish$blended(List<ParticleOptions> particles, RandomSource random, Operation<Object> original) {
        return Potions.legacy() ? Potions.blend(particles) : original.call(particles, random);
    }
}
