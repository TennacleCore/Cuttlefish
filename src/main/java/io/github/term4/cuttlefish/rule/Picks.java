package io.github.term4.cuttlefish.rule;

import io.github.term4.cuttlefish.Cuttlefish;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;

/** The player's picks among what a server offers, kept per server. */
public final class Picks {

    public static final String ON = "on";

    private static @Nullable Properties saved;

    private Picks() {}

    /** The player's pick if the server still offers it, else the server's first. */
    public static double resolve(String server, String rule, String key, List<Double> offered) {
        Double picked = get(server, rule, key);
        return picked != null && offered.contains(picked) ? picked : offered.getFirst();
    }

    /** The server's rules with the player's picks laid over; a rule picked off goes, unless required. */
    public static Map<String, Map<String, Double>> apply(String server, Map<String, Map<String, Double>> rules,
                                                         Map<String, Map<String, List<Double>>> choices, Set<String> required) {
        Map<String, Map<String, Double>> out = new LinkedHashMap<>();
        rules.forEach((id, values) -> {
            Map<String, List<Double>> keys = choices.getOrDefault(id, Map.of());
            if (keys.containsKey(ON) && !required.contains(id) && resolve(server, id, ON, keys.get(ON)) == 0) return;
            Map<String, Double> picked = new TreeMap<>(values);
            keys.forEach((key, offered) -> {
                if (!key.equals(ON)) picked.put(key, resolve(server, id, key, offered));
            });
            out.put(id, picked);
        });
        return out;
    }

    public static synchronized @Nullable Double get(String server, String rule, String key) {
        String value = load().getProperty(key(server, rule, key));
        try {
            return value == null ? null : Double.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static synchronized void set(String server, String rule, String key, double value) {
        load().setProperty(key(server, rule, key), String.valueOf(value));
        store();
    }

    /** As if never picked. */
    public static synchronized void clear(String server, String rule, String key) {
        load().remove(key(server, rule, key));
        store();
    }

    private static void store() {
        try (Writer out = Files.newBufferedWriter(file())) {
            load().store(out, null);
        } catch (IOException e) {
            Cuttlefish.LOGGER.warn("Could not save {}", file(), e);
        }
    }

    private static String key(String server, String rule, String key) { return server + "/" + rule + "." + key; }

    private static Properties load() {
        if (saved == null) {
            saved = new Properties();
            if (Files.exists(file())) {
                try (Reader in = Files.newBufferedReader(file())) {
                    saved.load(in);
                } catch (IOException e) {
                    Cuttlefish.LOGGER.warn("Could not read {}", file(), e);
                }
            }
        }
        return saved;
    }

    private static Path file() { return Cuttlefish.config().resolve(Cuttlefish.ID + "-picks.properties"); }
}
