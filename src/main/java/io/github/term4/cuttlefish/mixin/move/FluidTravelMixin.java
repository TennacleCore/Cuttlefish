package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.4 {
import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
//?}

@Mixin(LivingEntity.class)
abstract class FluidTravelMixin {

    @Inject(method = "travelInFluid", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$travel(Vec3 input, CallbackInfo ci) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        if (moves == null) return;
        moves.travelFluid(input);
        ci.cancel();
    }

    // 1.8 swims up from any depth, standing or not
    //? if >=26.4 {
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/EntityFluidInteraction;getFluidsToJumpIn(D)Ljava/util/List;"))
    private List<Holder<Fluid>> cuttlefish$swimUp(List<Holder<Fluid>> fluids) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        if (moves == null) return fluids;
        return moves.inWater() || moves.inLava() ? List.of(Fluids.WATER.builtInRegistryHolder()) : List.of();
    }
    //?} else {
    /*@ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/LivingEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D"))
    private double cuttlefish$swimUp(double height) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        if (moves == null) return height;
        return moves.inWater() || moves.inLava() ? 8 : 0;
    }
    *///?}

    //? if >=26.1 && <26.4 {
    /*@ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/LivingEntity;isInShallowFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean cuttlefish$shallow(boolean shallow) { return shallow && Moves.on(Rule.LEGACY_FLUIDS, this) == null; }
    *///?}
}
