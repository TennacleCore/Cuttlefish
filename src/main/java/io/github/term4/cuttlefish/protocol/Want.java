package io.github.term4.cuttlefish.protocol;

import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The whole set the server wants on, each with its numbers: whatever it leaves out goes off or back to 1.8's.
 * {@code required}: the ones a player may not turn off while they are on. {@code choices}: per rule, the values of a key
 * the player picks among, the first the default; key {@code on} is the rule itself, 1 on and 0 off.
 */
public record Want(int seq, Map<String, Map<String, Double>> rules, Set<String> required, Map<String, Map<String, List<Double>>> choices,
                   @Nullable GameContext context) {

    public Want(int seq, Map<String, Map<String, Double>> rules, Set<String> required) { this(seq, rules, required, Map.of(), null); }

    public static final String CHANNEL = "want";

    public static Want decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        int seq = in.varInt();
        Map<String, Map<String, Double>> rules = new LinkedHashMap<>();
        for (int n = in.count(); n > 0; n--) {
            Map<String, Double> values = new LinkedHashMap<>();
            rules.put(in.string(), values);
            for (int params = in.count(); params > 0; params--) values.put(in.string(), in.float64());
        }
        Set<String> required = new HashSet<>();
        if (in.more()) for (int n = in.count(); n > 0; n--) required.add(in.string());
        Map<String, Map<String, List<Double>>> choices = new LinkedHashMap<>();
        if (in.more()) {
            for (int n = in.count(); n > 0; n--) {
                Map<String, List<Double>> keys = new LinkedHashMap<>();
                choices.put(in.string(), keys);
                for (int k = in.count(); k > 0; k--) {
                    String key = in.string();
                    List<Double> values = new ArrayList<>();
                    for (int v = in.count(); v > 0; v--) values.add(in.float64());
                    if (!values.isEmpty()) keys.put(key, values);
                }
            }
        }
        GameContext context = in.more() && in.bool() ? context(in) : null;
        return new Want(seq, rules, required, choices, context);
    }

    /** What a player who refuses is left with. It never turns a rule on, it only keeps a required one until the server drops it. */
    public Map<String, Map<String, Double>> refused(Collection<String> on) {
        Map<String, Map<String, Double>> kept = new LinkedHashMap<>(rules);
        kept.keySet().removeIf(id -> !required.contains(id) || !on.contains(id));
        return kept;
    }

    private static GameContext context(Wire.Reader in) {
        String id = in.string(), name = in.string(), era = in.string();
        String profile = in.more() ? in.string() : "";
        return new GameContext(id, name, era, profile.isEmpty() ? null : profile);
    }
}
