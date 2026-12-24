package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Bindings;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.screen.Games;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The profile each kind of game switches to; every listed game, or one family's modes. */
public final class GamesPage extends Frame {

    static final String KEY = "games";

    /** The page this one opened from; null on the first. */
    private final @Nullable Screen back;
    private final boolean all;
    private final @Nullable String server;
    private final GameContext.@Nullable Family family;
    private String query = "", filter = "";

    public GamesPage(@Nullable Screen before) { this(before, null, false, null, null); }

    private GamesPage(@Nullable Screen before, @Nullable Screen back, boolean all, @Nullable String server, GameContext.@Nullable Family family) {
        super(before, family != null ? Component.literal(family.name()) : Texts.text(all ? "bindings.games.title" : "bindings.tab"));
        this.back = back;
        this.all = all;
        this.server = server;
        this.family = family;
    }

    /** The names of the rows that pick a profile, in order. */
    public List<String> listed() {
        return rows.stream().map(row -> row instanceof Binding binding ? binding.slot.what().getString()
                : row instanceof FamilyRow group ? group.family.name() : null).filter(java.util.Objects::nonNull).toList();
    }

    /** The middle of a row's choice, by its name; null when not shown. */
    public int @Nullable [] spot(String name) {
        for (Row row : rows) {
            Controls.Select select = row instanceof Binding binding && binding.slot.what().getString().equals(name) ? binding.select
                    : row instanceof FamilyRow group && group.family.name().equals(name) ? group.select : null;
            if (select != null) return new int[] {select.getX() + select.getWidth() / 2, select.getY() + select.getHeight() / 2};
        }
        return null;
    }

    @Override
    Object page() { return KEY; }

    @Override
    void header() {
        if (all) {
            EditBox search = new EditBox(font, 0, 0, 64, 9, Texts.text("ui.search"));
            search.setBordered(false);
            search.setValue(query);
            search.setResponder(text -> {
                if (text.equals(query)) return;
                query = text;
                top();
                rebuild();
            });
            addHead(search);
        }
        if (back != null) addHead(new Widget.Pill(Component.translatable("gui.back"), Widget.Pill.Kind.PLAIN, this::onClose));
        else if (Games.anyListed())
            addHead(new Widget.Pill(Texts.text("bindings.games.title").copy().append("..."), Widget.Pill.Kind.PLAIN,
                    () -> go(new GamesPage(before, this, true, null, null))));
    }

    @Override
    public void onClose() { go(back != null ? back : before); }

    @Override
    void build() {
        if (family != null && server != null) {
            add(new Binding(Games.every(server, family)));
            add(new Caption(Texts.text("bindings.modes")));
            for (GameContext mode : Games.modes(server, family)) add(new Binding(Games.game(server, mode, family)));
            return;
        }
        if (all) {
            games();
            return;
        }
        String here = Link.server();
        if (!Profiles.listed().isEmpty()) add(new Follow(here));
        Games.eras(here).forEach(slot -> add(new Binding(slot)));
        GameContext now = Minecraft.getInstance().level == null ? null : Link.context();
        if (now != null) {
            add(new Caption(Texts.text("bindings.current")));
            add(new Binding(Games.game(here, now, null)));
        }
    }

    private void games() {
        List<String> bases = Games.bases();
        if (bases.size() > 2) add(new Filter(bases));
        boolean offline = Minecraft.getInstance().level == null, any = false;
        for (String known : Games.servers()) {
            Map<String, List<GameContext>> groups = Games.groups(Bindings.known(known), query, filter);
            if (groups.isEmpty()) continue;
            if (offline) add(new Caption(Component.literal(Bindings.label(known))));
            for (List<GameContext> group : groups.values()) {
                GameContext.Family of = Games.family(group);
                add(of == null ? new Binding(Games.game(known, group.getFirst(), null)) : new FamilyRow(known, of, group));
            }
            any = true;
        }
        if (!any) add(new Note(Texts.text("bindings.search.none"), Theme.FAINT));
    }

    private static int controlWidth(int w) { return Math.clamp(w - 150, 96, 170); }

    /** A name on the left, a control at the right. */
    private abstract static class Line extends Row {

        @Override
        int height() { return 20; }

        abstract Component name();

        abstract AbstractWidget control();

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control()); }

        @Override
        void place() {
            AbstractWidget control = control();
            if (!(control instanceof Controls.Switch)) control.setWidth(controlWidth(w));
            control.setPosition(x + w - 6 - control.getWidth(), y + (height() - control.getHeight()) / 2);
        }

        @Override
        void draw(Ui ui, boolean hovered) { ui.text(ui.fit(name(), w - controlWidth(w) - 24), x + 10, y + 6, Theme.TEXT); }
    }

    /** Follows the server's own picks for its games. */
    private final class Follow extends Line {

        private final Controls.Switch control;

        Follow(String server) {
            control = new Controls.Switch(Texts.text("bindings.theirs"), () -> Bindings.followsServer(server), on -> {
                Games.changed(() -> Bindings.followServer(server, on));
                rebuild();
            });
        }

        @Override
        Component name() { return Texts.text("bindings.theirs"); }

        @Override
        AbstractWidget control() { return control; }

        @Override
        @Nullable Component hint(Ui ui) { return Texts.text("bindings.theirs.hint"); }
    }

    /** The base the list keeps to. */
    private final class Filter extends Line {

        private final Controls.Choices control;

        Filter(List<String> bases) {
            control = new Controls.Choices(bases.stream().map(Games::base).toList(), () -> bases.indexOf(filter), i -> {
                filter = bases.get(i);
                top();
                rebuild();
            });
        }

        @Override
        Component name() { return Texts.text("bindings.filter"); }

        @Override
        AbstractWidget control() { return control; }

        @Override
        void place() {
            int left = x + 20 + font.width(name());
            control.setWidth(x + w - 6 - left);
            control.setPosition(left, y + 3);
        }

        @Override
        void draw(Ui ui, boolean hovered) { ui.text(name(), x + 10, y + 6, Theme.TEXT); }
    }

    private final class Binding extends Line {

        private final Games.Slot slot;
        private final Controls.Select select;

        Binding(Games.Slot slot) {
            this.slot = slot;
            select = new Controls.Select(slot.what(), slot::shown, Ui.Icon.DOWN, () -> go(new Pick(before, GamesPage.this, slot)));
        }

        @Override
        Component name() { return slot.what(); }

        @Override
        AbstractWidget control() { return select; }

        @Override
        @Nullable Component hint(Ui ui) { return slot.hint(); }
    }

    /** A family of modes: what it uses, opening its modes. */
    private final class FamilyRow extends Line {

        private final GameContext.Family family;
        private final List<GameContext> group;
        private final Controls.Select select;

        FamilyRow(String server, GameContext.Family family, List<GameContext> group) {
            this.family = family;
            this.group = group;
            Component shown = Games.familyShown(server, family, group);
            select = new Controls.Select(Component.literal(family.name()), () -> shown, Ui.Icon.RIGHT,
                    () -> go(new GamesPage(before, GamesPage.this, false, server, family)));
        }

        @Override
        Component name() { return Component.literal(family.name()); }

        @Override
        AbstractWidget control() { return select; }

        @Override
        @Nullable Component hint(Ui ui) { return Games.familyHint(group); }
    }

    /** Every profile a row can switch to, as cards; the current one marked. */
    public static final class Pick extends Frame {

        private final Screen back;
        private final Games.Slot slot;

        Pick(@Nullable Screen before, Screen back, Games.Slot slot) {
            super(before, slot.what());
            this.back = back;
            this.slot = slot;
        }

        /** The middle of a choice's card, by its name; null when not shown. */
        public int @Nullable [] spot(String name) {
            for (Row row : rows) {
                for (AbstractWidget widget : row.widgets())
                    if (widget instanceof Controls.Card card && card.name.getString().equals(name))
                        return new int[] {card.getX() + card.getWidth() / 2, card.getY() + card.getHeight() / 2};
            }
            return null;
        }

        @Override
        Object page() { return KEY; }

        @Override
        void header() { addHead(new Widget.Pill(Component.translatable("gui.back"), Widget.Pill.Kind.PLAIN, this::onClose)); }

        @Override
        public void onClose() { go(back); }

        @Override
        void build() {
            int columns = cw >= 250 ? 2 : 1;
            List<Controls.Card> cards = new ArrayList<>();
            Base.Kind section = null;
            for (Games.Choice choice : Games.choices(slot)) {
                if (choice.section() != section) {
                    Cards.grid(this, cards, columns);
                    cards = new ArrayList<>();
                    add(new Caption(Texts.source(choice.section())));
                    section = choice.section();
                }
                boolean current = Games.current(slot, choice);
                Runnable take = () -> {
                    slot.choose(choice.base());
                    go(back);
                };
                Controls.Card card = new Controls.Card(choice.name(), choice.hint(), null, 0, false, () -> current, take, take);
                card.hint = choice.hint();
                cards.add(card);
            }
            Cards.grid(this, cards, columns);
        }
    }
}
