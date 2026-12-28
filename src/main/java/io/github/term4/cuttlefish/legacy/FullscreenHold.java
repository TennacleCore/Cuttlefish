package io.github.term4.cuttlefish.legacy;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.term4.cuttlefish.mixin.other.KeyMappingAccess;
import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=26.3 {
import org.lwjgl.sdl.SDLMouse;
//?} else {
/*import org.lwjgl.glfw.GLFW;
*///?}

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 1.8 rebuilt its window on a fullscreen toggle and lost the releases, so what was held stayed held until pressed
 * again. Every release in between is ignored, the window's own included: a modern window sends some as it switches.
 */
public final class FullscreenHold {

    // the window's key state is unreliable while it switches
    private static final int SETTLE_TICKS = 5;

    private static final Map<KeyMapping, Latch> HELD = new WeakHashMap<>();
    private static int settle;

    private static final class Latch {
        boolean letGo;
    }

    private FullscreenHold() {}

    public static void register() { ClientTickEvents.END_CLIENT_TICK.register(FullscreenHold::tick); }

    public static void toggled() {
        Minecraft client = Minecraft.getInstance();
        if (!Rule.FULLSCREEN_HOLD.on() || client.level == null || screenOpen(client)) return;
        for (KeyMapping mapping : client.options.keyMappings) {
            if (mapping.isDown() && mapping != client.options.keyFullscreen) HELD.putIfAbsent(mapping, new Latch());
        }
        settle = SETTLE_TICKS;
    }

    /** Whether this release is one 1.8 never saw. */
    public static boolean keeps(KeyMapping mapping, boolean down) {
        return !down && HELD.containsKey(mapping);
    }

    public static void clear() { HELD.clear(); }

    /** Lets go of a key once the player has let go of it and pressed it again. */
    private static void tick(Minecraft client) {
        if (HELD.isEmpty()) return;
        if (!Rule.FULLSCREEN_HOLD.on()) {
            release();
            return;
        }
        if (!client.isWindowActive()) return;
        if (settle > 0) {
            settle--;
            return;
        }
        HELD.entrySet().removeIf(entry -> {
            boolean down = physical(((KeyMappingAccess) entry.getKey()).cuttlefish$key());
            if (!down) entry.getValue().letGo = true;
            return down && entry.getValue().letGo;
        });
    }

    private static void release() {
        List<KeyMapping> mappings = List.copyOf(HELD.keySet());
        HELD.clear();
        for (KeyMapping mapping : mappings) mapping.setDown(physical(((KeyMappingAccess) mapping).cuttlefish$key()));
    }

    private static boolean physical(InputConstants.Key key) {
        if (key.getType() == InputConstants.Type.MOUSE) return mouse(key.getValue());
        //? if >=26.3 {
        return InputConstants.isKeyDown(key.getValue());
        //?} else {
        /*return key.getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key.getValue());
        *///?}
    }

    private static boolean mouse(int button) {
        //? if >=26.3 {
        return (SDLMouse.SDL_GetGlobalMouseState(null, null) & (1 << (button - 1))) != 0;
        //?} else {
        /*return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().handle(), button) == GLFW.GLFW_PRESS;
        *///?}
    }

    private static boolean screenOpen(Minecraft client) {
        //? if >=26.1 {
        return client.gui.screen() != null;
        //?} else {
        /*return client.screen != null;
        *///?}
    }
}
