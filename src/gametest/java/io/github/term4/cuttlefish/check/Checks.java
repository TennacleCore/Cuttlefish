package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.link.TestServer;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/** Rules off, then on, in a running client. */
public abstract class Checks {

    private static final List<String> FAILED = new ArrayList<>();

    protected ClientGameTestContext context;
    protected TestSingleplayerContext world;

    public final void run(ClientGameTestContext context, TestSingleplayerContext world) {
        this.context = context;
        this.world = world;
        context.runOnClient(client -> io.github.term4.cuttlefish.Setting.SERVER_LOOKS.set("true"));
        run();
        rules();
    }

    protected void run() {}

    /** {@code -Dcuttlefish.checks=Block,Screen}: those parts only. */
    static boolean picked(Checks checks) {
        String picked = System.getProperty("cuttlefish.checks");
        return picked == null || List.of(picked.split(",")).contains(checks.getClass().getSimpleName().replace("Checks", ""));
    }

    /** Whether this client is the one for that part; without a part it does them all. */
    public static boolean runs(String part) { return part.equals(System.getProperty("cuttlefish.gametest", part)); }

    /** Throws with everything that failed so far. */
    protected static void finish() {
        if (!FAILED.isEmpty()) throw new AssertionError(FAILED.size() + " checks failed\n" + String.join("\n", FAILED));
    }

    protected static void fail(String what) { FAILED.add(what); }

    /** Every packet the client sends from here on, on the network thread. */
    protected final void listen(Consumer<Packet<?>> sent) {
        context.runOnClient(client -> channel(client.player.connection.getConnection()).pipeline().addLast(new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext ctx, Object message, ChannelPromise promise) throws Exception {
                if (message instanceof Packet<?> packet) sent.accept(packet);
                super.write(ctx, message, promise);
            }
        }));
    }

    public static Channel channel(Connection connection) {
        for (Field field : Connection.class.getDeclaredFields()) {
            if (field.getType() != Channel.class) continue;
            field.setAccessible(true);
            try {
                return (Channel) field.get(connection);
            } catch (IllegalAccessException e) {
                throw new AssertionError(e);
            }
        }
        throw new AssertionError("no channel");
    }

    protected final void rules(String... ids) { acked(world.getServer().computeOnServer(server -> TestServer.want(server, ids))); }

    protected final void rules(Map<String, Map<String, Double>> rules) { acked(world.getServer().computeOnServer(server -> TestServer.want(server, rules))); }

    private void acked(int seq) {
        for (int i = 0; i < 40 && TestServer.ackSeq != seq; i++) context.waitTick();
        equal("ack", seq, TestServer.ackSeq);
        context.waitTicks(2);
    }

    protected final void press(Function<Options, KeyMapping> key) { context.getInput().pressKey(key); }

    protected final void server(String command) { world.getServer().runCommand(command); }

    protected final BufferedImage shot(String group, String name) {
        try {
            return ImageIO.read(context.takeScreenshot(group + "-" + name).toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Pixels whose color moved by more than 16 in any channel. */
    protected static int changed(BufferedImage a, BufferedImage b) {
        int n = 0;
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                int p = a.getRGB(x, y), q = b.getRGB(x, y);
                for (int shift = 0; shift < 24; shift += 8) {
                    if (Math.abs((p >> shift & 0xFF) - (q >> shift & 0xFF)) > 16) {
                        n++;
                        break;
                    }
                }
            }
        }
        return n;
    }

    protected final <T> T player(Function<LocalPlayer, T> get) {
        return context.computeOnClient(client -> get.apply(client.player));
    }

    protected static void near(String what, double expected, double actual) {
        if (Math.abs(expected - actual) > 1e-4) fail(what + ": expected " + expected + ", was " + actual);
    }

    protected static void within(String what, double expected, double actual, double tolerance) {
        if (Math.abs(expected - actual) > tolerance) fail(what + ": expected " + expected + ", was " + actual);
    }

    protected static void atLeast(String what, int least, int actual) {
        if (actual < least) fail(what + ": expected " + least + " or more, was " + actual);
    }

    protected static void atMost(String what, int most, int actual) {
        if (actual > most) fail(what + ": expected " + most + " or less, was " + actual);
    }

    protected static void equal(String what, Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) fail(what + ": expected " + expected + ", was " + actual);
    }
}
