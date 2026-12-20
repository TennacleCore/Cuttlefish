package io.github.term4.cuttlefish.legacy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** The blocks of a course with the boxes 1.8.9 gave them. */
final class RecordedTerrain implements Terrain {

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

    // the same as its boxes for everything the courses have, webs aside
    @Override
    public void outline(int x, int y, int z, List<Box> out) {
        Cell cell = cells.get(key(x, y, z));
        if (cell == null || cell.block.equals("water")) return;
        if (cell.block.equals("web")) out.add(new Box(0, 0, 0, 1, 1, 1));
        else out.addAll(cell.boxes);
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
