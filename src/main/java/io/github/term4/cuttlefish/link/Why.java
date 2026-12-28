package io.github.term4.cuttlefish.link;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.Want;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Where a look's or a rule's value comes from. */
public final class Why {

    private Why() {}

    public record Reason(String key, List<Object> args) {

        static Reason of(String key, Object... args) { return new Reason(key, List.of(args)); }

        public Component text() { return Component.translatable(Texts.key("why." + key), args.toArray()); }
    }

    /** Null while the player's own profile or edit sets it. */
    public static @Nullable Reason look(Setting setting) {
        if (!setting.look() || !Setting.borrowed() || Profiles.modified(setting)) return null;
        Base base = Profiles.base();
        if (base.kind() == Base.Kind.LENT) return Reason.of("lent");
        String game = Profiles.boundFor();
        return game.isEmpty() ? Reason.of("visit", Texts.base(base)) : Reason.of("bound", Texts.base(base), game);
    }

    /** Left on Server, and the server sends a rule that look follows. */
    public static boolean serverSets(Setting setting) {
        Want want = Link.want();
        if (want == null || !setting.value().equals("server")) return false;
        for (Rule rule : Rule.values()) {
            if (rule.look() == setting && want.rules().containsKey(rule.id()) && (!rule.visual() || Setting.SERVER_LOOKS.on())) return true;
        }
        return false;
    }

    /** Null where the server has no say: the player's own pick, or a rule it doesn't use. */
    public static @Nullable Reason rule(Rule rule) {
        Want want = Link.want();
        if (want == null || !want.rules().containsKey(rule.id())) return null;
        if (rule.visual()) {
            if (rule.look() != null && !rule.look().value().equals("server")) return null;
            return Setting.SERVER_LOOKS.on() ? Reason.of("server") : Reason.of("switched_off", Texts.name(Setting.SERVER_LOOKS));
        }
        if (!Setting.SERVER_RULES.on()) return rule.on() ? game("held") : Reason.of("switched_off", Texts.name(Setting.SERVER_RULES));
        if (want.required().contains(rule.id())) return game("required");
        return want.choices().containsKey(rule.id()) ? null : Reason.of("server");
    }

    /** {@code hint} with the reason under it, when there is one. */
    public static Component hint(Component hint, @Nullable Reason why) {
        return why == null ? hint : hint.copy().append("\n\n").append(why.text().copy().withStyle(ChatFormatting.GRAY));
    }

    private static Reason game(String key) {
        GameContext game = Link.context();
        return game == null ? Reason.of(key + ".any") : Reason.of(key, game.name());
    }

    /** A look's value and where it comes from, for chat; a look a rule follows while on "server" explains the rule. */
    public static Component line(Setting setting) {
        for (Rule rule : Rule.values()) if (rule.look() == setting && setting.value().equals("server")) return line(rule);
        Reason why = look(setting);
        Component from = why != null ? why.text()
                : Profiles.modified(setting) ? Reason.of("edited", Texts.base(Profiles.base())).text()
                : Reason.of("own", Texts.base(Profiles.base())).text();
        return chat(Texts.name(setting), Texts.value(setting.value()), from);
    }

    public static Component line(Rule rule) {
        Reason why = rule(rule);
        boolean on = rule.visual() && rule.look() != null ? rule.shown() : rule.on();
        Component from = why != null ? why.text() : Reason.of(on || Link.choices().containsKey(rule.id()) ? "choice" : "unused").text();
        return chat(Texts.rule(rule.id(), Picks.ON), Texts.ruleState(rule.id(), on), from);
    }

    private static Component chat(Component name, Component value, Component from) {
        return Component.translatable(Texts.key("command.why"), name, value).append("\n").append(from.copy().withStyle(ChatFormatting.GRAY));
    }
}
