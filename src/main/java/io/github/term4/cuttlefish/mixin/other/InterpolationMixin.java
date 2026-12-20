package io.github.term4.cuttlefish.mixin.other;

import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=26.3 {
import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractInterpolationHandler.class)
abstract class InterpolationMixin implements InterpolationHandler {
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.InterpolationHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InterpolationHandler.class)
abstract class InterpolationMixin {
*///?}

    //? if >=26.3 {
    @Shadow @Final protected Entity entity;
    @Shadow protected int interpolationSteps;

    @Shadow protected abstract void startInterpolating(PositionPath position, float yRot, float xRot);

    @Shadow private void setLastPositionAndRotation() {}

    @Inject(method = "interpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)Z", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$restarts(@Nullable PositionPath position, float yRot, float xRot, boolean turns, CallbackInfoReturnable<Boolean> cir) {
        if (!cuttlefish$legacy()) return;
        PositionAndRotation target = target();
        Vec3 end = position != null ? position.endPosition() : target != null ? target.position() : entity.position();
        cancel();
        int steps = interpolationSteps;
        interpolationSteps = cuttlefish$steps();
        startInterpolating(PositionPath.of(cuttlefish$onGrid(end)), turns ? yRot : entity.getYRot(), turns ? xRot : entity.getXRot());
        interpolationSteps = steps;
        setLastPositionAndRotation();
        cir.setReturnValue(true);
    }
    //?} else {
    /*@Shadow @Final private Entity entity;

    @Shadow public abstract void cancel();

    @ModifyVariable(method = "interpolateTo", at = @At("HEAD"), argsOnly = true)
    private Vec3 cuttlefish$gridded(Vec3 position) { return cuttlefish$legacy() ? cuttlefish$onGrid(position) : position; }

    @Inject(method = "interpolateTo", at = @At("HEAD"))
    private void cuttlefish$restarts(Vec3 position, float yRot, float xRot, CallbackInfo ci) {
        if (cuttlefish$legacy()) cancel();
    }

    @ModifyExpressionValue(method = "interpolateTo", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target =
            "Lnet/minecraft/world/entity/InterpolationHandler;interpolationSteps:I"))
    private int cuttlefish$counted(int steps) { return cuttlefish$legacy() ? cuttlefish$steps() : steps; }

    // read for a packet without a turn
    @Inject(method = "yRot", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$yRot(CallbackInfoReturnable<Float> cir) { if (cuttlefish$legacy()) cir.setReturnValue(entity.getYRot()); }

    @Inject(method = "xRot", at = @At("HEAD"), cancellable = true)
    private void cuttlefish$xRot(CallbackInfoReturnable<Float> cir) { if (cuttlefish$legacy()) cir.setReturnValue(entity.getXRot()); }
    *///?}

    @Unique
    private boolean cuttlefish$legacy() {
        return Rule.LEGACY_INTERPOLATION.on() && entity instanceof LivingEntity && entity.level().isClientSide();
    }

    @Unique
    private static int cuttlefish$steps() { return Math.max(1, (int) Rule.LEGACY_INTERPOLATION.get("steps")); }

    @Unique
    private static Vec3 cuttlefish$onGrid(Vec3 at) {
        double grid = Rule.LEGACY_INTERPOLATION.get("grid");
        if (grid <= 0) return at;
        return new Vec3(Math.floor(at.x * grid) / grid, Math.floor(at.y * grid) / grid, Math.floor(at.z * grid) / grid);
    }
}
