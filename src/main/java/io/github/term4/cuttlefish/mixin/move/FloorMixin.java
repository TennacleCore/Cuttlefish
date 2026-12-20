package io.github.term4.cuttlefish.mixin.move;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.term4.cuttlefish.legacy.Terrain.Kind;
import io.github.term4.cuttlefish.move.Moves;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
import net.minecraft.world.level.block.state.BlockState;
//?} else {
/*import net.minecraft.world.level.BlockGetter;
*///?}

/** What it lands on and walks over: slime, beds, soul sand and honey. */
@Mixin(Entity.class)
abstract class FloorMixin {

    @Shadow public boolean verticalCollision;
    @Shadow public boolean noPhysics;

    //? if >=26.1 {
    @WrapOperation(method = "move", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/Entity;restituteMovementAfterCollisions(Lnet/minecraft/world/level/block/state/BlockState;ZZLnet/minecraft/world/phys/Vec3;)V"))
    private void cuttlefish$land(Entity self, BlockState floor, boolean x, boolean z, Vec3 went, Operation<Void> original) {
        double fell = self.getDeltaMovement().y;
        original.call(self, floor, x, z, went);
        if (verticalCollision) cuttlefish$landed(self, floor.getBlock(), fell);
    }
    //?} else {
    /*@WrapOperation(method = "move", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/block/Block;updateEntityMovementAfterFallOn(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;)V"))
    private void cuttlefish$land(Block floor, BlockGetter level, Entity self, Operation<Void> original) {
        double fell = self.getDeltaMovement().y;
        original.call(floor, level, self);
        cuttlefish$landed(self, floor, fell);
    }
    *///?}

    @Unique
    private void cuttlefish$landed(Entity self, Block floor, double fell) {
        Moves slime = Moves.on(Rule.LEGACY_SLIME, self);
        if (slime != null && (floor == Blocks.SLIME_BLOCK || slime.floorKind() == Kind.SLIME)) {
            slime.landOnSlime(fell);
        } else if (floor instanceof BedBlock && Moves.on(Rule.BED_BOUNCE_OFF, self) != null) {
            self.setDeltaMovement(self.getDeltaMovement().multiply(1, 0, 1));
        }
    }

    @WrapOperation(method = "getBlockSpeedFactor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getSpeedFactor()F"))
    private float cuttlefish$slow(Block block, Operation<Float> original) {
        boolean ours = block == Blocks.SOUL_SAND && Moves.on(Rule.LEGACY_SOUL_SAND, this) != null
                || block == Blocks.HONEY_BLOCK && Moves.on(Rule.HONEY_OFF, this) != null;
        return ours ? 1.0F : original.call(block);
    }

    @WrapOperation(method = "getBlockJumpFactor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getJumpFactor()F"))
    private float cuttlefish$jump(Block block, Operation<Float> original) {
        return block == Blocks.HONEY_BLOCK && Moves.on(Rule.HONEY_OFF, this) != null ? 1.0F : original.call(block);
    }

    @Inject(method = "move", at = @At("TAIL"))
    private void cuttlefish$soulSand(MoverType mover, Vec3 motion, CallbackInfo ci) {
        Moves moves = Moves.on(Rule.LEGACY_SOUL_SAND, this);
        if (moves != null && !noPhysics) moves.soulSand();
    }
}
