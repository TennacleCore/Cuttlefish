package io.github.term4.cuttlefish.protocol;

import org.jspecify.annotations.Nullable;

/**
 * What the server says the player is in. {@code era} is a hint for looks: {@code modern}, {@code 1.8}, {@code 1.7} or
 * {@code custom}. {@code profile} names one of the server's listed profiles that fits this game.
 */
public record GameContext(String id, String name, String era, @Nullable String profile) {

    public GameContext(String id, String name, String era) { this(id, name, era, null); }
}
