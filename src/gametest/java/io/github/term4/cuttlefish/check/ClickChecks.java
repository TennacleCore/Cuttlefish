package io.github.term4.cuttlefish.check;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** What the client shows before the server answers a right click. */
public final class ClickChecks extends Checks {

    private static final BlockPos AT = new BlockPos(0, 100, 2);

    @Override
    protected void run() {
        server("gamemode creative @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        server("tp @a 0.5 100 0.5 0 45");
        context.waitTicks(20);
        for (boolean legacy : new boolean[]{false, true}) {
            if (legacy) rules("modern_uses_off");
            String what = legacy ? "modern_uses_off " : "modern ";
            equal(what + "axe on a log", !legacy, click("oak_log", new ItemStack(Items.IRON_AXE)));
            equal(what + "shovel on grass", !legacy, click("grass_block", new ItemStack(Items.IRON_SHOVEL)));
            equal(what + "shears on a pumpkin", !legacy, click("pumpkin", new ItemStack(Items.SHEARS)));
            equal(what + "hand on a filled pot", !legacy, click("potted_dandelion", ItemStack.EMPTY));
            equal(what + "hand on redstone", !legacy, click("redstone_wire[north=side,south=side,east=side,west=side]", ItemStack.EMPTY));
            equal(what + "flower in an empty pot", true, click("flower_pot", new ItemStack(Items.DANDELION)));
            equal(what + "hoe on grass", true, click("grass_block", new ItemStack(Items.IRON_HOE)));
            equal(what + "hand on a lever", true, click("lever[face=floor]", ItemStack.EMPTY));
        }
        rules();
        for (boolean legacy : new boolean[]{false, true}) {
            if (legacy) rules("waterlogging_off");
            String what = legacy ? "waterlogging_off " : "modern ";
            equal(what + "bucket on a slab fills it", !legacy, pours());
            equal(what + "slab placed in water holds it", !legacy, placed());
        }
        rules();
        equal("modern creative hit under a fire", "air fire", hitsUnderFire());
        rules("legacy_blocks");
        equal("legacy_blocks creative hit under a fire", "stone air", hitsUnderFire());
        rules();
        server("fill -8 100 -8 8 104 8 air");
        server("clear @a");
    }

    /** Whether the client counts the click as having done something. */
    private boolean click(String block, ItemStack held) {
        // the server's own hand may have picked something up, and put it down
        server("clear @a");
        server("fill 0 100 2 0 101 2 air");
        server("setblock 0 100 2 " + block);
        context.waitTicks(5);
        return context.computeOnClient(client -> {
            client.player.setItemSlot(EquipmentSlot.MAINHAND, held);
            return client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(AT), Direction.UP, AT, false)).consumesAction();
        });
    }

    private String hitsUnderFire() {
        server("setblock 0 100 2 stone");
        server("setblock 0 101 2 fire");
        context.waitTicks(5);
        return context.computeOnClient(client -> {
            client.gameMode.startDestroyBlock(AT, Direction.UP);
            client.gameMode.stopDestroyBlock();
            return name(client.level.getBlockState(AT)) + " " + name(client.level.getBlockState(AT.above()));
        });
    }

    private static String name(BlockState state) { return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath(); }

    private boolean pours() {
        server("setblock 0 100 2 stone_slab[type=bottom]");
        context.waitTicks(5);
        return context.computeOnClient(client -> {
            // the client leaves the block alone, but empties the bucket
            return ((BucketItem) Items.WATER_BUCKET).emptyContents(client.player, client.level, AT, null);
        });
    }

    private boolean placed() {
        server("setblock 0 100 2 water");
        context.waitTicks(5);
        return context.computeOnClient(client -> {
            client.player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SLAB));
            BlockPos floor = AT.below();
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
            BlockState state = client.level.getBlockState(AT);
            if (!state.is(Blocks.STONE_SLAB)) throw new AssertionError("no slab but " + state);
            return state.getValue(BlockStateProperties.WATERLOGGED);
        });
    }
}
