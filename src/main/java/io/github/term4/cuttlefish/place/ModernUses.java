package io.github.term4.cuttlefish.place;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Right clicks that came after 1.8, on things 1.8 had. */
public final class ModernUses {

    private ModernUses() {}

    /** None of these did anything to a block; a click with one went on to the item itself. */
    public static boolean item(ItemStack held) {
        return held.is(ItemTags.AXES) || held.is(ItemTags.SHOVELS) || held.is(Items.SHEARS) || held.is(Items.POTION);
    }

    public static boolean block(BlockState state) {
        return state.is(Blocks.REDSTONE_WIRE) || state.is(Blocks.PUMPKIN) || state.getBlock() instanceof FlowerPotBlock pot && pot.getPotted() != Blocks.AIR;
    }

    /** After the item had its turn: an empty pot takes a plant, and that is all. */
    public static boolean emptyHand(BlockState state) { return state.getBlock() instanceof FlowerPotBlock; }
}
