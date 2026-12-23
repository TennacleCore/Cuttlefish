package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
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
import java.util.Objects;

/** Which profile each kind of game uses: everywhere, then on this server, then this game. A click picks the next. */
public final class BindingsScreen extends OptionsSubScreen {

    private final boolean first;

    /** {@code first}: opened by the server's list on the player's first visit. */
    public BindingsScreen(@Nullable Screen before, boolean first) {
        super(before, Minecraft.getInstance().options, Texts.text("bindings.tab"));
        this.first = first;
    }

    @Override
    protected void addOptions() {
        String server = Link.server();
        GameContext context = Link.context();
        boolean here = !Profiles.listed().isEmpty() || context != null;
        if (first) {
            list.addHeader(Component.translatable(Texts.key("bindings.first"), server));
            list.addHeader(Texts.text("bindings.first.more"));
        }
        // a first visit is about this server's
        if (!first) everywhere();
        if (here) {
            list.addHeader(Component.translatable(Texts.key("bindings.server"), server));
            for (String era : Profiles.ERAS) row(Bindings.onServer(server, era), Texts.text("bindings.era." + era), true);
            if (context != null) row(Bindings.game(server, context.id()), Component.translatable(Texts.key("bindings.game"), context.name()), true);
        }
        if (first) everywhere();
    }

    private void everywhere() {
        list.addHeader(Texts.text("bindings.everywhere"));
        for (String era : Profiles.ERAS) row(Bindings.everywhere(era), Texts.text("bindings.era." + era), false);
    }

    private void row(String key, Component what, boolean scoped) {
        List<@Nullable Base> choices = choices(scoped);
        Button button = Button.builder(label(what, Bindings.get(key), scoped), b -> {
            int at = choices.indexOf(Bindings.get(key));
            Base next = choices.get((at + 1) % choices.size());
            Bindings.set(key, next);
            b.setMessage(label(what, next, scoped));
            Bindings.unpin();
            Link.follow();
        }).width(310).tooltip(Tooltip.create(Texts.text(scoped ? "bindings.scoped.hint" : "bindings.hint"))).build();
        list.addSmall(List.<AbstractWidget>of(button));
    }

    private static List<@Nullable Base> choices(boolean scoped) {
        List<@Nullable Base> out = new ArrayList<>();
        out.add(null);
        for (String era : Profiles.ERAS) out.add(Base.era(era));
        for (String name : Profiles.saved()) out.add(Base.saved(name));
        if (scoped) for (ServerProfiles.Listed profile : Profiles.listed()) out.add(Base.server(profile.name()));
        return out;
    }

    private static Component label(Component what, @Nullable Base bound, boolean scoped) {
        Component to = bound == null ? Texts.text(scoped ? "bindings.same" : "bindings.none") : Texts.base(bound);
        return Component.translatable(Texts.key("bindings.row"), what, Objects.requireNonNull(to));
    }
}
