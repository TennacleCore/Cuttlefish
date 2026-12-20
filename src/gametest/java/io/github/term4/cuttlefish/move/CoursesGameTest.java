package io.github.term4.cuttlefish.move;

import io.github.term4.cuttlefish.check.Checks;
import io.github.term4.cuttlefish.legacy.Body;
import io.github.term4.cuttlefish.legacy.Course;
import io.github.term4.cuttlefish.legacy.Course.Step;
import io.github.term4.cuttlefish.legacy.Keys;
import io.github.term4.cuttlefish.legacy.Teleport;
import io.github.term4.cuttlefish.rule.Rule;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

/** The recorded 1.8.9 courses, walked by the real player with every movement rule on. */
public final class CoursesGameTest implements FabricClientGameTest {

    private static final Identifier SPEED = Identifier.withDefaultNamespace("effect.speed");
    private static final Set<Rule> MOVEMENT = EnumSet.of(Rule.BED_BOUNCE_OFF, Rule.BUBBLE_COLUMN_OFF, Rule.ENTITY_PUSH_OFF, Rule.HONEY_OFF, Rule.LEGACY_BLOCKS,
            Rule.LEGACY_CLIMBING, Rule.LEGACY_COLLISION, Rule.LEGACY_FLIGHT, Rule.LEGACY_FLUIDS, Rule.LEGACY_FRICTION, Rule.LEGACY_INPUT, Rule.LEGACY_JUMP,
            Rule.LEGACY_MOMENTUM, Rule.LEGACY_MOVE_PACKETS, Rule.LEGACY_SLIME, Rule.LEGACY_SNEAK_HEIGHT, Rule.LEGACY_SOUL_SAND, Rule.LEGACY_SPRINT, Rule.SNEAK_EDGE);
    /** No course meets these, or they change no step. */
    private static final Set<Rule> UNSEEN = EnumSet.of(Rule.BUBBLE_COLUMN_OFF, Rule.ENTITY_PUSH_OFF, Rule.HONEY_OFF,
            Rule.LEGACY_FLIGHT, Rule.LEGACY_MOVE_PACKETS, Rule.LEGACY_SNEAK_HEIGHT);

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Checks.runs("Courses")) return;
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("gamemode creative @a");
            world.getServer().runCommand("tp @a 0.5 64 0.5");
            context.waitTicks(40);
            context.runOnClient(client -> recordSends(client.player.connection.getConnection()));
            List<String> wrong = context.computeOnClient(client -> walkAll(client, MOVEMENT));
            if (!wrong.isEmpty()) throw new AssertionError(wrong.size() + " courses differ\n" + String.join("\n", wrong));
            context.waitTicks(5);
            packets();

            List<String> flights = context.computeOnClient(client -> HookFlights.all(client, Rule.LEGACY_HOOK_PHYSICS, Rule.LEGACY_BLOCKS));
            if (!flights.isEmpty()) throw new AssertionError(flights.size() + " hooks differ\n" + String.join("\n", flights));
            if (context.computeOnClient(client -> HookFlights.all(client, Rule.LEGACY_BLOCKS)).isEmpty()) throw new AssertionError("no hook needs " + Rule.LEGACY_HOOK_PHYSICS.id());

            for (Rule rule : EnumSet.complementOf(EnumSet.copyOf(UNSEEN))) {
                if (!MOVEMENT.contains(rule)) continue;
                Set<Rule> others = EnumSet.copyOf(MOVEMENT);
                others.remove(rule);
                List<String> differ = context.computeOnClient(client -> walkAll(client, others));
                if (differ.isEmpty()) throw new AssertionError("no course needs " + rule.id());
                for (String each : differ) if (each.contains("NaN")) throw new AssertionError("nowhere without " + rule.id() + "\n" + each);
                context.waitTicks(2);
            }
        }
    }

    private List<String> walkAll(Minecraft client, Set<Rule> rules) {
        Map<String, Map<String, Double>> wanted = new HashMap<>();
        for (Rule rule : rules) wanted.put(rule.id(), Map.of());
        Rule.set(wanted);
        client.player.refreshDimensions();
        List<String> wrong = new ArrayList<>();
        try (Stream<Path> files = Files.list(Path.of(System.getProperty("cuttlefish.courses")))) {
            for (Path file : files.sorted().toList()) {
                String name = file.getFileName().toString().replace(".json", "");
                String difference = walk(client, name, Course.read(file), Course.recorded(name));
                if (difference != null) wrong.add(difference);
            }
        } catch (IOException e) {
            throw new AssertionError(e);
        } finally {
            Rule.set(Map.of());
        }
        return wrong;
    }

    /** Null if every tick is the recorded one. */
    private String walk(Minecraft client, String name, Course course, List<String> recorded) {
        LocalPlayer player = client.player;
        int first = recorded.indexOf("") + 2;
        Map<BlockPos, BlockState> before = new HashMap<>();
        Set<String> later = new HashSet<>();
        for (Step step : course.steps) if (step.set != null) later.add(step.set);
        List<String> lines = recorded.subList(1, first - 2).stream().map(line -> line.split(" \\| ")[0]).filter(line -> !later.contains(line)).toList();

        rest(client);
        lines.forEach(line -> place(client, line, before));
        connect(client, before.keySet());
        start(player, course);
        mark(client, name);

        int line = first;
        try {
            for (Step step : course.steps) {
                if (step.yaw != null) player.setYRot(step.yaw);
                if (step.pitch != null) player.setXRot(step.pitch);
                if (step.food != null) player.getFoodData().setFoodLevel(step.food);
                if (step.set != null) place(client, step.set, before);
                if (step.use != null) use(player, step.use);
                if (step.velocity != null) player.setDeltaMovement(step.velocity[0] / 8000.0, step.velocity[1] / 8000.0, step.velocity[2] / 8000.0);
                if (step.teleport != null) teleport(player, step);
                hold(client.options, step.held());
                for (int i = 0; i < step.ticks; i++) {
                    player.setYRot(player.getYRot() + step.turn);
                    tick(player);
                    String expected = expected(recorded.get(line)), actual = state(player);
                    if (!expected.equals(actual)) {
                        return name + " tick " + (line - first) + " (" + step.keys + ")\n  after " + (line == first ? "the start" : expected(recorded.get(line - 1)))
                                + "\n  1.8.9 " + expected + "\n  ours  " + actual;
                    }
                    line++;
                }
            }
            return null;
        } finally {
            mark(client, "");
            before.forEach((pos, state) -> client.level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        }
    }

    /** What 1.8.9 sent about its movement, against what we sent. */
    private void packets() {
        List<String> wrong = new ArrayList<>();
        for (int at = 0; at < sent.size(); at++) {
            if (!sent.get(at).startsWith("> ") || sent.get(at).equals("> ")) continue;
            String name = sent.get(at).substring(2);
            List<String> ours = sent.subList(at + 1, at + 1 + sent.subList(at + 1, sent.size()).indexOf("> "));
            List<String> theirs = new ArrayList<>();
            try {
                List<String> recorded = Course.recorded(name);
                for (String line : recorded.subList(recorded.indexOf("") + 2, recorded.size())) {
                    List<String> packets = new ArrayList<>(List.of(line.substring(line.lastIndexOf(" | ") + 3).split(" ")));
                    // sneaking is an input packet now, and a teleport is answered by one of its own
                    packets.removeIf(packet -> packet.endsWith("_sneaking") || packet.equals("abilities"));
                    if (packets.size() > 1 && packets.getFirst().equals("position_look")) packets.removeFirst();
                    theirs.addAll(packets);
                }
            } catch (IOException e) {
                throw new AssertionError(e);
            }
            int same = 0;
            while (same < Math.min(ours.size(), theirs.size()) && ours.get(same).equals(theirs.get(same))) same++;
            if (same < Math.max(ours.size(), theirs.size())) {
                wrong.add(name + " packet " + same + " of " + theirs.size() + "\n  1.8.9 " + theirs.subList(Math.max(0, same - 3), Math.min(same + 5, theirs.size()))
                        + "\n  ours  " + ours.subList(Math.max(0, same - 3), Math.min(same + 5, ours.size())));
            }
        }
        if (!wrong.isEmpty()) throw new AssertionError(wrong.size() + " courses send differently\n" + String.join("\n", wrong));
    }

    private void mark(Minecraft client, String name) { Checks.channel(client.player.connection.getConnection()).eventLoop().execute(() -> sent.add("> " + name)); }

    private void recordSends(Connection connection) {
        Checks.channel(connection).pipeline().addLast(new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext ctx, Object message, ChannelPromise promise) throws Exception {
                String name = switch (message) {
                    case ServerboundMovePlayerPacket.PosRot ignored -> "position_look";
                    case ServerboundMovePlayerPacket.Pos ignored -> "position";
                    case ServerboundMovePlayerPacket.Rot ignored -> "look";
                    case ServerboundMovePlayerPacket.StatusOnly ignored -> "idle";
                    case ServerboundPlayerCommandPacket command -> command.getAction().name().toLowerCase();
                    default -> null;
                };
                // kept from the server, which kicks for two positions in a tick
                if (name != null) sent.add(name);
                super.write(ctx, name == null ? message : ServerboundClientTickEndPacket.INSTANCE, promise);
            }
        });
    }

    private static void tick(LocalPlayer player) {
        player.setOldPosAndRot();
        player.tick();
        //? if >=26.3
        player.sendChanges();
    }

    /** Lets go of everything long enough for every timer to run out. */
    private static void rest(Minecraft client) {
        LocalPlayer player = client.player;
        hold(client.options, new Keys(false, false, false, false, false, false, false));
        use(player, false);
        player.setSprinting(false);
        player.setYRot(0);
        player.setXRot(0);
        player.getAbilities().flying = false;
        player.getAbilities().mayfly = false;
        for (int i = 0; i < 25; i++) {
            player.setPos(0.5, 100, 0.5);
            player.setDeltaMovement(0, 0, 0);
            tick(player);
        }
    }

    private static void start(LocalPlayer player, Course course) {
        player.setPos(course.start[0], course.start[1], course.start[2]);
        player.setYRot((float) course.start[3]);
        player.setXRot((float) course.start[4]);
        player.setDeltaMovement(0, 0, 0);
        player.setOnGround(false);
        player.horizontalCollision = false;
        player.getFoodData().setFoodLevel(course.food);
        player.getAbilities().mayfly = course.flight;
        player.removeEffectNoUpdate(MobEffects.JUMP_BOOST);
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        speed.removeModifier(SPEED);
        if (course.effects.containsKey("jump_boost")) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 100000, course.effects.get("jump_boost")));
        }
        if (course.effects.containsKey("speed")) {
            double bonus = 0.20000000298023224 * (course.effects.get("speed") + 1);
            speed.addTransientModifier(new AttributeModifier(SPEED, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void use(LocalPlayer player, boolean using) {
        if (using) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
            player.startUsingItem(InteractionHand.MAIN_HAND);
        } else {
            player.stopUsingItem();
        }
    }

    private static void teleport(LocalPlayer player, Step step) {
        Body b = new Body();
        b.place(player.getX(), player.getY(), player.getZ());
        b.yaw = player.getYRot();
        b.motionX = player.getDeltaMovement().x;
        b.motionY = player.getDeltaMovement().y;
        b.motionZ = player.getDeltaMovement().z;
        Teleport.apply(b, step.teleport, step.relative);
        player.setPos(b.x, b.y, b.z);
        player.setYRot(b.yaw);
        player.setDeltaMovement(b.motionX, b.motionY, b.motionZ);
    }

    private static void hold(Options options, Keys keys) {
        options.keyUp.setDown(keys.forward());
        options.keyDown.setDown(keys.back());
        options.keyLeft.setDown(keys.left());
        options.keyRight.setDown(keys.right());
        options.keyJump.setDown(keys.jump());
        options.keyShift.setDown(keys.sneak());
        options.keySprint.setDown(keys.sprint());
    }

    // without the fall distance, which newer versions count elsewhere
    private static String expected(String line) { return unsigned(line.substring(0, line.lastIndexOf(' ', line.lastIndexOf(" | ") - 1))); }

    static String unsigned(String line) { return line.replaceAll("(?<= )-0\\.0(?= )", "0.0"); }

    private static String state(LocalPlayer p) {
        var motion = p.getDeltaMovement();
        return unsigned(p.getX() + " " + p.getY() + " " + p.getZ() + " | " + motion.x + " " + motion.y + " " + motion.z + " | " + (p.onGround() ? 1 : 0) + " "
                + (p.horizontalCollision ? 1 : 0) + " " + (p.isSprinting() ? 1 : 0) + " " + (p.isShiftKeyDown() ? 1 : 0));
    }

    static void place(Minecraft client, String line, Map<BlockPos, BlockState> before) {
        String[] part = line.split(" ");
        int[] at = new int[6];
        for (int i = 0; i < 6; i++) at[i] = Integer.parseInt(part[part.length == 4 ? i % 3 + 1 : i + 1]);
        BlockState state = LegacyBlocks.state(part[0]);
        for (BlockPos pos : BlockPos.betweenClosed(at[0], at[1], at[2], at[3], at[4], at[5])) {
            BlockPos kept = pos.immutable();
            before.putIfAbsent(kept, client.level.getBlockState(kept));
            client.level.setBlock(kept, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void connect(Minecraft client, Set<BlockPos> placed) {
        for (BlockPos pos : placed) {
            BlockState state = client.level.getBlockState(pos);
            if (!LegacyBlocks.joins(state)) continue;
            client.level.setBlock(pos, Block.updateFromNeighbourShapes(state, client.level, pos), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
