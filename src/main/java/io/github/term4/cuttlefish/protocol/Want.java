package io.github.term4.cuttlefish.protocol;

import java.util.LinkedHashSet;
import java.util.Set;

/** The whole set the server wants on: whatever it leaves out goes off. */
public record Want(int seq, Set<String> ids) {

    public static final String CHANNEL = "want";

    public static Want decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        int seq = in.varInt();
        Set<String> ids = new LinkedHashSet<>();
        for (int n = in.count(); n > 0; n--) {
            ids.add(in.string());
            for (int params = in.count(); params > 0; params--) {
                in.string();
                in.float64();
            }
        }
        return new Want(seq, ids);
    }
}
