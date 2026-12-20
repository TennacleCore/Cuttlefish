package io.github.term4.cuttlefish.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** What 1.8 collides with and aims at, for the states where newer versions differ. {@code recorder/table.py} writes the table. */
public final class LegacyShapes {

    private static final String TABLE = "/assets/cuttlefish/legacy_shapes.txt";

    /** Null where a shape is the same. */
    private record Change(VoxelShape collision, VoxelShape aim) {}

    private static final Map<BlockState, Change> CHANGES = read();

    private LegacyShapes() {}

    public static VoxelShape collision(BlockState state, BlockGetter level, VoxelShape shape) {
        Change change = change(state, level);
        return change == null || change.collision == null ? shape : change.collision;
    }

    public static VoxelShape aim(BlockState state, BlockGetter level, VoxelShape shape) {
        Change change = change(state, level);
        return change == null || change.aim == null ? shape : change.aim;
    }

    public static int states() { return CHANGES.size(); }

    private static Change change(BlockState state, BlockGetter level) {
        return level instanceof Level world && world.isClientSide() ? CHANGES.get(state) : null;
    }

    private static Map<BlockState, Change> read() {
        Map<BlockState, Change> changes = new IdentityHashMap<>();
        try (InputStream in = LegacyShapes.class.getResourceAsStream(TABLE)) {
            List<Block> blocks = new ArrayList<>();
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().skip(1).toList()) {
                if (line.startsWith("  ")) {
                    String[] part = line.substring(2).split(" \\| ");
                    Change change = new Change(shape(part[1]), shape(part[2]));
                    for (Block block : blocks)
                        for (BlockState state : block.getStateDefinition().getPossibleStates())
                            if (fits(state, part[0])) changes.put(state, change);
                } else {
                    blocks.clear();
                    for (String name : line.split(" ")) blocks.add(BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name)));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return changes;
    }

    private static boolean fits(BlockState state, String wanted) {
        if (wanted.isEmpty()) return true;
        for (String entry : wanted.split(",")) {
            String[] pair = entry.split("=");
            Property<?> property = state.getBlock().getStateDefinition().getProperty(pair[0]);
            if (!name(state, property).equals(pair[1])) return false;
        }
        return true;
    }

    private static <T extends Comparable<T>> String name(BlockState state, Property<T> property) { return property.getName(state.getValue(property)); }

    private static VoxelShape shape(String boxes) {
        if (boxes.equals("=")) return null;
        VoxelShape shape = Shapes.empty();
        if (boxes.equals("-")) return shape;
        for (String box : boxes.split(", ")) {
            double[] e = Arrays.stream(box.split(" ")).mapToDouble(edge -> Double.parseDouble(edge) / 16).toArray();
            shape = Shapes.or(shape, Shapes.create(e[0], e[1], e[2], e[3], e[4], e[5]));
        }
        return shape;
    }
}
