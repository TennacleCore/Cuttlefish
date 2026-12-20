import com.google.gson.Gson;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFishHook;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/** Flies the fishing hook of each course in recorder/hooks as the 1.8.9 client does and writes every tick down. */
final class Hooks {

    /** What its random numbers start from each tick, plus the tick: a splash draws some too. */
    static final long SEED = 18;

    private Hooks() {}

    static void run(Path courses, Path out) throws ReflectiveOperationException, IOException {
        List<Path> files;
        try (Stream<Path> list = Files.list(courses)) {
            files = list.sorted().toList();
        }
        Field random = Entity.class.getDeclaredField("rand");
        random.setAccessible(true);
        for (Path file : files) {
            Courses.Course course = new Gson().fromJson(Files.readString(file), Courses.Course.class);
            Client client = new Client();
            course.blocks.forEach(line -> Courses.place(client, line));
            client.player.setPosition(0.5, 200, 0.5);
            EntityFishHook hook = new EntityFishHook(client.world, course.start[0], course.start[1], course.start[2], client.player);
            Random numbers = new Random();
            random.set(hook, numbers);
            client.world.spawnEntityInWorld(hook);

            List<String> ticks = new ArrayList<>();
            for (Courses.Step step : course.steps) {
                if (step.velocity != null) hook.setVelocity(step.velocity[0] / 8000.0, step.velocity[1] / 8000.0, step.velocity[2] / 8000.0);
                if (step.teleport != null) hook.setPositionAndRotation2(step.teleport[0], step.teleport[1], step.teleport[2], 0, 0, 3, true);
                for (int i = 0; i < step.ticks; i++) {
                    numbers.setSeed(SEED + ticks.size());
                    client.world.updateEntity(hook);
                    ticks.add(hook.posX + " " + hook.posY + " " + hook.posZ + " | " + hook.motionX + " " + hook.motionY + " " + hook.motionZ + " | " + (hook.onGround ? 1 : 0));
                }
            }
            String name = file.getFileName().toString().replace(".json", ".txt");
            Files.writeString(out.resolve(name), "# blocks | collision boxes, in sixteenths\n" + String.join("\n", Courses.blocks(course)) + "\n\n# x y z | motion x y z | ground\n" + String.join("\n", ticks) + "\n");
            System.out.println("hook " + name + ": " + ticks.size() + " ticks, ends at " + ticks.getLast());
        }
    }
}
