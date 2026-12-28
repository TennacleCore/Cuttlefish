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
        equal("fullscreen_hold lets go at the next press", false, context.computeOnClient(client -> {
            KeyMapping forward = client.options.keyUp;
            forward.setDown(true);
            forward.setDown(false);
            return forward.isDown();
        }));
        equal("a screen lets go", false, context.computeOnClient(client -> {
            KeyMapping forward = client.options.keyUp;
            forward.setDown(true);
            FullscreenHold.toggled();
            KeyMapping.releaseAll();
            return forward.isDown();
        }));
        rules();
        if (!io.github.term4.cuttlefish.Build.DEBUG) return;

        context.runOnClient(client -> {
            Link.testing(true);
            Link.pick("fullscreen_hold", Picks.ON, 1);
        });
        equal("a test pick turns a rule on", true, context.computeOnClient(client -> Rule.FULLSCREEN_HOLD.on()));
        context.runOnClient(client -> Link.testing(false));
        equal("leaving the test turns it off", false, context.computeOnClient(client -> Rule.FULLSCREEN_HOLD.on()));
    }

    private boolean held() {
        return context.computeOnClient(client -> {
            KeyMapping forward = client.options.keyUp;
            forward.setDown(true);
            FullscreenHold.toggled();
            forward.setDown(false);
            boolean down = forward.isDown();
            forward.setDown(true);
            forward.setDown(false);
            return down;
        });
    }
}
