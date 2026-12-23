package io.github.term4.cuttlefish.profile;

import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** Where the looks in use started: a built-in era, a saved profile, a server's lent for this visit, or one the server lists. */
public record Base(Kind kind, String name) {

    public enum Kind { ERA, SAVED, LENT, SERVER }

    public static Base era(String era) { return new Base(Kind.ERA, era); }

    public static Base saved(String name) { return new Base(Kind.SAVED, name); }

    public static Base lent(String from) { return new Base(Kind.LENT, from); }

    public static Base server(String name) { return new Base(Kind.SERVER, name); }

    /** {@code era:1.8}, {@code saved:<name>}, {@code lent:<server>} or {@code server:<name>}. */
    public String encode() { return kind.name().toLowerCase(Locale.ROOT) + ":" + name; }

    /** Null when it isn't one. */
    public static @Nullable Base decode(String text) {
        int colon = text.indexOf(':');
        if (colon <= 0 || colon == text.length() - 1) return null;
        Kind kind;
        try {
            kind = Kind.valueOf(text.substring(0, colon).toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
        String name = text.substring(colon + 1);
        if (kind == Kind.ERA && !Profiles.ERAS.contains(name)) return null;
        return new Base(kind, name);
    }
}
