package io.github.term4.cuttlefish.api;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.link.Why;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** What Cuttlefish is doing, for other mods to read. Client thread only; nothing here changes anything. */
public final class CuttlefishApi {

    /** After a tick in which the game, the profile, a look or a rule changed. */
    public static final Event<Changed> CHANGED = EventFactory.createArrayBacked(Changed.class, listeners -> (before, now) -> {
        for (Changed listener : listeners) listener.onChanged(before, now);
    });

    @FunctionalInterface
    public interface Changed {
        void onChanged(State before, State now);
    }

    /** The game the server says the player is in. */
    public record Game(String id, String name, Era era, Optional<String> family) {}

    public enum Era { MODERN, LEGACY_18, LEGACY_17, CUSTOM }

    /**
     * The looks in use.
     *
     * @param switchedFor the game this profile was switched in for, empty when the player picked it
     */
    public record Profile(String name, Source source, Optional<String> switchedFor) {}

    public enum Source { BUILT_IN, CUSTOM, SERVER, OFFERED }

    /**
     * @param looks every look by id, as the player set it: {@code "server"} means a rule decides it
     * @param rules every rule the server has on, by id, to its numbers
     */
    public record State(Optional<Game> game, Profile profile, Map<String, String> looks, Map<String, Map<String, Double>> rules) {}

    private static @Nullable State last;

    private CuttlefishApi() {}

    public static State state() {
        GameContext context = Link.context();
        Map<String, Map<String, Double>> rules = new LinkedHashMap<>();
        for (Rule rule : Rule.values()) if (rule.on()) rules.put(rule.id(), Map.copyOf(rule.numbers()));
        return new State(Optional.ofNullable(context).map(CuttlefishApi::game), profile(), Map.copyOf(Setting.looks()), Map.copyOf(rules));
    }

    /** A look's value, or empty for an id Cuttlefish doesn't have. */
    public static Optional<String> look(String id) {
        return setting(id).map(Setting::value);
    }

    public static boolean ruleOn(String id) {
        Rule rule = Rule.byId(id);
        return rule != null && rule.on();
    }

    /** Where a look's or a rule's value comes from, as {@code /cf why} says it; empty for an unknown id. */
    public static Optional<Component> why(String id) {
        Optional<Setting> setting = setting(id);
        if (setting.isPresent()) return Optional.of(Why.line(setting.get()));
        Rule rule = Rule.byId(id);
        return rule == null ? Optional.empty() : Optional.of(Why.line(rule));
    }

    /** Fires {@link #CHANGED}; called once a tick. */
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            State now = state();
            State before = last;
            last = now;
            if (before != null && !before.equals(now)) CHANGED.invoker().onChanged(before, now);
        });
    }

    private static Optional<Setting> setting(String id) {
        return Arrays.stream(Setting.values()).filter(setting -> setting.look() && setting.id().equals(id)).findFirst();
    }

    private static Game game(GameContext context) {
        Era era = switch (context.era()) {
            case "modern" -> Era.MODERN;
            case "1.8" -> Era.LEGACY_18;
            case "1.7" -> Era.LEGACY_17;
            default -> Era.CUSTOM;
        };
        GameContext.Family family = context.family();
        if (family == null) family = Bindings.familyOf(Link.server(), context.id());
        return new Game(context.id(), context.name(), era, Optional.ofNullable(family).map(GameContext.Family::name));
    }

    private static Profile profile() {
        Base base = Profiles.base();
        Source source = switch (base.kind()) {
            case ERA -> Source.BUILT_IN;
            case SAVED -> Source.CUSTOM;
            case SERVER -> Source.SERVER;
            case LENT -> Source.OFFERED;
        };
        String bound = Profiles.boundFor();
        return new Profile(base.name(), source, bound.isEmpty() ? Optional.empty() : Optional.of(bound));
    }
}
