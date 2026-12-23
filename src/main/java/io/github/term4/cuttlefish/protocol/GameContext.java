package io.github.term4.cuttlefish.protocol;

/** What the server says the player is in. {@code era} is a hint for looks: {@code modern}, {@code 1.8}, {@code 1.7} or {@code custom}. */
public record GameContext(String id, String name, String era) {}
