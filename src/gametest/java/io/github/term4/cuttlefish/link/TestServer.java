package io.github.term4.cuttlefish.link;

import io.github.term4.cuttlefish.protocol.Ack;
import io.github.term4.cuttlefish.protocol.Hello;
import io.github.term4.cuttlefish.protocol.Want;
import io.github.term4.cuttlefish.protocol.Wire;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The server half of the protocol, on the singleplayer server. */
public final class TestServer {

    private static final Type<Payload> HELLO = Payload.channel(Hello.CHANNEL);
    private static final Type<Payload> ACK = Payload.channel(Ack.CHANNEL);
    private static final Type<Payload> WANT = Payload.channel(Want.CHANNEL);
    private static final Type<Payload> PUSH = Payload.channel("explosion_push");
    private static final Type<Payload> VELOCITY = Payload.channel("velocity_shorts");

    static volatile List<String> offered = List.of();
    static volatile int hellos;
    public static volatile int ackSeq;
    static volatile List<String> acked = List.of();
    static volatile boolean refused;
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
