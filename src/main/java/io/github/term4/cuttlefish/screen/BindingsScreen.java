package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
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

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** The profile each kind of game switches to. A server's own profile is kept for that server only. */
public final class BindingsScreen extends OptionsSubScreen {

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
        row.addChild(CycleButton.<String>builder(Games::base, filter).withValues(Games.bases()).displayOnlyValue()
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

    @Override
    protected void addOptions() {
        if (family != null && familyServer != null) {
            row(Games.every(familyServer, family));
            list.addHeader(Texts.text("bindings.modes"));
            for (GameContext mode : Games.modes(familyServer, family)) row(Games.game(familyServer, mode, family));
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
        Games.eras(server).forEach(this::row);
        GameContext now = Minecraft.getInstance().level == null ? null : Link.context();
        if (now != null) {
            list.addHeader(Texts.text("bindings.current"));
            row(Games.game(server, now, null));
        }
        if (Games.anyListed()) list.addSmall(List.<AbstractWidget>of(Button.builder(Texts.text("bindings.games.title").copy().append("..."),
                b -> SettingsScreen.open(new BindingsScreen(this, true, null, null, "", ""))).width(310).tooltip(Tooltip.create(Texts.text("bindings.games.hint"))).build()));
    }

    private void games() {
        boolean any = false;
        boolean offline = Minecraft.getInstance().level == null;
        for (String known : Games.servers()) {
            Map<String, List<GameContext>> groups = Games.groups(Bindings.known(known), query, filter);
            if (groups.isEmpty()) continue;
            if (offline) list.addHeader(Component.literal(Bindings.label(known)));
            for (List<GameContext> group : groups.values()) group(known, group);
            any = true;
        }
        if (!any) list.addHeader(Texts.text("bindings.search.none").copy().withStyle(ChatFormatting.GRAY));
    }

    /** One game as its own row; a family of modes as one row that opens them. */
    private void group(String server, List<GameContext> group) {
        GameContext.Family family = Games.family(group);
        if (family == null) {
            row(Games.game(server, group.getFirst(), null));
            return;
        }
        list.addSmall(List.<AbstractWidget>of(Button.builder(Component.translatable(Texts.key("bindings.row"), Component.literal(family.name()),
                                Games.familyShown(server, family, group)),
                        b -> SettingsScreen.open(new BindingsScreen(this, false, server, family, "", "")))
                .width(310).tooltip(Tooltip.create(Games.familyHint(group))).build()));
    }

    private void row(Games.Slot slot) {
        Button button = Button.builder(Component.translatable(Texts.key("bindings.row"), slot.what(), slot.shown()),
                b -> SettingsScreen.open(new Pick(this, slot, chosen -> {
                    slot.choose(chosen);
                    reopen(query, filter);
                }))).width(310).tooltip(Tooltip.create(slot.hint())).build();
        list.addSmall(List.<AbstractWidget>of(button));
    }

    private void changed(Runnable change) {
        Games.changed(change);
        // reopened, to read the new binding
        reopen(query, filter);
    }

    /** Every profile a row can switch to, the current one marked. */
    private static final class Pick extends OptionsSubScreen {

        private final Games.Slot slot;
        private final Consumer<@Nullable Base> pick;

        Pick(Screen before, Games.Slot slot, Consumer<@Nullable Base> pick) {
            super(before, Minecraft.getInstance().options, slot.what());
            this.slot = slot;
            this.pick = pick;
        }

        @Override
        protected void addOptions() {
            Base.Kind section = null;
            for (Games.Choice choice : Games.choices(slot)) {
                if (choice.section() != null && choice.section() != section) list.addHeader(Texts.source(choice.section()));
                section = choice.section();
                Component label = Games.current(slot, choice) ? Component.literal("> ").append(choice.name()).append(" <").withStyle(ChatFormatting.GREEN) : choice.name();
                list.addSmall(List.<AbstractWidget>of(Button.builder(label, b -> pick.accept(choice.base())).width(310).tooltip(Tooltip.create(choice.hint())).build()));
            }
        }
    }
}
