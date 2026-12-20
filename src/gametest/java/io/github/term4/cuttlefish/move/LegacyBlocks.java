package io.github.term4.cuttlefish.move;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** The blocks the courses are built of, by 1.8 name and data. */
final class LegacyBlocks {

    private static final List<String> STAIRS = List.of("east", "west", "south", "north");

    private LegacyBlocks() {}

    static BlockState state(String legacy) {
        String[] part = legacy.split(":");
        int meta = part.length > 1 ? Integer.parseInt(part[1]) : 0;
        String state = switch (part[0]) {
            case "oak_stairs" -> "oak_stairs[facing=" + STAIRS.get(meta & 3) + ",half=" + (meta > 3 ? "top" : "bottom") + "]";
            case "stone_slab" -> "smooth_stone_slab[type=" + (meta > 7 ? "top" : "bottom") + "]";
            case "fence" -> "oak_fence";
            case "ladder" -> "ladder[facing=north]";
            case "vine" -> "vine[south=true]";
            case "slime" -> "slime_block";
            case "snow_layer" -> "snow[layers=" + (meta + 1) + "]";
            case "water", "lava" -> part[0] + "[level=" + meta + "]";
            case "waterlily" -> "lily_pad";
            case "web" -> "cobweb";
            case "carpet" -> "white_carpet";
            case "chest" -> "chest[facing=north]";
            case "bed" -> "red_bed[facing=south,part=" + (meta > 7 ? "head" : "foot") + "]";
            case "end_portal_frame" -> "end_portal_frame[facing=south,eye=true]";
            case "farmland" -> "farmland[moisture=" + meta + "]";
            default -> part[0];
        };
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, state, false).blockState();
        } catch (CommandSyntaxException e) {
            throw new AssertionError(legacy, e);
        }
    }

    static boolean joins(BlockState state) {
        return state.getBlock() instanceof CrossCollisionBlock || state.getBlock() instanceof WallBlock || state.getBlock() instanceof StairBlock;
    }
}
