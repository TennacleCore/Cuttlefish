package io.github.term4.cuttlefish.legacy;

import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** 1.8 rebuilt its window on a fullscreen toggle and lost the releases, so what was held stayed held until pressed again. */
public final class FullscreenHold {

    private static final Set<KeyMapping> HELD = Collections.newSetFromMap(new WeakHashMap<>());

    private FullscreenHold() {}

    public static void toggled() {
        HELD.clear();
        Minecraft client = Minecraft.getInstance();
        if (!Rule.FULLSCREEN_HOLD.on() || client.level == null || screenOpen(client)) return;
        for (KeyMapping mapping : client.options.keyMappings) {
            if (mapping.isDown() && mapping != client.options.keyFullscreen) HELD.add(mapping);
        }
    }

    /** Whether this release is the one 1.8 lost. */
    public static boolean keeps(KeyMapping mapping, boolean down) {
        return !down && HELD.remove(mapping);
    }

    public static void clear() { HELD.clear(); }

    private static boolean screenOpen(Minecraft client) {
        //? if >=26.1 {
        return client.gui.screen() != null;
        //?} else {
        /*return client.screen != null;
        *///?}
    }
}
