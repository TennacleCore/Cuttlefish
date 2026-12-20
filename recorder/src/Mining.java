import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/** How hard every 1.8 block is, and how fast each tool digs it and whether it can harvest it. */
final class Mining {

    private static final BlockPos AT = new BlockPos(8, 64, 8);

    private Mining() {}

    static void write(Path out) throws ReflectiveOperationException, IOException {
        Client client = new Client();
        List<Block> blocks = new ArrayList<>();
        for (Block block : Block.blockRegistry) if (block != Blocks.air && block != Blocks.piston_extension) blocks.add(block);
        // a row per item that digs like no other: the hand's stands for every item that is no tool
        Map<String, String> rows = new LinkedHashMap<>();
        rows.put(row(client, blocks, null), "hand");
        StringBuilder text = new StringBuilder("# 1.8.9: how hard each block is, then each tool's speed on every block, in the same order; ! cannot harvest it\n");
        for (Block block : blocks) {
            text.append(Block.blockRegistry.getNameForObject(block)).append(' ').append(Block.getIdFromBlock(block)).append(' ')
                    .append(block.getBlockHardness(client.world, AT)).append('\n');
        }
        for (Item item : Item.itemRegistry) {
            String row = row(client, blocks, new ItemStack(item));
            String name = Item.itemRegistry.getNameForObject(item).toString();
            rows.merge(row, name, (old, same) -> old.equals("hand") ? old : old + "," + same);
        }
        rows.forEach((row, names) -> text.append(names).append(" | ").append(row).append('\n'));
        Files.writeString(out, text);
        System.out.println(blocks.size() + " blocks, " + rows.size() + " kinds of tool");
    }

    private static String row(Client client, List<Block> blocks, ItemStack held) {
        client.player.inventory.mainInventory[client.player.inventory.currentItem] = held;
        StringJoiner row = new StringJoiner(" ");
        for (Block block : blocks) row.add((client.player.canHarvestBlock(block) ? "" : "!") + client.player.inventory.getStrVsBlock(block));
        return row.toString();
    }
}
