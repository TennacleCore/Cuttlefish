package io.github.term4.cuttlefish.mixin.block;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.term4.cuttlefish.block.LegacyShapes;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class ShapesMixin {

    private static final String PLACE = "(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;";
    private static final String SEEN = "(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)"
            + "Lnet/minecraft/world/phys/shapes/VoxelShape;";

    @ModifyReturnValue(method = "getCollisionShape" + PLACE, at = @At("RETURN"))
    private VoxelShape cuttlefish$collision(VoxelShape shape, BlockGetter level, BlockPos pos) {
        return Rule.LEGACY_BLOCKS.on() ? LegacyShapes.collision((BlockState) (Object) this, level, shape) : shape;
    }

    @ModifyReturnValue(method = "getCollisionShape" + SEEN, at = @At("RETURN"))
    private VoxelShape cuttlefish$collision(VoxelShape shape, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Rule.LEGACY_BLOCKS.on() ? LegacyShapes.collision((BlockState) (Object) this, level, shape) : shape;
    }

    @ModifyReturnValue(method = "getShape" + SEEN, at = @At("RETURN"))
    private VoxelShape cuttlefish$aim(VoxelShape shape, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Rule.LEGACY_BLOCKS.on() ? LegacyShapes.aim((BlockState) (Object) this, level, shape) : shape;
    }
}
