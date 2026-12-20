package io.github.term4.cuttlefish.check;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

import java.util.function.Function;

/** Blocks and crowds that mean nothing to a 1.8 player: with the rule on, the same as a plain one to the last bit. */
public final class BlockChecks extends Checks {

    @Override
    protected void run() {
        server("gamemode survival @a");
        server("effect give @a resistance infinite 4 true");
        honey();
        bubbles();
        crowd();
        server("effect clear @a");
        server("gamemode creative @a");
    }

    private void honey() {
        double walked = walk("stone"), jumped = jump("stone"), fell = slide("stone");
        differs("modern walk on honey", walked, walk("honey_block"));
        differs("modern jump off honey", jumped, jump("honey_block"));
        differs("modern fall along honey", fell, slide("honey_block"));
        rules("honey_off");
        same("honey_off walk", walked, walk("honey_block"));
        same("honey_off jump", jumped, jump("honey_block"));
        same("honey_off fall", fell, slide("honey_block"));
        rules();
        server("fill -8 99 -8 8 112 12 air");
    }

    private double walk(String floor) {
        server("fill -2 99 -2 2 99 12 " + floor);
        stand("0.5 100 0.5 0 0");
        double from = player(p -> p.getZ());
        during(15, o -> o.keyUp);
        return player(p -> p.getZ()) - from;
    }

    private double jump(String floor) {
        server("fill -2 99 -2 2 99 12 " + floor);
        stand("0.5 100 0.5 0 0");
        double from = player(p -> p.getY());
        during(5, o -> o.keyJump);
        return player(p -> p.getY()) - from;
    }

    private double slide(String wall) {
        server("fill -2 99 -2 2 99 2 stone");
        server("fill 0 100 1 0 112 1 " + wall);
        server("tp @a 0.5 111 0.69 0 0");
        context.waitTicks(1);
        during(14, o -> o.keyUp);
        double y = player(p -> p.getDeltaMovement().y);
        server("fill 0 100 1 0 112 1 air");
        return y;
    }

    private void bubbles() {
        double still = sink("stone");
        differs("modern bubble column", still, sink("soul_sand"));
        rules("bubble_column_off");
        same("bubble_column_off", still, sink("soul_sand"));
        rules();
        server("fill -1 99 -1 1 108 1 air");
    }

    private double sink(String floor) {
        server("fill -1 99 -1 1 108 1 glass");
        server("setblock 0 99 0 " + floor);
        server("fill 0 100 0 0 108 0 water");
        // the column grows upward over a few ticks
        context.waitTicks(25);
        server("tp @a 0.5 104 0.5 0 0");
        context.waitTicks(10);
        return player(p -> p.getDeltaMovement().y);
    }

    private void crowd() {
        server("fill -4 99 -4 4 99 4 stone");
        rules("entity_push_off");
        same("entity_push_off", 0, shoved());
        rules();
        differs("modern crowd", 0, shoved());
    }

    private double shoved() {
        stand("0.5 100 0.5 0 0");
        server("summon pig 0.6 100 0.5 {NoAI:1b,Silent:1b}");
        context.waitTicks(15);
        double x = player(p -> p.getX()) - 0.5;
        server("kill @e[type=pig]");
        context.waitTicks(5);
        return x;
    }

    private void stand(String where) {
        server("tp @a " + where);
        context.waitTicks(8);
    }

    private void during(int ticks, Function<Options, KeyMapping> key) {
        context.getInput().holdKey(key);
        context.waitTicks(ticks);
        context.getInput().releaseKey(key);
    }

    private static void same(String what, double plain, double actual) {
        if (Math.abs(plain - actual) > 1e-9) fail(what + ": " + actual + " instead of " + plain);
    }

    private static void differs(String what, double plain, double actual) {
        if (Math.abs(plain - actual) < 0.01) fail(what + " makes no difference: " + actual);
    }
}
