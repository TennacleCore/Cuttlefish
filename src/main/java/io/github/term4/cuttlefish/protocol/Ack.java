package io.github.term4.cuttlefish.protocol;

import java.util.List;
import java.util.Map;

/** {@code running}: per applied rule the numbers it runs with, the player's picks included. {@code testing}: a debug build's Test Rules is on. */
public record Ack(int seq, List<String> applied, boolean refuses, Map<String, Map<String, Double>> running, boolean testing) {

    public static final String CHANNEL = "ack";

    public byte[] encode() {
        Wire.Writer out = new Wire.Writer().varInt(seq).varInt(applied.size());
        applied.forEach(out::string);
        out.bool(refuses).varInt(running.size());
        running.forEach((id, values) -> {
            out.string(id).varInt(values.size());
            values.forEach((key, value) -> out.string(key).float64(value));
        });
        return out.bool(testing).bytes();
    }
}
