package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Predicate;

/** 1.7's fast graphics drew a grass block's sides without the biome-tinted overlay. */
public final class Grass {

    private Grass() {}

    public static void register() {
        Setting.watch(setting -> {
            if (setting != Setting.FAST_GRASS) return;
            //? if >=26.2 {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().levelExtractor.allChanged());
            //?} else {
            /*Minecraft.getInstance().execute(() -> Minecraft.getInstance().levelRenderer.allChanged());
            *///?}
        });
    }

    public static <Q> List<Q> sides(List<Q> quads, BlockState state, Direction direction, Predicate<Q> tinted) {
        if (!Setting.FAST_GRASS.on() || !state.is(Blocks.GRASS_BLOCK) || direction.getAxis() == Direction.Axis.Y || quads.isEmpty()) return quads;
        return quads.stream().filter(tinted.negate()).toList();
    }
}
