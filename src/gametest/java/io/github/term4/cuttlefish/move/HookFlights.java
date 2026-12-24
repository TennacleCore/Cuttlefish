package io.github.term4.cuttlefish.move;

import io.github.term4.cuttlefish.legacy.Course;
import io.github.term4.cuttlefish.legacy.Course.Step;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
//?} else {
/*import net.minecraft.world.entity.EntityType;
*///?}
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** The recorded 1.8.9 fishing hooks, flown by the game's own. */
final class HookFlights {

    private static final long SEED = 18;

    private HookFlights() {}

    static List<String> all(Minecraft client, Rule... rules) {
        Map<String, Map<String, Double>> wanted = new HashMap<>();
        for (Rule rule : rules) wanted.put(rule.id(), Map.of());
        Rule.set(wanted);
        List<String> wrong = new ArrayList<>();
        try (Stream<Path> files = Files.list(Path.of(System.getProperty("cuttlefish.courses")).resolveSibling("hooks"))) {
            for (Path file : files.sorted().toList()) {
                String name = file.getFileName().toString().replace(".json", "");
                String difference = fly(client, name, Course.read(file), Course.recorded("hooks", name));
                if (difference != null) wrong.add(difference);
            }
        } catch (IOException e) {
            throw new AssertionError(e);
        } finally {
            Rule.set(Map.of());
        }
        return wrong;
    }

    private static String fly(Minecraft client, String name, Course course, List<String> recorded) {
        int first = recorded.indexOf("") + 2;
        Map<BlockPos, BlockState> before = new HashMap<>();
        recorded.subList(1, first - 2).forEach(line -> CoursesGameTest.place(client, line.split(" \\| ")[0], before));
        client.player.setPos(0.5, 200, 0.5);

        //? if >=26.2 {
        FishingHook hook = new FishingHook(EntityTypes.FISHING_BOBBER, client.level);
        //?} else {
        /*FishingHook hook = new FishingHook(EntityType.FISHING_BOBBER, client.level);
        *///?}
        // never added to the level; mods that hook removal (LambDynamicLights) hash it by id
        hook.setId(-1);
        hook.setOwner(client.player);
        hook.setPos(course.start[0], course.start[1], course.start[2]);
        int line = first;
        try {
            for (Step step : course.steps) {
                if (step.velocity != null) hook.lerpMotion(new Vec3(step.velocity[0] / 8000.0, step.velocity[1] / 8000.0, step.velocity[2] / 8000.0));
                if (step.teleport != null) hook.moveOrInterpolateTo(new Vec3(step.teleport[0], step.teleport[1], step.teleport[2]), 0, 0);
                for (int i = 0; i < step.ticks; i++) {
                    hook.setOldPosAndRot();
                    hook.getRandom().setSeed(SEED + line - first);
                    hook.tick();
                    Vec3 motion = hook.getDeltaMovement();
                    String actual = hook.getX() + " " + hook.getY() + " " + hook.getZ() + " | " + motion.x + " " + motion.y + " " + motion.z + " | " + (hook.onGround() ? 1 : 0);
                    if (!CoursesGameTest.unsigned(recorded.get(line)).equals(CoursesGameTest.unsigned(actual)))
                        return name + " tick " + (line - first) + "\n  1.8.9 " + recorded.get(line) + "\n  ours  " + actual;
                    line++;
                }
            }
            return null;
        } finally {
            hook.discard();
            before.forEach((pos, state) -> client.level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        }
    }
}
