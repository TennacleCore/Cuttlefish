package io.github.term4.cuttlefish.mixin.look;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
abstract class DeathLookMixin {

    @ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isAlive()Z"))
    private boolean cuttlefish$limbs(boolean alive) { return alive || !Setting.DEATH_LIMBS.value().equals("modern"); }

    @ModifyExpressionValue(method = "setupRotations", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;deathTime:F", opcode = Opcodes.GETFIELD, ordinal = 0))
    private float cuttlefish$topple(float deathTime) { return Setting.DEATH_TOPPLE.on() ? deathTime : 0; }
}
