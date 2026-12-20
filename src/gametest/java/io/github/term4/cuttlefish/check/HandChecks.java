package io.github.term4.cuttlefish.check;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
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

    private boolean swings(String item) {
        server("item replace entity @a weapon.mainhand with " + item);
        context.waitTicks(10);
        press(o -> o.keyUse);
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
        equal("offhand_off slot", false, slot());
        equal("offhand_off swap key", List.of(), packets(o -> o.keySwapOffhand));
        server("clear @a");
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

    private boolean slot() { return player(p -> p.inventoryMenu.slots.get(OFFHAND_SLOT).isActive()); }

    private List<String> packets(Function<Options, KeyMapping> key) {
        context.waitTicks(5);
        sent.clear();
        press(key);
        context.waitTicks(3);
        return List.copyOf(sent);
    }
}
