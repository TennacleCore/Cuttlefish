package io.github.term4.cuttlefish.place;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

/** On every block item. */
public interface Placing {

    /** Null where it does not go. */
    BlockState cuttlefish$placementState(BlockPlaceContext context);
}
