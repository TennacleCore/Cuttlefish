package io.github.term4.cuttlefish.place;

import io.github.term4.cuttlefish.block.LegacyShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** Where 1.8 lets a block go, which it checks before anything is sent. */
public final class LegacyPlacement {

    /** Not block items in 1.8, so the click is sent whatever comes of it. */
    private static final List<Class<? extends Block>> ITEMS = List.of(DoorBlock.class, BedBlock.class, SignBlock.class, AbstractSkullBlock.class,
            Blocks.REDSTONE_WIRE.getClass(), TripWireBlock.class, CakeBlock.class, BrewingStandBlock.class, AbstractCauldronBlock.class, FlowerPotBlock.class,
            DiodeBlock.class, SugarCaneBlock.class, CropBlock.class, StemBlock.class, NetherWartBlock.class, CocoaBlock.class);

    /** Go into anyone. */
    private static final List<Class<? extends Block>> UNCHECKED = List.of(DoorBlock.class, BedBlock.class, AbstractSkullBlock.class);

    /** 1.8 checks stairs by the last box it split them into, a corner. */
    private static final AABB STAIRS = new AABB(0.5, 0.5, 0.5, 1, 1, 1);

    private LegacyPlacement() {}

    public static boolean refuses(UseOnContext use) {
        if (!(use.getItemInHand().getItem() instanceof BlockItem item) || is(item.getBlock(), ITEMS)) return false;
        BlockPlaceContext place = new BlockPlaceContext(use);
        if (!place.canPlace()) return true;
        place = item.updatePlacementContext(place);
        if (place == null) return true;
        boolean merges = item.getBlock() instanceof SlabBlock && place.getLevel().getBlockState(place.getClickedPos()).is(item.getBlock());
        return !merges && ((Placing) item).cuttlefish$placementState(place) == null;
    }

    public static boolean clear(Level level, BlockState state, BlockPos pos) {
        if (is(state.getBlock(), UNCHECKED)) return true;
        AABB box = box(level, state, pos);
        return box == null || level.getEntities((Entity) null, box.move(pos), entity -> entity.blocksBuilding && !entity.isSpectator()).isEmpty();
    }

    private static AABB box(Level level, BlockState state, BlockPos pos) {
        VoxelShape shape = LegacyShapes.collision(state, level, state.getCollisionShape(level, pos));
        if (shape.isEmpty()) return null;
        if (state.getBlock() instanceof StairBlock) return STAIRS;
        AABB box = shape.bounds();
        return state.getBlock() instanceof FenceBlock ? new AABB(box.minX, box.minY, box.minZ, box.maxX, 1, box.maxZ) : box;
    }

    private static boolean is(Block block, List<Class<? extends Block>> kinds) { return kinds.stream().anyMatch(kind -> kind.isInstance(block)); }
}
