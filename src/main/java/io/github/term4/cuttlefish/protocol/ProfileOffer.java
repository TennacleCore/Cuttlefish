package io.github.term4.cuttlefish.protocol;

import java.util.LinkedHashMap;
import java.util.Map;

/** A server's looks, by setting id, for the player to take or not. Sent to protocol 2 and up. */
public record ProfileOffer(String name, Map<String, String> looks) {

    public static final String CHANNEL = "profile";

    public static ProfileOffer decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        String name = in.string();
        Map<String, String> looks = new LinkedHashMap<>();
        for (int n = in.count(); n > 0; n--) looks.put(in.string(), in.string());
        return new ProfileOffer(name, looks);
    }
}
