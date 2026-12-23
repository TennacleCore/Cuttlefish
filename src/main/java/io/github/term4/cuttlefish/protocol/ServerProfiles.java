package io.github.term4.cuttlefish.protocol;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A server's profiles for the player to bind to games. Sent to protocol 3 and up. */
public final class ServerProfiles {

    public static final String CHANNEL = "profiles";

    private ServerProfiles() {}

    /** {@code looks} lie over {@code era}'s; {@code custom} means modern's. */
    public record Listed(String name, String era, Map<String, String> looks) {}

    public static List<Listed> decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        List<Listed> out = new ArrayList<>();
        for (int n = in.count(); n > 0; n--) {
            String name = in.string(), era = in.string();
            Map<String, String> looks = new LinkedHashMap<>();
            for (int k = in.count(); k > 0; k--) looks.put(in.string(), in.string());
            out.add(new Listed(name, era, looks));
        }
        return out;
    }
}
