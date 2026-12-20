package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class FluidMixin {

    //? if >=26.1 {
    @Inject(method = "updateFluidInteraction", at = @At("TAIL"))
    //?} else {
    /*@Inject(method = "updateInWaterStateAndDoFluidPushing", at = @At("TAIL"))
    *///?}
    private void cuttlefish$water(CallbackInfoReturnable<Boolean> cir) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        if (moves != null) moves.water();
    }

    @Inject(method = "move", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target =
            "Lnet/minecraft/world/entity/Entity;setOnGroundWithMovement(ZZLnet/minecraft/world/phys/Vec3;)V"))
    private void cuttlefish$enterWater(MoverType mover, Vec3 motion, CallbackInfo ci) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        if (moves != null) moves.enterWater();
    }

    @ModifyReturnValue(method = "isInWater", at = @At("RETURN"))
    private boolean cuttlefish$inWater(boolean in) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        return moves == null ? in : moves.inWater();
    }

    @ModifyReturnValue(method = "isInLava", at = @At("RETURN"))
    private boolean cuttlefish$inLava(boolean in) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        return moves == null ? in : moves.inLava();
    }

    // its own lookup since 26.4
    @ModifyReturnValue(method = "isInLiquid", at = @At("RETURN"))
    private boolean cuttlefish$inLiquid(boolean in) {
        Moves moves = Moves.on(Rule.LEGACY_FLUIDS, this);
        return moves == null ? in : moves.inWater() || moves.inLava();
    }
}
