package io.github.term4.cuttlefish.mixin.combat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileUtil.class)
abstract class PickMarginMixin {

    private static final String PICK = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;"
            + "Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;";

    // 1.8 getCollisionBorderSize: 0.1 on everything, 1.0 on a fireball as now
    @WrapOperation(method = PICK, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPickRadius()F"))
    private static float cuttlefish$border(Entity target, Operation<Float> original) {
        float radius = original.call(target);
        return Rule.PICK_MARGIN.on() && target.level().isClientSide() ? Math.max(radius, (float) Rule.PICK_MARGIN.get("margin")) : radius;
    }
}
