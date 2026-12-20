package io.github.term4.cuttlefish.legacy;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** One of {@code recorder/courses}, as the recorder reads it. */
public final class Course {

    public double[] start;
    public int food = 20;
    public boolean flight;
    public Map<String, Integer> effects = Map.of();
    public List<Step> steps;

    public static final class Step {
        public int ticks = 1;
        public String keys = "";
        public Float yaw;
        public Float pitch;
        public float turn;
        public int[] velocity;
        public double[] teleport;
        public Set<String> relative = Set.of();
        public Integer food;
        public String set;
        public Boolean use;

        public Keys held() {
            Set<String> held = Set.of(keys.split(" "));
            return new Keys(held.contains("w"), held.contains("s"), held.contains("a"), held.contains("d"),
                    held.contains("jump"), held.contains("sneak"), held.contains("sprint"));
        }
    }

    public static Course read(Path file) throws IOException { return new Gson().fromJson(Files.readString(file), Course.class); }

    public static List<String> recorded(String name) throws IOException { return recorded("courses", name); }

    public static List<String> recorded(String folder, String name) throws IOException {
        try (InputStream in = Course.class.getResourceAsStream("/legacy/" + folder + "/" + name + ".txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        }
    }
}
