package io.github.term4.cuttlefish.protocol;

import java.util.ArrayList;
import java.util.List;

/** Every game a server can put the player in, to bind looks to before playing it. Sent to protocol 4 and up. */
public final class ServerGames {

    public static final String CHANNEL = "games";

    private ServerGames() {}

    public static List<GameContext> decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        List<GameContext> out = new ArrayList<>();
        for (int n = in.count(); n > 0; n--) {
            String id = in.string(), name = in.string(), era = in.string(), profile = in.string(), family = in.string(), familyName = in.string();
            out.add(new GameContext(id, name, era, profile.isEmpty() ? null : profile, family.isEmpty() ? null : new GameContext.Family(family, familyName)));
        }
        // after the list; an older server sends none
        if (!in.more()) return out;
        List<GameContext> colored = new ArrayList<>();
        for (GameContext game : out) colored.add(new GameContext(game.id(), game.name(), game.era(), game.profile(), game.family(), in.varInt()));
        return colored;
    }
}
