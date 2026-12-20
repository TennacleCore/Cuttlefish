package io.github.term4.cuttlefish.legacy;

import io.github.term4.cuttlefish.legacy.Course.Step;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    /** The blocks of a course with the boxes 1.8.9 gave them. */
    private static final class RecordedTerrain implements Terrain {

        private record Cell(String block, int meta, List<Box> boxes) {}

        private final Map<String, Cell> cells = new HashMap<>();
        private final Map<String, String> lines = new HashMap<>();

        RecordedTerrain(List<String> blocks) {
            for (String line : blocks) {
                String[] part = line.split(" \\| ");
                lines.put(part[0], part[1]);
                place(part[0]);
            }
        }

        void place(String line) { each(line, cell(line)); }

        void remove(String line) { each(line, null); }

        private Cell cell(String line) {
            String[] block = line.split(" ")[0].split(":");
            List<Box> boxes = new ArrayList<>();
            for (String box : lines.get(line).split(", ")) {
                if (box.equals("-")) continue;
                double[] e = Stream.of(box.split(" ")).mapToDouble(edge -> Double.parseDouble(edge) / 16).toArray();
                boxes.add(new Box(e[0], e[1], e[2], e[3], e[4], e[5]));
            }
            return new Cell(block[0], block.length > 1 ? Integer.parseInt(block[1]) : 0, boxes);
        }

        private void each(String line, Cell cell) {
            String[] part = line.split(" ");
            int[] at = new int[6];
            for (int i = 0; i < 6; i++) at[i] = Integer.parseInt(part[part.length == 4 ? i % 3 + 1 : i + 1]);
            for (int x = at[0]; x <= at[3]; x++)
                for (int y = at[1]; y <= at[4]; y++)
                    for (int z = at[2]; z <= at[5]; z++) cells.put(key(x, y, z), cell);
        }

        private static String key(int x, int y, int z) { return x + " " + y + " " + z; }

        private String block(int x, int y, int z) {
            Cell cell = cells.get(key(x, y, z));
            return cell == null ? "air" : cell.block;
        }

        @Override
        public void boxes(int x, int y, int z, Box area, List<Box> out) {
            Cell cell = cells.get(key(x, y, z));
            if (cell == null) return;
            for (Box box : cell.boxes) {
                Box placed = box.offset(x, y, z);
                if (placed.touches(area)) out.add(placed);
            }
        }

        @Override
        public Kind kind(int x, int y, int z) {
            return switch (block(x, y, z)) {
                case "air" -> Kind.AIR;
                case "ladder" -> Kind.LADDER;
                case "vine" -> Kind.VINE;
                case "soul_sand" -> Kind.SOUL_SAND;
                case "slime" -> Kind.SLIME;
                case "web" -> Kind.WEB;
                case "fence", "cobblestone_wall" -> Kind.TALL;
                default -> Kind.PLAIN;
            };
        }

        @Override
        public float slipperiness(int x, int y, int z) {
            return switch (block(x, y, z)) {
                case "ice", "packed_ice" -> 0.98F;
                case "slime" -> 0.8F;
                default -> 0.6F;
            };
        }

        @Override
        public int water(int x, int y, int z) {
            Cell cell = cells.get(key(x, y, z));
            return cell != null && cell.block.equals("water") ? cell.meta : -1;
        }

        @Override public boolean lava(int x, int y, int z) { return block(x, y, z).equals("lava"); }

        @Override public boolean cube(int x, int y, int z) { return block(x, y, z).equals("stone"); }

        @Override public boolean blocks(int x, int y, int z) { return !List.of("air", "water", "lava", "vine", "carpet").contains(block(x, y, z)); }

        @Override public boolean ice(int x, int y, int z) { return block(x, y, z).endsWith("ice"); }
    }
}
