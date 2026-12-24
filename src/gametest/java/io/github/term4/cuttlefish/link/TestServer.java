package io.github.term4.cuttlefish.link;

import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.Ack;
import io.github.term4.cuttlefish.protocol.Hello;
import io.github.term4.cuttlefish.protocol.Want;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import io.github.term4.cuttlefish.protocol.Wire;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The server half of the protocol, on the singleplayer server. */
public final class TestServer {

    private static final Type<Payload> HELLO = Payload.channel(Hello.CHANNEL);
    private static final Type<Payload> ACK = Payload.channel(Ack.CHANNEL);
    private static final Type<Payload> WANT = Payload.channel(Want.CHANNEL);
    private static final Type<Payload> PUSH = Payload.channel("explosion_push");
    private static final Type<Payload> VELOCITY = Payload.channel("velocity_shorts");
    private static final Type<Payload> PROFILE = Payload.channel("profile");
    private static final Type<Payload> PROFILES = Payload.channel("profiles");
    private static final Type<Payload> GAMES = Payload.channel("games");

    static volatile List<String> offered = List.of();
    static volatile int hellos;
    public static volatile int ackSeq;
    static volatile List<String> acked = List.of();
    static volatile boolean refused;
    static volatile Map<String, Map<String, Double>> running = Map.of();
    private static int seq;

    private TestServer() {}

    public static void listen() {
        ServerPlayNetworking.registerGlobalReceiver(HELLO, (payload, context) -> {
            Wire.Reader in = new Wire.Reader(payload.data());
            in.string();
            in.varInt();
            offered = strings(in);
            hellos++;
        });
        ServerPlayNetworking.registerGlobalReceiver(ACK, (payload, context) -> {
            Wire.Reader in = new Wire.Reader(payload.data());
            int answered = in.varInt();
            acked = strings(in);
            refused = in.bool();
            Map<String, Map<String, Double>> numbers = new HashMap<>();
            if (in.more()) {
                for (int n = in.count(); n > 0; n--) {
                    Map<String, Double> values = new HashMap<>();
                    numbers.put(in.string(), values);
                    for (int k = in.count(); k > 0; k--) values.put(in.string(), in.float64());
                }
            }
            running = numbers;
            ackSeq = answered;
        });
    }

    public static int want(MinecraftServer server, String... ids) { return want(server, List.of(), ids); }

    public static int want(MinecraftServer server, Map<String, Map<String, Double>> rules) {
        Wire.Writer out = new Wire.Writer().varInt(++seq).varInt(rules.size());
        rules.forEach((id, values) -> {
            out.string(id).varInt(values.size());
            values.forEach((key, value) -> out.string(key).float64(value));
        });
        send(server, WANT, out.varInt(0).bytes());
        return seq;
    }

    static int want(MinecraftServer server, Map<String, Map<String, Double>> rules, Map<String, Map<String, List<Double>>> choices) {
        Wire.Writer out = new Wire.Writer().varInt(++seq).varInt(rules.size());
        rules.forEach((id, values) -> {
            out.string(id).varInt(values.size());
            values.forEach((key, value) -> out.string(key).float64(value));
        });
        out.varInt(0).varInt(choices.size());
        choices.forEach((id, keys) -> {
            out.string(id).varInt(keys.size());
            keys.forEach((key, values) -> {
                out.string(key).varInt(values.size());
                values.forEach(out::float64);
            });
        });
        send(server, WANT, out.bytes());
        return seq;
    }

    static int want(MinecraftServer server, List<String> required, String... ids) {
        Wire.Writer out = new Wire.Writer().varInt(++seq).varInt(ids.length);
        for (String id : ids) out.string(id).varInt(0);
        out.varInt(required.size());
        required.forEach(out::string);
        send(server, WANT, out.bytes());
        return seq;
    }

    static void velocity(MinecraftServer server, int entity, int x, int y, int z) {
        Wire.Writer out = new Wire.Writer().varInt(entity);
        byte[] id = out.bytes();
        byte[] data = new byte[id.length + 6];
        java.nio.ByteBuffer.wrap(data).put(id).putShort((short) x).putShort((short) y).putShort((short) z);
        send(server, VELOCITY, data);
    }

    static void profile(MinecraftServer server, String name, Map<String, String> looks) {
        Wire.Writer out = new Wire.Writer().string(name).varInt(looks.size());
        looks.forEach((id, value) -> out.string(id).string(value));
        send(server, PROFILE, out.bytes());
    }

    /** Nothing on, in a game. */
    static void wantIn(MinecraftServer server, String id, String name, String era) { wantIn(server, id, name, era, ""); }

    /** {@code profile}: one of the listed the game names, "" for none. */
    static void wantIn(MinecraftServer server, String id, String name, String era, String profile) {
        send(server, WANT, new Wire.Writer().varInt(++seq).varInt(0).varInt(0).varInt(0).bool(true)
                .string(id).string(name).string(era).string(profile).bytes());
    }

    static void profiles(MinecraftServer server, ServerProfiles.Listed... profiles) {
        Wire.Writer out = new Wire.Writer().varInt(profiles.length);
        for (ServerProfiles.Listed profile : profiles) {
            out.string(profile.name()).string(profile.era()).varInt(profile.looks().size());
            profile.looks().forEach((id, value) -> out.string(id).string(value));
        }
        send(server, PROFILES, out.bytes());
    }

    static void games(MinecraftServer server, GameContext... games) {
        Wire.Writer out = new Wire.Writer().varInt(games.length);
        for (GameContext game : games) out.string(game.id()).string(game.name()).string(game.era()).string(game.profile() == null ? "" : game.profile())
                .string(game.family() == null ? "" : game.family().id()).string(game.family() == null ? "" : game.family().name());
        send(server, GAMES, out.bytes());
    }

    static void push(MinecraftServer server, float x, float y, float z) {
        send(server, PUSH, java.nio.ByteBuffer.allocate(12).putFloat(x).putFloat(y).putFloat(z).array());
    }

    private static void send(MinecraftServer server, Type<Payload> type, byte[] data) {
        ServerPlayNetworking.send(server.getPlayerList().getPlayers().getFirst(), new Payload(type, data));
    }

    private static List<String> strings(Wire.Reader in) {
        List<String> out = new ArrayList<>();
        for (int n = in.count(); n > 0; n--) out.add(in.string());
        return out;
    }
}
