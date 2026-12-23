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

    public BindingsScreen(@Nullable Screen before) {
        super(before, Minecraft.getInstance().options, Texts.text("bindings.tab"));
    }

    @Override
    protected void addOptions() {
        String server = Link.server();
        for (String era : Profiles.ERAS) {
            Component what = Texts.text("bindings.era." + era);
            row(what, Texts.text("bindings.era.hint"), here(server, era), Texts.text("bindings.none"), true, picked -> {
                boolean theirs = picked != null && picked.kind() == Base.Kind.SERVER;
                Bindings.set(Bindings.onServer(server, era), theirs ? picked : null);
                if (!theirs) Bindings.set(Bindings.everywhere(era), picked);
            });
        }
        GameContext game = Link.context();
        if (game == null || !Profiles.ERAS.contains(game.era())) return;
        String key = Bindings.game(server, game.id());
        row(Component.translatable(Texts.key("bindings.game"), game.name()), Texts.text("bindings.game.hint"), Bindings.get(key),
                Component.translatable(Texts.key("bindings.same"), Texts.text("bindings.era." + game.era())), true,
                picked -> Bindings.set(key, picked));
    }

    private static @Nullable Base here(String server, String era) {
        Base theirs = Bindings.get(Bindings.onServer(server, era));
        return theirs != null ? theirs : Bindings.get(Bindings.everywhere(era));
    }

    private void row(Component what, Component hint, @Nullable Base now, Component unset, boolean listed, Consumer<@Nullable Base> pick) {
        Component shown = now == null ? unset : Texts.base(now);
        Button button = Button.builder(Component.translatable(Texts.key("bindings.row"), what, shown),
                b -> SettingsScreen.open(new Pick(this, what, now, unset, listed, chosen -> {
                    pick.accept(chosen);
                    Bindings.unpin();
                    Link.follow();
                    // reopened, to read the new binding
                    SettingsScreen.open(new BindingsScreen(lastScreen));
                }))).width(310).tooltip(Tooltip.create(hint)).build();
        list.addSmall(List.<AbstractWidget>of(button));
    }

    /** Every profile a row can switch to, the current one marked. */
    private static final class Pick extends OptionsSubScreen {

        private final @Nullable Base now;
        private final Component unset;
        private final boolean listed;
        private final Consumer<@Nullable Base> pick;

        Pick(Screen before, Component what, @Nullable Base now, Component unset, boolean listed, Consumer<@Nullable Base> pick) {
            super(before, Minecraft.getInstance().options, what);
            this.now = now;
            this.unset = unset;
            this.listed = listed;
            this.pick = pick;
        }

        @Override
        protected void addOptions() {
            choice(null, unset, Texts.text("bindings.none.hint"));
            for (String era : Profiles.ERAS) choice(Base.era(era), Texts.base(Base.era(era)), Texts.text("profiles.era." + era + ".detail"));
            for (String name : Profiles.saved()) choice(Base.saved(name), Texts.base(Base.saved(name)), Texts.text("bindings.saved.hint"));
            if (listed) for (ServerProfiles.Listed profile : Profiles.listed())
                choice(Base.server(profile.name()), Texts.base(Base.server(profile.name())), Texts.text("bindings.listed.hint"));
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
