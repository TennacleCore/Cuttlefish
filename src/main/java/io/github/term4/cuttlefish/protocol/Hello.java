package io.github.term4.cuttlefish.protocol;

import java.util.List;
import java.util.Map;

public record Hello(String version, List<String> offers, Map<String, String> beside) {

    public static final String CHANNEL = "hello";
    private static final int PROTOCOL = 1;

    public byte[] encode() {
        Wire.Writer out = new Wire.Writer().string(version).varInt(PROTOCOL).varInt(offers.size());
        offers.forEach(out::string);
        out.varInt(beside.size());
        beside.forEach((id, v) -> out.string(id).string(v));
        return out.bytes();
    }
}
