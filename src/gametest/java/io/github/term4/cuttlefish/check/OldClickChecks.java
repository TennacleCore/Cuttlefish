package io.github.term4.cuttlefish.check;

import java.util.List;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.harness.MissTimeAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

import java.util.function.Function;

/** 1.7's clicks: a use while mining, mining while using, and no wait after a swing at nothing. */
public final class OldClickChecks extends Checks {

    @Override
    protected void run() {
        server("gamemode survival @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        server("setblock 0 100 2 obsidian");
        server("tp @a 0.5 100 0.5 0 45");
        server("item replace entity @a weapon.mainhand with bow");
        server("give @a arrow 64");
        context.waitTicks(20);
        equal("modern use while mining", false, second(o -> o.keyAttack, o -> o.keyUse, () -> player(p -> p.isUsingItem())));
        rules("left_click_item_use");
        equal("left_click_item_use", true, second(o -> o.keyAttack, o -> o.keyUse, () -> player(p -> p.isUsingItem())));
        rules();
        equal("modern mining while using", false, second(o -> o.keyUse, o -> o.keyAttack, this::mining));
        rules("mining_item_use");
        equal("mining_item_use", true, second(o -> o.keyUse, o -> o.keyAttack, this::mining));
        rules();

        context.runOnClient(client -> Setting.DIG_USE.set("1.7"));
        equal("dig look: right click while mining uses and stops mining", List.of(true, false),
                second(o -> o.keyAttack, o -> o.keyUse, () -> List.of(player(p -> p.isUsingItem()), mining())));
        equal("dig look: digging while using only swings", List.of(true, false, true),
                second(o -> o.keyUse, o -> o.keyAttack, () -> List.of(player(p -> p.isUsingItem()), mining(), swinging())));
        context.runOnClient(client -> Setting.DIG_USE.set("modern"));

        server("tp @a 0.5 100 0.5 0 -90");
        context.waitTicks(10);
        equal("modern wait after a miss", true, missWait() > 0);
        rules("miss_penalty");
        equal("miss_penalty", false, missWait() > 0);
        rules();
        server("clear @a");
        server("setblock 0 100 2 air");
        server("gamemode creative @a");
    }

    /** Holds {@code first}, then {@code second} too, and reads {@code what} while both are down. */
    private <T> T second(Function<Options, KeyMapping> first, Function<Options, KeyMapping> second, java.util.function.Supplier<T> what) {
        context.getInput().holdKey(first);
        context.waitTicks(5);
        context.getInput().holdKey(second);
        context.waitTicks(5);
        T seen = what.get();
        context.getInput().releaseKey(second);
        context.getInput().releaseKey(first);
        context.waitTicks(10);
        return seen;
    }

    private boolean swinging() {
        //? if >=26.3 {
        return player(p -> p.isSwinging());
        //?} else {
        /*return player(p -> p.swinging);
        *///?}
    }

    private boolean mining() { return context.computeOnClient(client -> client.gameMode.isDestroying()); }

    private int missWait() {
        context.getInput().holdKey(o -> o.keyAttack);
        context.waitTicks(2);
        int wait = context.computeOnClient(client -> ((MissTimeAccessor) client).cuttlefish$missTime());
        context.getInput().releaseKey(o -> o.keyAttack);
        context.waitTicks(15);
        return wait;
    }
}
