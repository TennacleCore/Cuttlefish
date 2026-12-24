package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** What the Game Profiles screens list, whichever style draws them. */
public final class Games {

    public static final List<String> SECTIONS = List.of("1.8", "1.7", "modern", "custom");

    private Games() {}

    /**
     * One profile choice a row offers.
     * {@code era}: only the server's profiles of that era are offered; null offers all.
     */
    public record Slot(Component what, Component hint, @Nullable Base now, Component unset, Component unsetHint, @Nullable String era,
                       Consumer<@Nullable Base> pick) {

        public Component shown() { return now == null ? unset : use(now); }

        public void choose(@Nullable Base chosen) { changed(() -> pick.accept(chosen)); }
    }

    /** A profile a slot can switch to; {@code section} null for the slot's own unset choice. */
    public record Choice(@Nullable Base base, Component name, Component hint, Base.@Nullable Kind section) {}

    public static Component use(Base base) { return Component.translatable(Texts.key("bindings.use"), Texts.base(base)); }

    public static void changed(Runnable change) {
        change.run();
        Bindings.unpin();
        Link.follow();
    }

    /** The servers the list covers: this one, or offline every one that listed its games. */
    public static List<String> servers() {
        return Minecraft.getInstance().level == null ? Bindings.knownServers() : List.of(Link.server());
    }

    public static boolean anyListed() {
        return Minecraft.getInstance().level == null ? !Bindings.knownServers().isEmpty() : !Bindings.known(Link.server()).isEmpty();
    }

    /** "" for every base, then each base some listed game has. */
    public static List<String> bases() {
        List<String> bases = new ArrayList<>(List.of(""));
        for (String era : SECTIONS)
            if (servers().stream().anyMatch(server -> Bindings.known(server).stream().anyMatch(game -> era(List.of(game)).equals(era)))) bases.add(era);
        return bases;
    }

    public static Component base(String era) { return Texts.text(era.isEmpty() ? "bindings.filter.all" : "bindings.era." + era); }

    /** As short as a filter's choices need. */
    public static Component shortBase(String era) {
        return era.isEmpty() ? Texts.text("bindings.filter.any") : era.equals("custom") ? Texts.text("bindings.era.custom") : Texts.value(era);
    }

    public static List<Slot> eras(String server) {
        List<Slot> slots = new ArrayList<>();
        for (String era : Profiles.ERAS) {
            slots.add(new Slot(Texts.text("bindings.era." + era), Texts.text("bindings.era.hint"), here(server, era), Texts.text("bindings.none"),
                    Texts.text("bindings.none.hint"), era, picked -> {
                boolean theirs = picked != null && picked.kind() == Base.Kind.SERVER;
                Bindings.set(Bindings.onServer(server, era), theirs ? picked : null);
                if (!theirs) Bindings.set(Bindings.everywhere(era), picked);
            }));
        }
        return slots;
    }

    private static @Nullable Base here(String server, String era) {
        Base theirs = Bindings.get(Bindings.onServer(server, era));
        return theirs != null ? theirs : Bindings.get(Bindings.everywhere(era));
    }

    /** By family, in name order, only those of the filter's base the search finds: by a family's name, a mode's, or the base's. */
    public static Map<String, List<GameContext>> groups(List<GameContext> games, String query, String filter) {
        Map<String, List<GameContext>> groups = new LinkedHashMap<>();
        for (GameContext game : games) groups.computeIfAbsent(game.family() == null ? "game." + game.id() : game.family().id(), id -> new ArrayList<>()).add(game);
        String find = query.trim().toLowerCase(Locale.ROOT);
        if (!find.isEmpty()) groups.values().removeIf(group -> group.stream().noneMatch(game -> found(game, find)));
        if (!filter.isEmpty()) groups.values().removeIf(group -> !era(group).equals(filter));
        Map<String, List<GameContext>> sorted = new LinkedHashMap<>();
        groups.entrySet().stream().sorted(Map.Entry.comparingByValue((a, b) -> String.CASE_INSENSITIVE_ORDER.compare(name(a), name(b))))
                .forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));
        return sorted;
    }

    private static boolean found(GameContext game, String find) {
        String era = SECTIONS.contains(game.era()) ? Texts.text("bindings.era." + game.era()).getString() : "";
        return (game.name() + "\n" + (game.family() == null ? "" : game.family().name()) + "\n" + era).toLowerCase(Locale.ROOT).contains(find);
    }

    private static String name(List<GameContext> group) {
        GameContext first = group.getFirst();
        return first.family() == null ? first.name() : first.family().name();
    }

    public static String era(List<GameContext> group) {
        String era = group.getFirst().era();
        return SECTIONS.contains(era) ? era : "custom";
    }

    /** The family a group shows as one row; null when it is a single game. */
    public static GameContext.@Nullable Family family(List<GameContext> group) {
        GameContext first = group.getFirst();
        return first.family() == null || group.size() == 1 && first.family().name().equals(first.name()) ? null : first.family();
    }

    public static List<GameContext> modes(String server, GameContext.Family family) {
        return Bindings.known(server).stream().filter(game -> family.equals(game.family())).toList();
    }

    public static Slot every(String server, GameContext.Family family) {
        List<GameContext> modes = modes(server, family);
        String era = modes.isEmpty() ? "custom" : era(modes);
        String key = Bindings.family(server, family.id());
        return new Slot(Texts.text("bindings.family.every"), Component.translatable(Texts.key("bindings.family.every.hint"), family.name()),
                Bindings.get(key), eraUse(era), eraHint(era), null, picked -> Bindings.set(key, picked));
    }

    /** {@code family} set: inside its page, so the mode drops the family's name and shows what every mode picked. */
    public static Slot game(String server, GameContext game, GameContext.@Nullable Family family) {
        String key = Bindings.game(server, game.id());
        Base theirs = Bindings.theirs(server, game);
        Base every = family == null ? null : Bindings.get(Bindings.family(server, family.id()));
        Component unset, unsetHint;
        if (every != null && game.family() != null) {
            unset = use(every);
            unsetHint = Component.translatable(Texts.key("bindings.family.same.hint"), game.family().name());
        } else if (theirs != null) {
            unset = Component.translatable(Texts.key("bindings.same.theirs"), theirs.name());
            unsetHint = Texts.text("bindings.same.theirs.hint");
        } else if (Profiles.ERAS.contains(game.era())) {
            unset = eraUse(game.era());
            unsetHint = eraHint(game.era());
        } else {
            unset = Texts.text("bindings.none");
            unsetHint = Texts.text("bindings.none.hint");
        }
        Component name = family != null && game.name().startsWith(family.name() + " ") ? Component.literal(game.name().substring(family.name().length() + 1))
                : Component.literal(game.name());
        return new Slot(Component.translatable(Texts.key("bindings.game"), name), Texts.text("bindings.game.hint"), Bindings.get(key),
                unset, unsetHint, null, picked -> Bindings.set(key, picked));
    }

    /** What a family's row shows: its own pick, or what its base would use. */
    public static Component familyShown(String server, GameContext.Family family, List<GameContext> group) {
        Base now = Bindings.get(Bindings.family(server, family.id()));
        return now == null ? eraUse(era(group)) : use(now);
    }

    public static Component familyHint(List<GameContext> group) { return Component.translatable(Texts.key("bindings.family.hint"), group.size()); }

    private static Component eraUse(String era) {
        return Profiles.ERAS.contains(era) ? Component.translatable(Texts.key("bindings.use"), Texts.text("bindings.era." + era)) : Texts.text("bindings.none");
    }

    private static Component eraHint(String era) {
        return Profiles.ERAS.contains(era) ? Component.translatable(Texts.key("bindings.same.hint"), Texts.text("bindings.era." + era)) : Texts.text("bindings.none.hint");
    }

    public static List<Choice> choices(Slot slot) {
        List<Choice> out = new ArrayList<>();
        out.add(new Choice(null, slot.unset(), slot.unsetHint(), null));
        for (String name : Profiles.saved()) out.add(new Choice(Base.saved(name), Texts.base(Base.saved(name)), Texts.text("bindings.saved.hint"), Base.Kind.SAVED));
        for (ServerProfiles.Listed profile : Profiles.listed())
            if (slot.era() == null || slot.era().equals(profile.era()))
                out.add(new Choice(Base.server(profile.name()), Component.literal(profile.name()), Texts.text("bindings.listed.hint"), Base.Kind.SERVER));
        for (String era : Profiles.ERAS) out.add(new Choice(Base.era(era), Texts.base(Base.era(era)), Texts.text("profiles.era." + era + ".detail"), Base.Kind.ERA));
        return out;
    }

    public static boolean current(Slot slot, Choice choice) { return choice.base() == null ? slot.now() == null : choice.base().equals(slot.now()); }
}
