package io.github.term4.cuttlefish.profile;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.protocol.GameContext;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Which profile a game uses: the player's choice per game, the server's pick if the player follows them, per era on one
 * server, and per era everywhere.
 */
public final class Bindings {

    private static @Nullable Properties saved;
    private static @Nullable Path file;
    private static volatile boolean pinned;

    private Bindings() {}

    public static String everywhere(String era) { return "era." + era; }

    public static String onServer(String server, String era) { return server + "/era." + era; }

    public static String game(String server, String id) { return server + "/game." + id; }

    /** Whether games on this server switch to the profile the server names for them. */
    public static synchronized boolean followsServer(String server) { return all().containsKey(server + "/theirs"); }

    public static synchronized void followServer(String server, boolean follow) {
        if (follow) all().setProperty(server + "/theirs", "true");
        else all().remove(server + "/theirs");
        save();
    }

    /** The server's own profile for this game, if the player follows the server's picks here. */
    public static @Nullable Base theirs(String server, GameContext context) {
        if (context.profile() == null || !followsServer(server)) return null;
        Base base = Base.server(context.profile());
        return Profiles.exists(base) ? base : null;
    }

    public static synchronized @Nullable Base get(String key) {
        String text = all().getProperty(key);
        return text == null ? null : Base.decode(text);
    }

    /** Null unbinds. */
    public static synchronized void set(String key, @Nullable Base base) {
        if (base == null) all().remove(key);
        else all().setProperty(key, base.encode());
        save();
    }

    /** The first that still exists: this game, the server's pick, this server's era, then the era everywhere. */
    public static @Nullable Base resolve(String server, @Nullable GameContext context) {
        if (context == null) return null;
        Base game = existing(game(server, context.id()));
        if (game != null) return game;
        Base theirs = theirs(server, context);
        if (theirs != null) return theirs;
        Base here = existing(onServer(server, context.era()));
        return here != null ? here : existing(everywhere(context.era()));
    }

    private static @Nullable Base existing(String key) {
        Base base = get(key);
        return base != null && Profiles.exists(base) ? base : null;
    }

    /** Points every binding at {@code from} to {@code to}: a bound preset the player edited follows its copy. */
    public static synchronized void replace(Base from, Base to) {
        boolean any = false;
        for (String key : all().stringPropertyNames()) {
            if (!from.encode().equals(all().getProperty(key))) continue;
            all().setProperty(key, to.encode());
            any = true;
        }
        if (any) save();
    }

    /** Whether the player has been shown this server's profiles. */
    public static synchronized boolean seen(String server) { return all().containsKey(server + "/seen"); }

    public static synchronized void see(String server) {
        all().setProperty(server + "/seen", "true");
        save();
    }

    /** The player picked their looks by hand: nothing switches them until they leave. */
    public static void pin() { pinned = true; }

    public static void unpin() { pinned = false; }

    public static boolean pinned() { return pinned; }

    static synchronized void load(Path from) {
        file = from;
        Properties read = new Properties();
        if (Files.exists(from)) {
            try (Reader in = Files.newBufferedReader(from)) {
                read.load(in);
            } catch (IOException | IllegalArgumentException e) {
                Cuttlefish.LOGGER.warn("Could not read {}", from, e);
            }
        }
        saved = read;
    }

    private static Properties all() {
        if (saved == null) load(Cuttlefish.config().resolve(Cuttlefish.ID + "-bindings.properties"));
        return saved;
    }

    private static void save() {
        if (file == null) return;
        try (Writer out = Files.newBufferedWriter(file)) {
            all().store(out, null);
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
