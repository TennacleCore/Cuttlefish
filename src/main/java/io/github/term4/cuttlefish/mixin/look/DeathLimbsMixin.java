package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class DeathLimbsMixin {

    @ModifyExpressionValue(method = "calculateEntityAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isAlive()Z"))
    private boolean cuttlefish$legacy(boolean alive) {
        return alive || !Setting.DEATH_LIMBS.value().equals("modern") && ((LivingEntity) (Object) this).level().isClientSide();
    }
}
