package io.github.term4.cuttlefish.block;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** How hard 1.8's blocks are and what its tools do to them. {@code recorder/mining.py} writes the table. */
public final class LegacyMining {

    private static final String TABLE = "/assets/cuttlefish/legacy_mining.txt";
    private static final int HAND = 0;

    private record Kind(float hardness, float[] speeds, boolean[] harvests) {}

    private static final Map<Item, Integer> TOOLS = new IdentityHashMap<>();
    private static final Map<Block, Kind> BLOCKS = new IdentityHashMap<>();

    static { read(); }

    private LegacyMining() {}

    public static float hardness(BlockState state, float modern) {
        Kind kind = BLOCKS.get(state.getBlock());
        return kind == null ? modern : kind.hardness;
    }

    public static float speed(ItemStack held, BlockState state, float modern) {
        Kind kind = BLOCKS.get(state.getBlock());
        int tool = tool(held);
        return kind == null || tool < 0 ? modern : kind.speeds[tool];
    }

    public static boolean harvests(ItemStack held, BlockState state, boolean modern) {
        Kind kind = BLOCKS.get(state.getBlock());
        int tool = tool(held);
        return kind == null || tool < 0 ? modern : kind.harvests[tool];
    }

    /** 1.8 asks for the same item and tags, not the same wear. */
    public static boolean same(ItemStack held, ItemStack digging) {
        if (!ItemStack.isSameItem(held, digging)) return false;
        ItemStack a = held.copy(), b = digging.copy();
        a.remove(DataComponents.DAMAGE);
        b.remove(DataComponents.DAMAGE);
        return ItemStack.isSameItemSameComponents(a, b);
    }

    // -1: a tool 1.8 did not have, or one the server gave its own numbers
    private static int tool(ItemStack held) {
        var tool = held.get(DataComponents.TOOL);
        if (tool == null) return HAND;
        if (!tool.equals(held.getItem().components().get(DataComponents.TOOL))) return -1;
        return TOOLS.getOrDefault(held.getItem(), -1);
    }

    private static void read() {
        try (InputStream in = LegacyMining.class.getResourceAsStream(TABLE)) {
            List<String> lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().skip(1).toList();
            String[] tools = lines.getFirst().split(" \\| ");
            for (int i = HAND + 1; i < tools.length; i++)
                for (String name : tools[i].split(" ")) TOOLS.put(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(name)), i);
            for (String line : lines.subList(1, lines.size())) {
                String[] part = line.split(" \\| "), numbers = part[0].split(" ");
                Kind kind = new Kind(Float.parseFloat(numbers[0]), new float[tools.length], new boolean[tools.length]);
                for (int i = 0; i < tools.length; i++) {
                    kind.harvests[i] = !numbers[i + 1].startsWith("!");
                    kind.speeds[i] = Float.parseFloat(numbers[i + 1].replace("!", ""));
                }
                // some names are newer than this version
                for (String name : part[1].split(" ")) BuiltInRegistries.BLOCK.getOptional(Identifier.withDefaultNamespace(name)).ifPresent(block -> BLOCKS.put(block, kind));
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
