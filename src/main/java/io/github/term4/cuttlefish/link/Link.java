package io.github.term4.cuttlefish.link;

import io.github.term4.cuttlefish.Build;
import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.protocol.Ack;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.ExplosionPush;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerGames;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import io.github.term4.cuttlefish.protocol.Hello;
import io.github.term4.cuttlefish.protocol.ProfileOffer;
import io.github.term4.cuttlefish.protocol.ShortVelocity;
import io.github.term4.cuttlefish.protocol.Want;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.screen.Texts;
import io.github.term4.cuttlefish.screen.OfferScreen;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents;
//?} else {
/*import net.fabricmc.fabric.api.client.networking.v1.C2SPlayChannelEvents;
*///?}

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;

/** The server's side of the rules: our hello once it lists the channel, then its wants and our acks. */
public final class Link {

    /** Mods that patch the same code without being asked, named to the server. */
    private static final List<String> CLASHING = List.of("animatium");

    private static final Type<Payload> HELLO = Payload.channel(Hello.CHANNEL);
    private static final Type<Payload> WANT = Payload.channel(Want.CHANNEL);
    private static final Type<Payload> ACK = Payload.channel(Ack.CHANNEL);
    private static final Type<Payload> PUSH = Payload.channel(Rule.EXPLOSION_PUSH.id());
    private static final Type<Payload> VELOCITY = Payload.channel(Rule.VELOCITY_SHORTS.id());
    private static final Type<Payload> PROFILE = Payload.channel(ProfileOffer.CHANNEL);
    private static final Type<Payload> PROFILES = Payload.channel(ServerProfiles.CHANNEL);
    private static final Type<Payload> GAMES = Payload.channel(ServerGames.CHANNEL);

    private static volatile boolean greeted;
    private static @Nullable Want last;
    /** The server's profiles arrived for the first time: named in chat once the world is up. */
    private static volatile boolean showList;
    private static volatile boolean askLooks, looksAsked;
    private static final String LOOKS = "looks", ALLOW = "allow";

    private Link() {}

    public static void init() {
        sends(HELLO);
        sends(ACK);
        receives(WANT, Link::want);
        receives(VELOCITY, Link::velocity);
        receives(PUSH, Link::push);
        receives(PROFILE, Link::offer);
        receives(PROFILES, Link::listed);
        receives(GAMES, data -> Bindings.know(server(), label(), ServerGames.decode(data)));
        ClientTickEvents.END_CLIENT_TICK.register(Link::tick);

        // a server may list the channel before the join or only at the first spawn
        //? if >=26.1 {
        ServerboundPlayChannelEvents.REGISTER.register((listener, sender, client, channels) -> {
        //?} else {
        /*C2SPlayChannelEvents.REGISTER.register((listener, sender, client, channels) -> {
        *///?}
            if (channels.contains(HELLO.id())) client.execute(Link::hello);
        });

        // a proxy changes servers without a disconnect
        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> {
            clear();
            hello();
            if (local()) apply(own());
        });
        // not queued: the client drops its queue when it leaves
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> {
            greeted = false;
            last = null;
            showList = false;
            askLooks = looksAsked = false;
            testing = false;
            Rule.set(Map.of());
            Bindings.unpin();
            Profiles.list(List.of());
            Setting.giveBack();
        });
        ClientConfigurationConnectionEvents.INIT.register((listener, client) -> client.execute(Link::clear));
    }

    private static void clear() {
        greeted = false;
        last = null;
        showList = false;
        askLooks = looksAsked = false;
        apply(Map.of());
        Bindings.unpin();
        Profiles.list(List.of());
        follow();
    }

    private static void hello() {
        if (greeted || !ClientPlayNetworking.canSend(HELLO)) return;
        greeted = true;
        Map<String, String> beside = new TreeMap<>();
        for (String id : CLASHING) {
            FabricLoader.getInstance().getModContainer(id)
                    .ifPresent(mod -> beside.put(id, mod.getMetadata().getVersion().getFriendlyString()));
        }
        send(HELLO, new Hello(Cuttlefish.version(), Rule.ids(), beside, refuses(), testing).encode());
    }

    private static void want(byte[] data) {
        last = Want.decode(data);
        obey(last);
        follow();
    }

    /** What the server says the player is in, or null. */
    public static @Nullable GameContext context() {
        Want want = last;
        return want == null ? null : want.context();
    }

    /** The looks bound to where the player is, or their own. */
    public static void follow() {
        GameContext context = context();
        Profiles.follow(Bindings.resolve(server(), context), context == null ? "" : context.name());
    }

    private static void listed(byte[] data) {
        List<ServerProfiles.Listed> listed = ServerProfiles.decode(data);
        Profiles.list(listed);
        if (!listed.isEmpty() && !Bindings.seen(server())) {
            Bindings.see(server());
            showList = true;
        }
        follow();
    }

    private static void tick(Minecraft client) {
        //? if >=26.1 {
        boolean free = client.gui.screen() == null;
        //?} else {
        /*boolean free = client.screen == null;
        *///?}
        if (client.player == null || !free) return;
        if (askLooks) {
            askLooks = false;
            looksAsked = true;
            if (Picks.get(server(), LOOKS, ALLOW) == null) SettingsScreen.open(new ConfirmScreen(allow -> {
                allowLooks(allow);
                SettingsScreen.open(null);
            }, Texts.text("server_looks.ask"), Texts.text("server_looks.ask.detail"), net.minecraft.network.chat.CommonComponents.GUI_YES, net.minecraft.network.chat.CommonComponents.GUI_NO));
        }
        if (!showList) return;
        showList = false;
        String names = Profiles.listed().stream().map(ServerProfiles.Listed::name).collect(java.util.stream.Collectors.joining(", "));
        Component line = Component.translatable(Texts.key("bindings.listed.chat"), names)
                .append(" ").append(Texts.text("bindings.listed.open").copy().withStyle(style -> style.withColor(ChatFormatting.AQUA)
                        .withClickEvent(new ClickEvent.RunCommand("/cf games"))));
        say(client, line);
    }

    private static void say(Minecraft client, Component line) {
        if (client.player == null) return;
        //? if >=26.1 {
        client.player.sendSystemMessage(line);
        //?} else {
        /*client.player.displayClientMessage(line, false);
        *///?}
    }

    /** The player's answer for this server; false until they give one. */
    public static boolean looksAllowed() {
        Double allowed = Picks.get(server(), LOOKS, ALLOW);
        return allowed != null && allowed == 1;
    }

    /** Forgets this server's answer; the prompt opens once no screen is up. */
    public static void askAgain() {
        Picks.clear(server(), LOOKS, ALLOW);
        askLooks = true;
        refusalChanged();
    }

    public static void allowLooks(boolean allow) {
        Picks.set(server(), LOOKS, ALLOW, allow ? 1 : 0);
        askLooks = false;
        refusalChanged();
    }

    private static void obey(Want want) {
        Map<String, Map<String, Double>> rules = new LinkedHashMap<>(refuses() ? want.refused(Rule.active()) : want.rules());
        // visual rules ride the looks switch, not the rules one
        want.rules().forEach((id, values) -> {
            Rule rule = Rule.byId(id);
            if (rule == null || !rule.visual()) return;
            if (looksAllowed()) rules.put(id, values);
            else rules.remove(id);
            if (!looksAsked && Picks.get(server(), LOOKS, ALLOW) == null) askLooks = true;
        });
        Map<String, Map<String, Double>> picked = Picks.apply(server(), Rule.taking(rules, want.rules()), want.choices(), want.required());
        apply(testing ? tested(picked) : picked);
        if (!ClientPlayNetworking.canSend(ACK)) return;
        // a visual rule is done when it shows, by the server's word or the player's own look
        List<String> applied = new ArrayList<>();
        Map<String, Map<String, Double>> running = new TreeMap<>();
        for (Rule rule : Rule.values()) {
            if (!(rule.visual() ? want.rules().containsKey(rule.id()) && rule.shown() : rule.on())) continue;
            if (testing && !want.rules().containsKey(rule.id())) continue;
            applied.add(rule.id());
            running.put(rule.id(), rule.numbers());
        }
        send(ACK, new Ack(want.seq(), applied, refuses(), running, testing).encode());
    }

    static @Nullable Want want() { return last; }

    /** Singleplayer with no server of ours speaking: every rule is the player's. */
    public static boolean local() { return last == null && Minecraft.getInstance().hasSingleplayerServer(); }

    private static Map<String, Map<String, List<Double>>> ownChoices() {
        Map<String, Map<String, List<Double>>> choices = new LinkedHashMap<>();
        for (Rule rule : Rule.values()) {
            if (rule.own()) continue;
            Map<String, List<Double>> keys = new LinkedHashMap<>();
            keys.put(Picks.ON, List.of(0.0, 1.0));
            if (rule == Rule.LEGACY_SNEAK_HEIGHT) keys.put("ease", List.of(0.0, 0.4));
            choices.put(rule.id(), keys);
        }
        return choices;
    }

    private static Map<String, Map<String, Double>> own() {
        Map<String, Map<String, Double>> all = new LinkedHashMap<>();
        for (Rule rule : Rule.values()) if (!rule.own()) all.put(rule.id(), Map.of());
        return Picks.apply(server(), all, ownChoices(), Set.of());
    }

    /** One name for a whole proxy network; {@code local} in singleplayer. */
    public static String server() {
        ServerData data = Minecraft.getInstance().getCurrentServer();
        return data == null ? "local" : data.ip;
    }

    /** The server's name in the player's list; empty in singleplayer. */
    public static String label() {
        ServerData data = Minecraft.getInstance().getCurrentServer();
        return data == null ? "" : data.name;
    }

    // a test pick for every rule, kept apart from any server's picks
    private static final String TEST = "test";
    private static boolean testing;

    public static boolean testing() { return testing; }

    /** Every rule the player's to set on any server, until they leave. Debug builds only. */
    public static void testing(boolean on) {
        if (!Build.DEBUG) return;
        testing = on;
        reapply();
        // nothing wanted yet, so no ack would tell the server
        if (last == null && greeted && ClientPlayNetworking.canSend(ACK)) send(ACK, new Ack(0, List.of(), refuses(), Map.of(), testing).encode());
    }

    /** {@code rules} with each rule the player set while testing laid over. */
    private static Map<String, Map<String, Double>> tested(Map<String, Map<String, Double>> rules) {
        Map<String, Map<String, Double>> out = new LinkedHashMap<>(rules);
        ownChoices().forEach((id, keys) -> {
            Double on = Picks.get(TEST, id, Picks.ON);
            if (on == null) return;
            if (on == 0) {
                out.remove(id);
                return;
            }
            Map<String, Double> values = new TreeMap<>(out.getOrDefault(id, Map.of()));
            keys.keySet().forEach(key -> {
                Double value = key.equals(Picks.ON) ? null : Picks.get(TEST, id, key);
                if (value != null) values.put(key, value);
            });
            out.put(id, values);
        });
        return out;
    }

    private static void reapply() {
        if (last != null) obey(last);
        else if (local()) apply(own());
        else apply(testing ? tested(Map.of()) : Map.of());
    }

    /** What the server lets the player pick, per rule and key; none while they refuse. */
    public static Map<String, Map<String, List<Double>>> choices() {
        if (local() || testing) return ownChoices();
        Want want = last;
        if (want == null || refuses()) return Map.of();
        Map<String, Map<String, List<Double>>> out = new TreeMap<>(want.choices());
        out.keySet().retainAll(want.rules().keySet());
        return out;
    }

    /** The rules page's list: what is on, and what the player picked off. */
    public static List<String> listed() {
        Map<String, Map<String, List<Double>>> choices = choices();
        List<String> out = new ArrayList<>();
        for (Rule rule : Rule.values()) if (!rule.own() && (rule.on() || choices.containsKey(rule.id()))) out.add(rule.id());
        return out;
    }

    public static double picked(String rule, String key) {
        List<Double> offered = choices().getOrDefault(rule, Map.of()).getOrDefault(key, List.of(0.0));
        if (!testing || local()) return Picks.resolve(server(), rule, key, offered);
        Double value = Picks.get(TEST, rule, key);
        Rule known = Rule.byId(rule);
        if (value == null && known != null) value = key.equals(Picks.ON) ? (known.on() ? 1.0 : 0.0) : known.get(key);
        return value != null && offered.contains(value) ? value : offered.getFirst();
    }

    /** Takes effect at once and tells the server. */
    public static void pick(String rule, String key, double value) {
        Picks.set(testing && !local() ? TEST : server(), rule, key, value);
        reapply();
    }

    private static boolean refuses() { return !Setting.SERVER_RULES.on(); }

    /** The player turned {@link Setting#SERVER_RULES} on or off: the server's last want, judged again. */
    public static void refusalChanged() {
        if (last != null) obey(last);
    }

    /** Whether a rule the player refuses stays on until the game that needs it is over. */
    public static boolean held() { return !local() && refuses() && Arrays.stream(Rule.values()).anyMatch(rule -> rule.on() && !rule.own()); }

    private static void apply(Map<String, Map<String, Double>> rules) {
        Set<Rule> changed = Rule.set(rules);
        ClientLevel level = Minecraft.getInstance().level;
        // the client caches every player's box
        if (level != null && (changed.contains(Rule.LEGACY_SNEAK_HEIGHT) || changed.contains(Rule.PLAYER_BOX))) level.players().forEach(AbstractClientPlayer::refreshDimensions);
    }

    // read whether or not the rule is on: each packet says its own format.
    // the native packet holds doubles: exact, and seen by mods hooking its handler
    private static void velocity(byte[] data) {
        ShortVelocity v = ShortVelocity.decode(data);
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null) new ClientboundSetEntityMotionPacket(v.entityId(), new Vec3(v.x(), v.y(), v.z())).handle(connection);
    }

    private static void offer(byte[] data) {
        ProfileOffer offer = ProfileOffer.decode(data);
        Minecraft client = Minecraft.getInstance();
        //? if >=26.1 {
        SettingsScreen.open(new OfferScreen(client.gui.screen(), offer));
        //?} else {
        /*SettingsScreen.open(new OfferScreen(client.screen, offer));
        *///?}
    }

    private static void push(byte[] data) {
        ExplosionPush push = ExplosionPush.decode(data);
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) player.setDeltaMovement(player.getDeltaMovement().add(push.x(), push.y(), push.z()));
    }

    private static void sends(Type<Payload> type) {
        //? if >=26.1 {
        PayloadTypeRegistry.serverboundPlay().register(type, Payload.codec(type));
        //?} else {
        /*PayloadTypeRegistry.playC2S().register(type, Payload.codec(type));
        *///?}
    }

    private static void receives(Type<Payload> type, Consumer<byte[]> handler) {
        //? if >=26.1 {
        PayloadTypeRegistry.clientboundPlay().register(type, Payload.codec(type));
        //?} else {
        /*PayloadTypeRegistry.playS2C().register(type, Payload.codec(type));
        *///?}
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
            try {
                handler.accept(payload.data());
            } catch (RuntimeException malformed) {
                Cuttlefish.LOGGER.warn("Bad packet on {}", type.id(), malformed);
            }
        });
    }

    private static void send(Type<Payload> type, byte[] data) {
        ClientPlayNetworking.send(new Payload(type, data));
    }
}
