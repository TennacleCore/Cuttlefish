package io.github.term4.cuttlefish.protocol;

import org.jspecify.annotations.Nullable;

/**
 * What the server says the player is in. {@code era} is a hint for looks: {@code modern}, {@code 1.8}, {@code 1.7} or
 * {@code custom}. {@code profile} names one of the server's listed profiles that fits this game. {@code color}: 0xRRGGBB
 * for a custom game's tag, or {@link #NO_COLOR}; only the games list carries it.
 */
public record GameContext(String id, String name, String era, @Nullable String profile, @Nullable Family family, int color) {

    public static final int NO_COLOR = -1;

    public GameContext(String id, String name, String era) { this(id, name, era, null, null); }

    public GameContext(String id, String name, String era, @Nullable String profile) { this(id, name, era, profile, null); }

    public GameContext(String id, String name, String era, @Nullable String profile, @Nullable Family family) {
        this(id, name, era, profile, family, NO_COLOR);
    }

    /** The game this is a mode of: Bed Wars over Solo and Doubles. Only the games list carries it. */
    public record Family(String id, String name) {}
}
