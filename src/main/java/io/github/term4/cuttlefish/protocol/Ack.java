package io.github.term4.cuttlefish.protocol;

import java.util.List;

public record Ack(int seq, List<String> applied, boolean refuses) {

    public static final String CHANNEL = "ack";

    public byte[] encode() {
        Wire.Writer out = new Wire.Writer().varInt(seq).varInt(applied.size());
        applied.forEach(out::string);
        return out.bool(refuses).bytes();
    }
}
