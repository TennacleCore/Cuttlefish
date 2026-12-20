package io.github.term4.cuttlefish.move;

import io.github.term4.cuttlefish.legacy.Box;
import io.github.term4.cuttlefish.legacy.Terrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** The client's world, as this entity would have met it in 1.8. */
public record LevelTerrain(Entity entity) implements Terrain {

    private BlockState at(int x, int y, int z) { return entity.level().getBlockState(new BlockPos(x, y, z)); }

    @Override
    public void boxes(int x, int y, int z, Box area, List<Box> out) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = entity.level().getBlockState(pos);
        if (!state.isAir()) add(state.getCollisionShape(entity.level(), pos, CollisionContext.of(entity)), x, y, z, area, out);
    }

    @Override
    public void outline(int x, int y, int z, List<Box> out) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = entity.level().getBlockState(pos);
        if (state.isAir()) return;
        for (AABB box : state.getShape(entity.level(), pos, CollisionContext.of(entity)).toAabbs()) out.add(Moves.legacy(box));
    }

    @Override
    public void entities(Box area, List<Box> out) {
        for (VoxelShape shape : entity.level().getEntityCollisions(entity, Moves.modern(area))) add(shape, 0, 0, 0, area, out);
    }

    private static void add(VoxelShape shape, int x, int y, int z, Box area, List<Box> out) {
        if (shape.isEmpty()) return;
        for (AABB box : shape.toAabbs()) {
            Box placed = Moves.legacy(box).offset(x, y, z);
            if (placed.touches(area)) out.add(placed);
        }
    }

    @Override public boolean loaded(int x, int z) { return entity.level().hasChunk(x, z); }

    @Override
    public Kind kind(int x, int y, int z) {
        BlockState state = at(x, y, z);
        if (state.isAir()) return Kind.AIR;
        if (state.is(Blocks.LADDER)) return Kind.LADDER;
        if (state.is(Blocks.VINE)) return Kind.VINE;
        if (state.is(Blocks.SOUL_SAND)) return Kind.SOUL_SAND;
        if (state.is(Blocks.SLIME_BLOCK)) return Kind.SLIME;
        if (state.is(Blocks.COBWEB)) return Kind.WEB;
        var block = state.getBlock();
        return block instanceof FenceBlock || block instanceof WallBlock || block instanceof FenceGateBlock ? Kind.TALL : Kind.PLAIN;
    }

    @Override public float slipperiness(int x, int y, int z) { return at(x, y, z).getBlock().getFriction(); }

    @Override
    public int water(int x, int y, int z) {
        BlockState state = at(x, y, z);
        if (!state.getFluidState().is(FluidTags.WATER)) return -1;
        return state.getBlock() instanceof LiquidBlock ? state.getValue(LiquidBlock.LEVEL) : 0;
    }

    @Override public boolean lava(int x, int y, int z) { return at(x, y, z).getFluidState().is(FluidTags.LAVA); }

    @Override public boolean cube(int x, int y, int z) { return at(x, y, z).isRedstoneConductor(entity.level(), new BlockPos(x, y, z)); }

    @Override public boolean blocks(int x, int y, int z) {
        BlockState state = at(x, y, z);
        return state.isSolid() && !state.is(Blocks.COBWEB);
    }

    @Override public boolean ice(int x, int y, int z) { return at(x, y, z).is(Blocks.ICE); }
}
