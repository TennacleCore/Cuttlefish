package io.github.term4.cuttlefish.check;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** How far one tick gets with each of 1.8's tools on each of its blocks, against what 1.8.9 said. */
public final class MiningChecks extends Checks {

    /** Some of the 1.8 names that changed. */
    private static final Map<String, String> RENAMED = Map.of("planks", "oak_planks", "web", "cobweb", "leaves", "oak_leaves", "wool", "red_wool",
            "monster_egg", "infested_stone", "bed", "red_bed", "wooden_button", "oak_button",
            "snow", "snow_block", "stone_stairs", "cobblestone_stairs");

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    protected void run() {
        server("gamemode survival @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("tp @a 0.5 100 0.5 0 90");
        context.waitTicks(20);
        atLeast("modern numbers off 1.8's", 50, wrong());
        rules("legacy_mining");
        equal("legacy_mining numbers off 1.8's", 0, wrong());
        near("legacy_mining fatigue 3", 0.0027 / 1.5 / 100, progress(2));
        near("legacy_mining fatigue 4", 8.1E-4 / 1.5 / 100, progress(3));
        worn();
        server("clear @a");
        server("gamemode creative @a");
    }

    private double progress(int fatigue) {
        // too small for near() as it is
        return player(p -> {
            p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 100, fatigue));
            double progress = of(p, Blocks.STONE);
            p.removeEffect(MobEffects.MINING_FATIGUE);
            return progress;
        });
    }

    private static float of(LocalPlayer player, Block block) {
        return block.defaultBlockState().getDestroyProgress(player, player.level(), BlockPos.containing(player.position()).below());
    }

    private int wrong() {
        List<String> lines;
        try (var in = MiningChecks.class.getResourceAsStream("/legacy/mining.txt")) {
            lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().skip(1).toList();
        } catch (IOException e) {
            throw new AssertionError(e);
        }
        List<String[]> blocks = lines.stream().filter(line -> !line.contains(" | ")).map(line -> line.split(" ")).toList();
        int wrong = 0;
        for (String line : lines.stream().filter(l -> l.contains(" | ")).toList()) {
            String[] part = line.split(" \\| "), numbers = part[1].split(" ");
            for (String tool : part[0].equals("hand") ? new String[]{"stick"} : part[0].split(",")) {
                wrong += player(p -> {
                    ItemStack before = p.getMainHandItem();
                    p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(tool))));
                    int off = 0;
                    for (int i = 0; i < blocks.size(); i++) {
                        String name = blocks.get(i)[0].replace("minecraft:", "");
                        Block block = BuiltInRegistries.BLOCK.getOptional(Identifier.withDefaultNamespace(RENAMED.getOrDefault(name, name))).orElse(null);
                        if (block == null) continue;
                        float hardness = Float.parseFloat(blocks.get(i)[2]), speed = Float.parseFloat(numbers[i].replace("!", ""));
                        float legacy = hardness < 0 ? 0 : speed / hardness / (numbers[i].startsWith("!") ? 100 : 30);
                        if (legacy != of(p, block)) off++;
                    }
                    p.setItemSlot(EquipmentSlot.MAINHAND, before);
                    return off;
                });
            }
        }
        return wrong;
    }

    /** The tool wears halfway through a dig. */
    private void worn() {
        listen(packet -> {
            if (packet instanceof ServerboundPlayerActionPacket action) sent.add(action.getAction().name());
        });
        rules();
        equal("modern dig with a wearing tool", List.of("START_DESTROY_BLOCK", "ABORT_DESTROY_BLOCK", "START_DESTROY_BLOCK"), dig());
        List<String> whole = List.of("START_DESTROY_BLOCK");
        //? if >=26.3
        equal("modern dig through a teleport", List.of("START_DESTROY_BLOCK", "ABORT_DESTROY_BLOCK"), dig(MiningChecks::teleported));
        rules("legacy_mining");
        equal("legacy_mining with a wearing tool", whole, dig());
        equal("legacy_mining through a teleport", whole, dig(MiningChecks::teleported));
        rules();
    }

    private List<String> dig() { return dig(MiningChecks::wear); }

    private void teleported() {
        server("tp @a 0.5 100 0.5 0 90");
    }

    private void wear() {
        player(p -> {
            ItemStack worn = new ItemStack(Items.WOODEN_SHOVEL);
            worn.set(DataComponents.DAMAGE, 5);
            p.setItemSlot(EquipmentSlot.MAINHAND, worn);
            return null;
        });
    }

    private List<String> dig(Consumer<MiningChecks> halfway) {
        server("item replace entity @a weapon.mainhand with wooden_shovel");
        context.waitTicks(10);
        sent.clear();
        context.getInput().holdKey(o -> o.keyAttack);
        context.waitTicks(5);
        halfway.accept(this);
        context.waitTicks(5);
        List<String> digging = new ArrayList<>(sent);
        context.getInput().releaseKey(o -> o.keyAttack);
        context.waitTicks(5);
        return digging;
    }
}
