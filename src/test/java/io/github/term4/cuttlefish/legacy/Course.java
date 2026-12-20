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
final class Course {

    double[] start;
    int food = 20;
    boolean flight;
    Map<String, Integer> effects = Map.of();
    List<Step> steps;

    static final class Step {
        int ticks = 1;
        String keys = "";
        Float yaw;
        float turn;
        int[] velocity;
        double[] teleport;
        Set<String> relative = Set.of();
        Integer food;
        String set;
        Boolean use;

        Keys held() {
            Set<String> held = Set.of(keys.split(" "));
            return new Keys(held.contains("w"), held.contains("s"), held.contains("a"), held.contains("d"),
                    held.contains("jump"), held.contains("sneak"), held.contains("sprint"));
        }
    }

    static Course read(Path file) throws IOException { return new Gson().fromJson(Files.readString(file), Course.class); }

    static List<String> recorded(String name) throws IOException {
        try (InputStream in = Course.class.getResourceAsStream("/legacy/courses/" + name + ".txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        }
    }
}
