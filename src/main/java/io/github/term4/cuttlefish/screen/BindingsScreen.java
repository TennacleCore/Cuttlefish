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
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The profile each kind of game switches to. A server's own profile is kept for that server only. */
public final class BindingsScreen extends OptionsSubScreen {

    /** {@code all}: every game the servers listed, instead of the eras and the game in progress. */
    private final boolean all;

    public BindingsScreen(@Nullable Screen before) { this(before, false); }

    private BindingsScreen(@Nullable Screen before, boolean all) {
        super(before, Minecraft.getInstance().options, Texts.text(all ? "bindings.games.title" : "bindings.tab"));
        this.all = all;
    }

    @Override
    protected void addOptions() {
        String server = Link.server();
        if (all) {
            games(server);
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
        if (listed) list.addSmall(List.<AbstractWidget>of(Button.builder(Texts.text("bindings.games"),
                b -> SettingsScreen.open(new BindingsScreen(this, true))).width(310).tooltip(Tooltip.create(Texts.text("bindings.games.hint"))).build()));
    }

    private void games(String server) {
        if (Minecraft.getInstance().level == null) {
            // offline: every server that listed its games
            for (String known : Bindings.knownServers()) {
                list.addHeader(Component.literal(Bindings.label(known)));
                for (GameContext game : Bindings.known(known)) game(known, game);
            }
            return;
        }
        for (GameContext game : Bindings.known(server)) game(server, game);
    }

    private void game(String server, GameContext game) {
        String key = Bindings.game(server, game.id());
        Base theirs = Bindings.theirs(server, game);
        Component unset, unsetHint;
        if (theirs != null) {
            unset = Component.translatable(Texts.key("bindings.same.theirs"), theirs.name());
            unsetHint = Texts.text("bindings.same.theirs.hint");
        } else if (Profiles.ERAS.contains(game.era())) {
            Component era = Texts.text("bindings.era." + game.era());
            unset = Component.translatable(Texts.key("bindings.same"), era);
            unsetHint = Component.translatable(Texts.key("bindings.same.hint"), era);
        } else {
            unset = Texts.text("bindings.none");
            unsetHint = Texts.text("bindings.none.hint");
        }
        row(Component.translatable(Texts.key("bindings.game"), game.name()), Texts.text("bindings.game.hint"), Bindings.get(key),
                unset, unsetHint, null, picked -> Bindings.set(key, picked));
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
        SettingsScreen.open(new BindingsScreen(lastScreen, all));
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
