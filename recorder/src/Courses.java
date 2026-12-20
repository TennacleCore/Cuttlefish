import com.google.gson.Gson;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** Runs each course in recorder/courses through the 1.8.9 player and writes every tick down. */
final class Courses {

    /** {@code blocks}: "name:meta x y z" or "name:meta x1 y1 z1 x2 y2 z2". {@code start}: x y z yaw pitch. */
    static final class Course {
        List<String> blocks;
        double[] start;
        int food = 20;
        boolean flight;
        Map<String, Integer> effects = Map.of();
        List<Step> steps;
    }

    /** What happens before the first tick of the step, then the keys held for all of it. */
    static final class Step {
        int ticks = 1;
        String keys = "";
        Float yaw;
        Float pitch;
        float turn;
        /** In 1/8000 block per tick, as the packet has it. */
        int[] velocity;
        /** x y z, then yaw and pitch if it turns the player. */
        double[] teleport;
        /** The parts of the teleport added to what the player has. */
        List<S08PacketPlayerPosLook.EnumFlags> relative = List.of();
        Integer food;
        String set;
        /** Draws a bow, or lets go of it. */
        Boolean use;
    }

    private Courses() {}

    static void run(Path courses, Path out) throws ReflectiveOperationException, IOException {
        List<Path> files;
        try (Stream<Path> list = Files.list(courses)) {
            files = list.filter(file -> file.toString().endsWith(".json")).sorted().toList();
        }
        for (Path file : files) {
            Course course = new Gson().fromJson(Files.readString(file), Course.class);
            String name = file.getFileName().toString().replace(".json", ".txt");
            List<String> ticks = run(course);
            Files.writeString(out.resolve(name), "# blocks | collision boxes, in sixteenths\n" + String.join("\n", blocks(course)) + "\n\n# x y z | motion x y z | ground collided sprint sneak fall | packets\n" + String.join("\n", ticks) + "\n");
            System.out.println(name + ": " + ticks.size() + " ticks, ends at " + ticks.getLast());
        }
    }

    private static List<String> run(Course course) throws ReflectiveOperationException {
        Client client = new Client();
        var player = client.player;
        course.blocks.forEach(line -> place(client, line));
        player.setLocationAndAngles(course.start[0], course.start[1], course.start[2], (float) course.start[3], (float) course.start[4]);
        player.getFoodStats().setFoodLevel(course.food);
        player.capabilities.allowFlying = course.flight;
        course.effects.forEach((name, level) -> {
            Potion effect = Potion.getPotionFromResourceLocation(name);
            player.addPotionEffect(new PotionEffect(effect.id, 100000, level));
            // the server's part: a client is told the speed, not left to work it out
            effect.applyAttributesModifiersToEntity(player, player.getAttributeMap(), level);
        });
        client.world.spawnEntityInWorld(player);

        List<String> ticks = new ArrayList<>();
        for (Step step : course.steps) {
            if (step.yaw != null) player.rotationYaw = step.yaw;
            if (step.pitch != null) player.rotationPitch = step.pitch;
            if (step.food != null) player.getFoodStats().setFoodLevel(step.food);
            if (step.set != null) place(client, step.set);
            if (step.velocity != null) player.setVelocity(step.velocity[0] / 8000.0, step.velocity[1] / 8000.0, step.velocity[2] / 8000.0);
            client.sent.clear();
            if (step.teleport != null) client.handler.handlePlayerPosLook(teleport(step, player));
            if (step.use != null) {
                player.inventory.mainInventory[0] = new ItemStack(Items.bow);
                if (step.use) player.setItemInUse(player.inventory.mainInventory[0], 72000);
                else player.clearItemInUse();
            }
            hold(client, step.keys);
            for (int i = 0; i < step.ticks; i++) {
                player.rotationYaw += step.turn;
                client.world.updateEntity(player);
                ticks.add(line(client));
                client.sent.clear();
            }
        }
        return ticks;
    }

    private static S08PacketPlayerPosLook teleport(Step step, EntityPlayerSP player) {
        double[] to = step.teleport;
        boolean turns = to.length == 5;
        return new S08PacketPlayerPosLook(to[0], to[1], to[2], turns ? (float) to[3] : player.rotationYaw, turns ? (float) to[4] : player.rotationPitch,
                Set.copyOf(step.relative));
    }

    /** Every line the course places, or each of its blocks if they come out different. */
    private static List<String> blocks(Course course) throws ReflectiveOperationException {
        Client client = new Client();
        List<String> lines = new ArrayList<>(course.blocks);
        lines.forEach(line -> place(client, line));
        for (Step step : course.steps) {
            if (step.set == null) continue;
            place(client, step.set);
            lines.add(step.set);
        }
        List<String> out = new ArrayList<>();
        for (String line : lines) {
            Map<BlockPos, String> boxes = new LinkedHashMap<>();
            each(line, pos -> boxes.put(pos, Shapes.collision(client, pos)));
            if (Set.copyOf(boxes.values()).size() == 1) out.add(line + " | " + boxes.values().iterator().next());
            else boxes.forEach((pos, text) -> out.add(line.split(" ")[0] + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " | " + text));
        }
        return out;
    }

    private static String line(Client client) {
        var p = client.player;
        return p.posX + " " + p.posY + " " + p.posZ + " | " + p.motionX + " " + p.motionY + " " + p.motionZ + " | "
                + (p.onGround ? 1 : 0) + " " + (p.isCollidedHorizontally ? 1 : 0) + " " + (p.isSprinting() ? 1 : 0) + " " + (p.isSneaking() ? 1 : 0) + " "
                + p.fallDistance + " | " + String.join(" ", client.sent.stream().map(Courses::packet).toList());
    }

    private static String packet(Packet<?> packet) {
        if (packet instanceof C0BPacketEntityAction action) return action.getAction().name().toLowerCase();
        if (packet instanceof C03PacketPlayer.C06PacketPlayerPosLook) return "position_look";
        if (packet instanceof C03PacketPlayer.C04PacketPlayerPosition) return "position";
        if (packet instanceof C03PacketPlayer.C05PacketPlayerLook) return "look";
        if (packet instanceof C03PacketPlayer) return "idle";
        if (packet instanceof C13PacketPlayerAbilities) return "abilities";
        return packet.getClass().getSimpleName();
    }

    private static void hold(Client client, String keys) {
        List<String> held = List.of(keys.split(" "));
        var settings = client.settings;
        Map<String, KeyBinding> names = Map.of("w", settings.keyBindForward, "a", settings.keyBindLeft, "s", settings.keyBindBack, "d", settings.keyBindRight,
                "jump", settings.keyBindJump, "sneak", settings.keyBindSneak, "sprint", settings.keyBindSprint);
        for (String key : held) if (!key.isEmpty() && !names.containsKey(key)) throw new IllegalArgumentException("no key " + key);
        names.forEach((name, binding) -> KeyBinding.setKeyBindState(binding.getKeyCode(), held.contains(name)));
    }

    private static void place(Client client, String line) {
        String[] block = line.split(" ")[0].split(":");
        var state = Client.state(block[0], block.length > 1 ? Integer.parseInt(block[1]) : 0);
        each(line, pos -> client.world.set(pos, state));
        // an anvil or chest collides as a whole block until one was looked at
        each(line, pos -> state.getBlock().setBlockBoundsBasedOnState(client.world, pos));
    }

    private static void each(String line, Consumer<BlockPos> action) {
        String[] part = line.split(" ");
        int[] at = new int[6];
        for (int i = 0; i < 6; i++) at[i] = Integer.parseInt(part[part.length == 4 ? i % 3 + 1 : i + 1]);
        for (int x = at[0]; x <= at[3]; x++)
            for (int y = at[1]; y <= at[4]; y++)
                for (int z = at[2]; z <= at[5]; z++) action.accept(new BlockPos(x, y, z));
    }
}
