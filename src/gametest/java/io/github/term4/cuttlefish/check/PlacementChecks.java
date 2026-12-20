package io.github.term4.cuttlefish.check;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A floor at y 99, looking straight down at it unless told otherwise. */
public final class PlacementChecks extends Checks {

    private static final List<String> PLACES = List.of("on block"), USES = List.of("use");

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    protected void run() {
        server("gamemode survival @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("tp @a 0.5 100 0.5 0 90");
        listen(packet -> {
            if (packet instanceof ServerboundUseItemOnPacket) sent.add("on block");
            if (packet instanceof ServerboundUseItemPacket) sent.add("use");
        });
        context.waitTicks(20);

        equal("modern stone into itself", PLACES, use("stone"));
        rules("legacy_placement", "offhand_off");
        equal("legacy_placement stone into itself", USES, use("stone"));
        equal("a torch has no box", PLACES, use("torch"));
        equal("what it placed", true, placed("torch"));
        equal("a bed goes into anyone", true, predicts("red_bed"));
        rules();
        equal("modern bed into itself", false, predicts("red_bed"));

        beside();
        rules("legacy_placement", "offhand_off");
        equal("legacy_placement beside itself", true, predicts("stone"));
        gone();
        server("tp @a 0.5 100 0.5 0 0");
        server("clear @a");
        server("gamemode creative @a");
    }

    /** 1.8's lone pane is a cross, and is checked as the box around it: more than the post newer versions have. */
    private void beside() {
        server("tp @a 0.5 100 1.1 180 60");
        context.waitTicks(10);
        rules();
        equal("modern pane against the body", true, predicts("glass_pane"));
        rules("legacy_placement", "offhand_off");
        equal("legacy_placement pane against the body", false, predicts("glass_pane"));
        server("tp @a 0.5 100 2.5 180 50");
        context.waitTicks(10);
    }

    private void gone() {
        equal("a click on a block that is gone", List.of(), click(new BlockPos(0, 102, 0)));
        rules();
        equal("modern click on a block that is gone", PLACES, click(new BlockPos(0, 102, 0)));
    }

    private List<String> click(BlockPos pos) {
        // the click before this one is written on the network thread
        context.waitTicks(3);
        sent.clear();
        context.runOnClient(client -> client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
        context.waitTicks(3);
        return List.copyOf(sent);
    }

    private List<String> use(String item) {
        hold(item);
        sent.clear();
        press(o -> o.keyUse);
        context.waitTicks(3);
        return List.copyOf(sent);
    }

    /** Whether the client itself puts it on the middle block, whatever the server says after. */
    private boolean predicts(String item) {
        hold(item);
        return context.computeOnClient(client -> {
            BlockPos floor = new BlockPos(0, 99, 0);
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
            return !client.level.getBlockState(floor.above()).isAir();
        });
    }

    private void hold(String item) {
        context.waitTicks(3);
        server("setblock 0 100 0 air");
        server("setblock 0 101 0 air");
        server("item replace entity @a weapon.mainhand with " + item);
        context.waitTicks(6);
    }

    private boolean placed(String block) {
        return context.computeOnClient(client -> client.level.getBlockState(new BlockPos(0, 100, 0)).toString().contains(block));
    }
}
