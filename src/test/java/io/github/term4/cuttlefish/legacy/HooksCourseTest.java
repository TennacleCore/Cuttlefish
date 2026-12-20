package io.github.term4.cuttlefish.legacy;

import io.github.term4.cuttlefish.legacy.Course.Step;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The fishing hook has to fly where the real 1.8.9 one flew, to the last bit. */
class HooksCourseTest {

    private static final long SEED = 18;

    @TestFactory
    Stream<DynamicTest> hooks() throws IOException {
        List<Path> files;
        try (Stream<Path> list = Files.list(Path.of(System.getProperty("cuttlefish.courses")).resolveSibling("hooks"))) {
            files = list.sorted().toList();
        }
        return files.stream().map(file -> {
            String name = file.getFileName().toString().replace(".json", "");
            return DynamicTest.dynamicTest(name, () -> run(Course.read(file), Course.recorded("hooks", name)));
        });
    }

    private static void run(Course course, List<String> recorded) {
        int first = recorded.indexOf("") + 2;
        RecordedTerrain world = new RecordedTerrain(recorded.subList(1, first - 2));
        Random random = new Random();
        Hook hook = new Hook();
        hook.place(course.start[0], course.start[1], course.start[2]);
        int line = first;
        for (Step step : course.steps) {
            if (step.velocity != null) hook.velocity(step.velocity[0] / 8000.0, step.velocity[1] / 8000.0, step.velocity[2] / 8000.0);
            if (step.teleport != null) hook.moveTo(step.teleport[0], step.teleport[1], step.teleport[2]);
            for (int i = 0; i < step.ticks; i++) {
                random.setSeed(SEED + line - first);
                hook.tick(world, (area, flown, out) -> {}, random::nextFloat);
                Body b = hook.body;
                assertEquals(recorded.get(line), b.x + " " + b.y + " " + b.z + " | " + b.motionX + " " + b.motionY + " " + b.motionZ + " | " + (b.onGround ? 1 : 0),
                        "tick " + (line - first));
                line++;
            }
        }
        assertEquals(recorded.size(), line);
    }
}
