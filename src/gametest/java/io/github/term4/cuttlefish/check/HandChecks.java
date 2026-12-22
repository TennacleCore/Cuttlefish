package io.github.term4.cuttlefish.check;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

public final class HandChecks extends Checks {

    private static final int OFFHAND_SLOT = 45;

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    protected void run() {
        server("gamemode survival @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(20);
        swing();
        offhand();
        endsUse();
        drops();
        clicksAnEntity();
        swapsArmor();
        server("gamemode creative @a");
    }

    private void swing() {
        for (String item : List.of("snowball", "splash_potion")) {
            rules();
            equal("modern swing of a thrown " + item, true, swings(item));
            rules("throw_swing_off");
            equal("throw_swing_off of " + item, false, swings(item));
        }
        equal("a fishing rod still swings", true, swings("fishing_rod"));
        server("clear @a");
        server("kill @e[type=!player]");
        rules();
    }

    private boolean swings(String item) { return swings(item, o -> o.keyUse); }

    private boolean swings(String item, Function<Options, KeyMapping> key) {
        server("item replace entity @a weapon.mainhand with " + item);
        context.waitTicks(10);
        press(key);
        boolean swung = false;
        for (int i = 0; i < 4; i++) {
            //? if >=26.3 {
            swung |= player(LocalPlayer::isSwinging);
            //?} else {
            /*swung |= player(p -> p.getAttackAnim(1) > 0);
            *///?}
            context.waitTick();
        }
        return swung;
    }

    private void offhand() {
        listen(packet -> {
            if (packet instanceof ServerboundPlayerActionPacket action && action.getAction().name().startsWith("SWAP_ITEM")) sent.add("swap");
            if (packet instanceof ServerboundUseItemOnPacket) sent.add("click");
        });
        server("item replace entity @a weapon.offhand with shield");
        context.waitTicks(5);
        equal("modern shield", true, usesShield());
        equal("modern offhand slot", true, slot());
        equal("modern swap key", List.of("swap"), packets(o -> o.keySwapOffhand));
        server("clear @a");
        server("item replace entity @a weapon.offhand with shield");
        rules("offhand_off");
        equal("offhand_off shield", false, usesShield());
        equal("offhand_off item", true, player(p -> p.getOffhandItem().isEmpty()));
        equal("offhand_off slot holding a shield", true, slot());
        equal("offhand_off takes nothing in", false, player(p -> p.inventoryMenu.slots.get(OFFHAND_SLOT).mayPlace(new ItemStack(Items.SHIELD))));
        equal("offhand_off swap key", List.of(), packets(o -> o.keySwapOffhand));
        server("clear @a");
        context.waitTicks(5);
        equal("offhand_off slot", false, slot());
        context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
        context.waitForScreen(InventoryScreen.class);
        shot("hands", "offhand-off-inventory");
        context.setScreen(() -> null);
        rules();

        server("tp @a 0.5 100 0.5 0 90");
        context.waitTicks(10);
        equal("modern empty hands on a block", List.of("click", "click"), packets(o -> o.keyUse));
        rules("offhand_off");
        equal("offhand_off empty hand on a block", List.of("click"), packets(o -> o.keyUse));
        rules();
        server("tp @a 0.5 100 0.5 0 0");
    }

    private boolean usesShield() {
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(3);
        boolean uses = player(LocalPlayer::isUsingItem);
        context.getInput().releaseKey(o -> o.keyUse);
        context.waitTicks(3);
        return uses;
    }

    /** What the server does to a use 10 ticks old: a new stack of the same item, or only its flag. */
    private void endsUse() {
        atLeast("modern use, its stack sent again", 13, used(() -> server("item replace entity @a weapon.mainhand with shield[damage=5]")));
        atMost("modern use the server ended", 9, used(this::serverEnds));
        rules("legacy_item_use");
        atMost("legacy_item_use, its stack sent again", 9, used(() -> server("item replace entity @a weapon.mainhand with shield[damage=5]")));
        atLeast("legacy_item_use the server ended", 13, used(this::serverEnds));
        rules();
        server("clear @a");
    }

    private void drops() {
        equal("modern swing of a drop", true, swings("stone 5", o -> o.keyDrop));
        equal("modern drop leaves the hand", 4, player(p -> p.getMainHandItem().getCount()));
        rules("drop_swing_off");
        equal("drop_swing_off", false, swings("stone 5", o -> o.keyDrop));
        equal("drop_swing_off leaves the hand", 4, player(p -> p.getMainHandItem().getCount()));
        rules("legacy_drop");
        equal("legacy_drop still swings", true, swings("stone 5", o -> o.keyDrop));
        equal("legacy_drop waits for the server", 5, player(p -> p.getMainHandItem().getCount()));
        rules();
        server("kill @e[type=item]");
        server("clear @a");
    }

    // the client's half alone: this server swaps whatever the client thinks
    private void swapsArmor() {
        rules("armor_swap_off");
        equal("armor_swap_off fills an empty slot", true, equips(ItemStack.EMPTY));
        equal("armor_swap_off", false, equips(new ItemStack(Items.IRON_CHESTPLATE)));
        rules();
        equal("modern armor swap", true, equips(new ItemStack(Items.IRON_CHESTPLATE)));
        server("clear @a");
        context.waitTicks(5);
    }

    private boolean equips(ItemStack worn) {
        return player(p -> {
            p.setItemSlot(EquipmentSlot.CHEST, worn);
            ItemStack held = new ItemStack(Items.DIAMOND_CHESTPLATE);
            held.get(DataComponents.EQUIPPABLE).swapWithEquipmentSlot(held, p);
            boolean on = p.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE);
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            return on;
        });
    }

    private void clicksAnEntity() {
        for (String rule : List.of("", "entity_use_swing_off")) {
            if (!rule.isEmpty()) rules(rule);
            equal("swing at a cow with a bucket " + rule, rule.isEmpty(), swingsAt("cow", "bucket"));
            equal("swing at a creeper with flint and steel " + rule, true, swingsAt("creeper", "flint_and_steel"));
        }
        rules();
        server("clear @a");
    }

    private boolean swingsAt(String entity, String item) {
        server("summon " + entity + " 0.5 100 2.3 {NoAI:1b,Silent:1b,Tags:[\"clicked\"]}");
        server("tp @a 0.5 100 0.5 0 30");
        boolean swung = swings(item);
        server("tp @e[tag=clicked] 0 -500 0");
        context.waitTicks(5);
        return swung;
    }

    private void serverEnds() {
        world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().stopUsingItem());
    }

    private int used(Runnable change) {
        server("item replace entity @a weapon.mainhand with shield");
        context.waitTicks(10);
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(11);
        change.run();
        context.waitTicks(4);
        int ticks = player(LocalPlayer::getTicksUsingItem);
        context.getInput().releaseKey(o -> o.keyUse);
        context.waitTicks(5);
        return ticks;
    }

    private boolean slot() { return player(p -> p.inventoryMenu.slots.get(OFFHAND_SLOT).isActive()); }

    private List<String> packets(Function<Options, KeyMapping> key) {
        context.waitTicks(5);
        sent.clear();
        press(key);
        context.waitTicks(3);
        return List.copyOf(sent);
    }
}
