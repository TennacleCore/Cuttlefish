package io.github.term4.cuttlefish.protocol;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The whole set the server wants on, each with its numbers: whatever it leaves out goes off or back to 1.8's.
 * {@code required}: the ones a player may not turn off while they are on.
 */
public record Want(int seq, Map<String, Map<String, Double>> rules, Set<String> required) {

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
        return new Want(seq, rules, required);
    }

    /** What a player who refuses is left with. It never turns a rule on, it only keeps a required one until the server drops it. */
    public Map<String, Map<String, Double>> refused(Collection<String> on) {
        Map<String, Map<String, Double>> kept = new LinkedHashMap<>(rules);
        kept.keySet().removeIf(id -> !required.contains(id) || !on.contains(id));
        return kept;
    }
}
