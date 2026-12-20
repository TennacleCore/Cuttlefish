package io.github.term4.cuttlefish.mixin.look;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.BodyTurn;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingLookMixin extends Entity {

    //? if >=26.4 {
    private static final String LERP_HEAD = "lerpHeadTo(F)V";
    //?} else {
    /*private static final String LERP_HEAD = "lerpHeadTo(FI)V";
    *///?}

    @Shadow public float yHeadRot;
    @Shadow public float yBodyRot;
    @Shadow protected double lerpYHeadRot;
    @Shadow protected int lerpHeadSteps;

    private LivingLookMixin(EntityType<?> type, Level level) { super(type, level); }

    @Inject(method = LERP_HEAD, at = @At("TAIL"))
    private void cuttlefish$headAtOnce(CallbackInfo ci) {
        if (!Setting.HEAD_TURN.value().equals("1.8")) return;
        yHeadRot = (float) lerpYHeadRot;
        lerpHeadSteps = 0;
    }

    @Inject(method = "tickHeadTurn", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$bodyTurn(float target, CallbackInfo ci) {
        if (!((Object) this instanceof Player) || !level().isClientSide() || !Setting.BODY_TURN.value().equals("1.8")) return;
        yBodyRot = BodyTurn.step(yBodyRot, BodyTurn.target(target, getX() - xo, getZ() - zo), getYRot());
        ci.cancel();
    }
}
