import net.minecraft.init.Bootstrap;

import java.nio.file.Files;
import java.nio.file.Path;

/** Runs 1.8.9's own code and writes down what it does. Arguments: the repository, then "shapes", "mining" or "courses". */
public final class Recorder {

    private Recorder() {}

    public static void main(String[] args) throws Exception {
        Bootstrap.register();
        Path repository = Path.of(args[0]);
        Path out = Files.createDirectories(repository.resolve("src/test/resources/legacy"));
        if (args[1].equals("shapes")) Shapes.write(out.resolve("shapes.txt"));
        else if (args[1].equals("mining")) Mining.write(out.resolve("mining.txt"));
        else {
            Courses.run(repository.resolve("recorder/courses"), Files.createDirectories(out.resolve("courses")));
            Hooks.run(repository.resolve("recorder/hooks"), Files.createDirectories(out.resolve("hooks")));
        }
    }
}
