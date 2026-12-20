package io.github.term4.cuttlefish.protocol;

import java.util.LinkedHashMap;
import java.util.Map;

/** The whole set the server wants on, each with its numbers: whatever it leaves out goes off or back to 1.8's. */
public record Want(int seq, Map<String, Map<String, Double>> rules) {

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
        return new Want(seq, rules);
    }
}
