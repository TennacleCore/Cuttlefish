package io.github.term4.cuttlefish.profile;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.protocol.GameContext;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

/**
 * Which profile a game uses: the player's choice per game, the server's pick if the player follows them, per era on one
 * server, and per era everywhere.
 */
public final class Bindings {

    private static @Nullable Properties saved;
    private static @Nullable Path file;
    private static volatile boolean pinned;
    private static final String NAME = ".name", ERA = ".era", PROFILE = ".profile", FAMILY = ".family", FAMILY_NAME = ".family_name", COLOR = ".color";

    private Bindings() {}

    public static String everywhere(String era) { return "era." + era; }

    public static String onServer(String server, String era) { return server + "/era." + era; }

    public static String game(String server, String id) { return server + "/game." + id; }

    /** Every mode of one family, below a mode's own choice. */
    public static String family(String server, String id) { return server + "/family." + id; }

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

    /** The first that still exists: this game, its family, the server's pick, this server's era, then the era everywhere. */
    public static @Nullable Base resolve(String server, @Nullable GameContext context) {
        if (context == null) return null;
        Base game = existing(game(server, context.id()));
        if (game != null) return game;
        GameContext.Family family = context.family() != null ? context.family() : familyOf(server, context.id());
        Base modes = family == null ? null : existing(family(server, family.id()));
        if (modes != null) return modes;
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

    /** Replaces what the server listed before; kept so its games show before they are played, and offline. */
    public static synchronized void know(String server, String label, List<GameContext> games) {
        Properties all = all();
        Map<Object, Object> before = Map.copyOf(all);
        String prefix = server + "/known.";
        for (String key : all.stringPropertyNames()) if (key.startsWith(prefix)) all.remove(key);
        for (GameContext game : games) {
            all.setProperty(prefix + game.id() + NAME, game.name());
            all.setProperty(prefix + game.id() + ERA, game.era());
            if (game.profile() != null) all.setProperty(prefix + game.id() + PROFILE, game.profile());
            if (game.color() != GameContext.NO_COLOR) all.setProperty(prefix + game.id() + COLOR, Integer.toString(game.color()));
            if (game.family() != null) {
                all.setProperty(prefix + game.id() + FAMILY, game.family().id());
                all.setProperty(prefix + game.id() + FAMILY_NAME, game.family().name());
            }
        }
        if (!label.isEmpty()) all.setProperty(server + "/label", label);
        if (!before.equals(all)) save();
    }

    /** By name. */
    public static synchronized List<GameContext> known(String server) {
        String prefix = server + "/known.";
        List<GameContext> games = new ArrayList<>();
        for (String key : all().stringPropertyNames()) {
            if (!key.startsWith(prefix) || !key.endsWith(NAME)) continue;
            String id = key.substring(prefix.length(), key.length() - NAME.length());
            games.add(new GameContext(id, all().getProperty(key), all().getProperty(prefix + id + ERA, "custom"),
                    all().getProperty(prefix + id + PROFILE), familyOf(server, id), color(all().getProperty(prefix + id + COLOR))));
        }
        games.sort(Comparator.comparing(GameContext::name, String.CASE_INSENSITIVE_ORDER));
        return games;
    }

    private static int color(@Nullable String saved) {
        try {
            return saved == null ? GameContext.NO_COLOR : Integer.parseInt(saved);
        } catch (NumberFormatException broken) {
            return GameContext.NO_COLOR;
        }
    }

    public static synchronized GameContext.@Nullable Family familyOf(String server, String id) {
        String prefix = server + "/known." + id, family = all().getProperty(prefix + FAMILY);
        return family == null ? null : new GameContext.Family(family, all().getProperty(prefix + FAMILY_NAME, family));
    }

    /** Servers that listed games, by their name in the player's list. */
    public static synchronized List<String> knownServers() {
        Set<String> servers = new TreeSet<>(Comparator.comparing(Bindings::label, String.CASE_INSENSITIVE_ORDER).thenComparing(s -> s));
        for (String key : all().stringPropertyNames()) {
            int at = key.indexOf("/known.");
            if (at > 0 && key.endsWith(NAME)) servers.add(key.substring(0, at));
        }
        return List.copyOf(servers);
    }

    public static synchronized String label(String server) { return all().getProperty(server + "/label", server); }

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
