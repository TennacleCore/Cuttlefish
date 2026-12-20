package io.github.term4.cuttlefish.mixin.eye;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.legacy.EyeGlide;
import io.github.term4.cuttlefish.legacy.SneakEyes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class AimMixin {

    @Shadow public abstract float getEyeHeight();

    @ModifyReturnValue(method = "getEyePosition(F)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"))
    private Vec3 cuttlefish$aims(Vec3 eye, float partial) {
        EyeGlide aim = this instanceof SneakEyes eyes ? eyes.cuttlefish$aim() : null;
        return aim == null ? eye : eye.add(0, aim.at(partial) - getEyeHeight(), 0);
    }
}
