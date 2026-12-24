package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** The profile each kind of game switches to. A server's own profile is kept for that server only. */
public final class BindingsScreen extends OptionsSubScreen {

    private static final List<String> SECTIONS = List.of("1.8", "1.7", "modern", "custom");

    /** {@code all}: every game the servers listed, instead of the eras and the game in progress. */
    private final boolean all;
    /** Set: one family's modes, on {@code familyServer}. */
    private final GameContext.@Nullable Family family;
    private final @Nullable String familyServer;
    private String query;
    private final String shown;
    /** A base the list keeps to; empty for every base. */
    private final String filter;
    private @Nullable EditBox search;

    public BindingsScreen(@Nullable Screen before) { this(before, false, null, null, "", ""); }

    private BindingsScreen(@Nullable Screen before, boolean all, @Nullable String familyServer, GameContext.@Nullable Family family, String query, String filter) {
        super(before, Minecraft.getInstance().options, family != null ? Component.literal(family.name()) : Texts.text(all ? "bindings.games.title" : "bindings.tab"));
        this.all = all;
        this.familyServer = familyServer;
        this.family = family;
        this.query = query;
        this.shown = query;
        this.filter = filter;
    }

    @Override
    protected void addTitle() {
        if (!all) {
            super.addTitle();
            return;
        }
        LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(5));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(title, font));
        LinearLayout row = header.addChild(LinearLayout.horizontal().spacing(4));
        search = row.addChild(new EditBox(font, 200, 18, Texts.text("bindings.search")));
        search.setHint(Texts.text("bindings.search").copy().withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(query);
        search.setResponder(text -> query = text);
        List<String> bases = new ArrayList<>(List.of(""));
        for (String era : SECTIONS) if (offline().stream().anyMatch(server -> Bindings.known(server).stream().anyMatch(game -> era(List.of(game)).equals(era)))) bases.add(era);
        row.addChild(CycleButton.<String>builder(BindingsScreen::base, filter).withValues(bases).displayOnlyValue()
                .create(0, 0, 106, 18, Texts.text("bindings.filter"), (button, base) -> reopen(query, base)));
        layout.setHeaderHeight(58);
    }

    @Override
    protected void setInitialFocus() {
        if (search != null) setInitialFocus(search);
        else super.setInitialFocus();
    }

    // reopened, not rebuilt: an options screen's layout keeps the old list; and not from the box's own callback, still running
    @Override
    public void tick() {
        super.tick();
        if (!query.equals(shown)) reopen(query, filter);
    }

    private void reopen(String query, String filter) {
        SettingsScreen.open(new BindingsScreen(lastScreen, all, familyServer, family, query, filter));
    }

    private static Component base(String era) { return Texts.text(era.isEmpty() ? "bindings.filter.all" : "bindings.era." + era); }

    /** The servers the list covers: this one, or offline every one that listed its games. */
    private static List<String> offline() {
        return Minecraft.getInstance().level == null ? Bindings.knownServers() : List.of(Link.server());
    }

    @Override
    protected void addOptions() {
        if (family != null && familyServer != null) {
            modes(familyServer, family);
            return;
        }
        String server = Link.server();
        if (all) {
            games();
            return;
        }
        if (!Profiles.listed().isEmpty()) {
            boolean on = Bindings.followsServer(server);
            Component state = Texts.text(on ? "bindings.theirs.on" : "bindings.theirs.off");
            list.addSmall(List.<AbstractWidget>of(Button.builder(Component.translatable(Texts.key("bindings.row"), Texts.text("bindings.theirs"), state),
                    b -> changed(() -> Bindings.followServer(server, !on))).width(310).tooltip(Tooltip.create(Texts.text("bindings.theirs.hint"))).build()));
        }
        for (String era : Profiles.ERAS) {
            Component what = Texts.text("bindings.era." + era);
            row(what, Texts.text("bindings.era.hint"), here(server, era), Texts.text("bindings.none"), Texts.text("bindings.none.hint"), era, picked -> {
                boolean theirs = picked != null && picked.kind() == Base.Kind.SERVER;
                Bindings.set(Bindings.onServer(server, era), theirs ? picked : null);
                if (!theirs) Bindings.set(Bindings.everywhere(era), picked);
            });
        }
        GameContext now = Minecraft.getInstance().level == null ? null : Link.context();
        if (now != null) {
            list.addHeader(Texts.text("bindings.current"));
            game(server, now);
        }
        boolean listed = Minecraft.getInstance().level == null ? !Bindings.knownServers().isEmpty() : !Bindings.known(server).isEmpty();
        if (listed) list.addSmall(List.<AbstractWidget>of(Button.builder(Texts.text("bindings.games.title").copy().append("..."),
                b -> SettingsScreen.open(new BindingsScreen(this, true, null, null, "", ""))).width(310).tooltip(Tooltip.create(Texts.text("bindings.games.hint"))).build()));
    }

    private void games() {
        boolean any = false;
        boolean offline = Minecraft.getInstance().level == null;
        for (String known : offline()) {
            Map<String, List<GameContext>> groups = groups(Bindings.known(known));
            if (groups.isEmpty()) continue;
            if (offline) list.addHeader(Component.literal(Bindings.label(known)));
            for (List<GameContext> group : groups.values()) group(known, group);
            any = true;
        }
        if (!any) list.addHeader(Texts.text("bindings.search.none").copy().withStyle(ChatFormatting.GRAY));
    }

    /** By family, in name order, only those of the filter's base the search finds: by a family's name, a mode's, or the base's. */
    private Map<String, List<GameContext>> groups(List<GameContext> games) {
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

    private static String era(List<GameContext> group) {
        String era = group.getFirst().era();
        return SECTIONS.contains(era) ? era : "custom";
    }

    /** One game as its own row; a family of modes as one row that opens them. */
    private void group(String server, List<GameContext> group) {
        GameContext first = group.getFirst();
        if (first.family() == null || group.size() == 1 && first.family().name().equals(first.name())) {
            game(server, first, null);
            return;
        }
        GameContext.Family family = first.family();
        Base now = Bindings.get(Bindings.family(server, family.id()));
        Component shown = now == null ? eraUse(era(group)) : Component.translatable(Texts.key("bindings.use"), Texts.base(now));
        list.addSmall(List.<AbstractWidget>of(Button.builder(Component.translatable(Texts.key("bindings.row"), Component.literal(family.name()), shown),
                        b -> SettingsScreen.open(new BindingsScreen(this, false, server, family, "", "")))
                .width(310).tooltip(Tooltip.create(Component.translatable(Texts.key("bindings.family.hint"), group.size()))).build()));
    }

    private void modes(String server, GameContext.Family family) {
        List<GameContext> modes = Bindings.known(server).stream().filter(game -> family.equals(game.family())).toList();
        String era = modes.isEmpty() ? "custom" : era(modes);
        String key = Bindings.family(server, family.id());
        Base every = Bindings.get(key);
        row(Texts.text("bindings.family.every"), Component.translatable(Texts.key("bindings.family.every.hint"), family.name()), every,
                eraUse(era), eraHint(era), null, picked -> Bindings.set(key, picked));
        list.addHeader(Texts.text("bindings.modes"));
        Component unset = every == null ? null : Component.translatable(Texts.key("bindings.use"), Texts.base(every));
        for (GameContext mode : modes) game(server, mode, unset);
    }

    private void game(String server, GameContext game) { game(server, game, null); }

    /** {@code inherited}: what the mode's family picked, shown when the mode picks nothing itself. */
    private void game(String server, GameContext game, @Nullable Component inherited) {
        String key = Bindings.game(server, game.id());
        Base theirs = Bindings.theirs(server, game);
        Component unset, unsetHint;
        if (inherited != null && game.family() != null) {
            unset = inherited;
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
        row(Component.translatable(Texts.key("bindings.game"), name), Texts.text("bindings.game.hint"), Bindings.get(key),
                unset, unsetHint, null, picked -> Bindings.set(key, picked));
    }

    private static Component eraUse(String era) {
        return Profiles.ERAS.contains(era) ? Component.translatable(Texts.key("bindings.use"), Texts.text("bindings.era." + era)) : Texts.text("bindings.none");
    }

    private static Component eraHint(String era) {
        return Profiles.ERAS.contains(era) ? Component.translatable(Texts.key("bindings.same.hint"), Texts.text("bindings.era." + era)) : Texts.text("bindings.none.hint");
    }

    private static @Nullable Base here(String server, String era) {
        Base theirs = Bindings.get(Bindings.onServer(server, era));
        return theirs != null ? theirs : Bindings.get(Bindings.everywhere(era));
    }

    /** {@code era}: only the server's profiles of that era are offered; null offers all. */
    private void row(Component what, Component hint, @Nullable Base now, Component unset, Component unsetHint, @Nullable String era,
                     Consumer<@Nullable Base> pick) {
        Component shown = now == null ? unset : Component.translatable(Texts.key("bindings.use"), Texts.base(now));
        Button button = Button.builder(Component.translatable(Texts.key("bindings.row"), what, shown),
                b -> SettingsScreen.open(new Pick(this, what, now, unset, unsetHint, era,
                        chosen -> changed(() -> pick.accept(chosen))))).width(310).tooltip(Tooltip.create(hint)).build();
        list.addSmall(List.<AbstractWidget>of(button));
    }

    private void changed(Runnable change) {
        change.run();
        Bindings.unpin();
        Link.follow();
        // reopened, to read the new binding
        reopen(query, filter);
    }

    /** Every profile a row can switch to, the current one marked. */
    private static final class Pick extends OptionsSubScreen {

        private final @Nullable Base now;
        private final Component unset, unsetHint;
        private final @Nullable String era;
        private final Consumer<@Nullable Base> pick;

        Pick(Screen before, Component what, @Nullable Base now, Component unset, Component unsetHint, @Nullable String era,
             Consumer<@Nullable Base> pick) {
            super(before, Minecraft.getInstance().options, what);
            this.now = now;
            this.unset = unset;
            this.unsetHint = unsetHint;
            this.era = era;
            this.pick = pick;
        }

        @Override
        protected void addOptions() {
            choice(null, unset, unsetHint);
            if (!Profiles.saved().isEmpty()) list.addHeader(Texts.source(Base.Kind.SAVED));
            for (String name : Profiles.saved()) choice(Base.saved(name), Texts.base(Base.saved(name)), Texts.text("bindings.saved.hint"));
            List<ServerProfiles.Listed> theirs = Profiles.listed().stream().filter(profile -> era == null || era.equals(profile.era())).toList();
            if (!theirs.isEmpty()) list.addHeader(Texts.source(Base.Kind.SERVER));
            for (ServerProfiles.Listed profile : theirs) choice(Base.server(profile.name()), Component.literal(profile.name()), Texts.text("bindings.listed.hint"));
            list.addHeader(Texts.source(Base.Kind.ERA));
            for (String era : Profiles.ERAS) choice(Base.era(era), Texts.base(Base.era(era)), Texts.text("profiles.era." + era + ".detail"));
        }

        private void choice(@Nullable Base base, Component name, Component hint) {
            boolean current = base == null ? now == null : base.equals(now);
            Component label = current ? Component.literal("> ").append(name).append(" <").withStyle(ChatFormatting.GREEN) : name;
            List<AbstractWidget> row = new ArrayList<>();
            row.add(Button.builder(label, b -> pick.accept(base)).width(310).tooltip(Tooltip.create(hint)).build());
            list.addSmall(row);
        }
    }
}
