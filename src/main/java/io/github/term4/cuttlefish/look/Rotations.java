package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/** Which blocks pick a random turn of their model. 1.7 turned none. */
public final class Rotations {

    // every block whose 1.8.9 blockstate lists several variants; tnt's turns look alike
    private static final Set<Block> LEGACY = Set.of(Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.SAND, Blocks.RED_SAND, Blocks.BEDROCK, Blocks.NETHERRACK, Blocks.LILY_PAD);

    private Rotations() {}

    public static void register() {
        Setting.watch(setting -> {
            if (setting != Setting.ROTATIONS) return;
            //? if >=26.2 {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().levelExtractor.allChanged());
            //?} else {
            /*Minecraft.getInstance().execute(() -> Minecraft.getInstance().levelRenderer.allChanged());
            *///?}
        });
    }

    public static boolean turns(BlockState state) {
        return switch (Setting.ROTATIONS.value()) {
            case "1.8" -> LEGACY.contains(state.getBlock()) && !(state.hasProperty(GrassBlock.SNOWY) && state.getValue(GrassBlock.SNOWY));
            case "1.7" -> false;
            default -> true;
        };
    }
}
