package io.github.term4.cuttlefish.legacy;

import io.github.term4.cuttlefish.legacy.Course.Step;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The port has to do what the real 1.8.9 player did, to the last bit of every tick. */
class CoursesTest {

    @TestFactory
    Stream<DynamicTest> courses() throws IOException {
        Path courses = Path.of(System.getProperty("cuttlefish.courses"));
        List<Path> files;
        try (Stream<Path> list = Files.list(courses)) {
            files = list.sorted().toList();
        }
        return files.stream().map(file -> {
            String name = file.getFileName().toString().replace(".json", "");
            return DynamicTest.dynamicTest(name, () -> run(Course.read(file), Course.recorded(name)));
        });
    }

    private static void run(Course course, List<String> recorded) {
        int ticks = recorded.indexOf("") + 2;
        RecordedTerrain world = new RecordedTerrain(recorded.subList(1, ticks - 2));
        course.steps.stream().filter(step -> step.set != null).forEach(step -> world.remove(step.set));

        Tick tick = new Tick(world);
        Body b = new Body();
        b.place(course.start[0], course.start[1], course.start[2]);
        b.yaw = (float) course.start[3];
        b.food = course.food;
        b.mayFly = course.flight;
        b.jumpBoost = course.effects.getOrDefault("jump_boost", -1) + 1;
        int speed = course.effects.getOrDefault("speed", -1) + 1;

        int line = ticks;
        String before = "the start";
        for (Step step : course.steps) {
            if (step.yaw != null) b.yaw = step.yaw;
            if (step.food != null) b.food = step.food;
            if (step.set != null) world.place(step.set);
            if (step.use != null) b.using = step.use;
            if (step.velocity != null) {
                b.motionX = step.velocity[0] / 8000.0;
                b.motionY = step.velocity[1] / 8000.0;
                b.motionZ = step.velocity[2] / 8000.0;
            }
            if (step.teleport != null) Teleport.apply(b, step.teleport, step.relative);
            for (int i = 0; i < step.ticks; i++) {
                b.yaw += step.turn;
                tick.run(b, step.held(), sprinting -> (float) (0.10000000149011612 * (sprinting ? 1.300000011920929 : 1) * (1 + 0.20000000298023224 * speed)));
                String at = "tick " + (line - ticks) + " (" + step.keys + ") after " + before;
                before = recorded.get(line);
                assertEquals(before.substring(0, before.lastIndexOf(" | ")), state(b), at);
                line++;
            }
        }
        assertEquals(recorded.size(), line);
    }

    private static String state(Body b) {
        return b.x + " " + b.y + " " + b.z + " | " + b.motionX + " " + b.motionY + " " + b.motionZ + " | "
                + (b.onGround ? 1 : 0) + " " + (b.hitWall ? 1 : 0) + " " + (b.sprinting ? 1 : 0) + " " + (b.sneaking ? 1 : 0) + " " + b.fall;
    }
}
