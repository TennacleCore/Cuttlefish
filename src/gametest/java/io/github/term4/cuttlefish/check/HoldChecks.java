package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.legacy.FullscreenHold;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.KeyMapping;

/** A key held through a fullscreen toggle, and the rules a player turns on to test. */
public final class HoldChecks extends Checks {

    @Override
    protected void run() {
        equal("modern lets go", false, held());
        rules("fullscreen_hold");
        equal("fullscreen_hold keeps it", true, held());
        equal("a screen lets go", false, context.computeOnClient(client -> {
            KeyMapping forward = client.options.keyUp;
            forward.setDown(true);
            FullscreenHold.toggled();
            KeyMapping.releaseAll();
            return forward.isDown();
        }));
        equal("held through a real toggle, every tick", 0, realToggle());
        context.runOnClient(client -> {
            client.options.keyUp.setDown(true);
            FullscreenHold.toggled();
            client.options.keyUp.setDown(false);
        });
        context.waitTicks(10);
        equal("held over ticks with no new press", true, context.computeOnClient(client -> client.options.keyUp.isDown()));
        rules();
        context.waitTicks(2);
        equal("the rule's end lets go", false, context.computeOnClient(client -> client.options.keyUp.isDown()));
        if (!io.github.term4.cuttlefish.Build.DEBUG) return;

        context.runOnClient(client -> {
            Link.testing(true);
            Link.pick("fullscreen_hold", Picks.ON, 1);
        });
        equal("a test pick turns a rule on", true, context.computeOnClient(client -> Rule.FULLSCREEN_HOLD.on()));
        context.runOnClient(client -> Link.testing(false));
        equal("leaving the test turns it off", false, context.computeOnClient(client -> Rule.FULLSCREEN_HOLD.on()));
    }

    // the window's own switch, there and back
    private int realToggle() {
        context.runOnClient(client -> client.options.keyUp.setDown(true));
        int dropped = 0;
        for (boolean on : new boolean[]{true, false}) {
            context.runOnClient(client -> client.options.fullscreen().set(on));
            for (int i = 0; i < 20; i++) {
                context.waitTick();
                if (!context.computeOnClient(client -> client.options.keyUp.isDown())) dropped++;
            }
        }
        context.runOnClient(client -> KeyMapping.releaseAll());
        return dropped;
    }

    private boolean held() {
        return context.computeOnClient(client -> {
            KeyMapping forward = client.options.keyUp;
            forward.setDown(true);
            FullscreenHold.toggled();
            forward.setDown(false);
            forward.setDown(false);
            boolean down = forward.isDown();
            KeyMapping.releaseAll();
            return down;
        });
    }
}
