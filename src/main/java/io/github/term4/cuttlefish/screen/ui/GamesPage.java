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

/** The profile each kind of game switches to; or every listed game, a family's modes folding out under it. */
public final class GamesPage extends Frame {

    static final String KEY = "games";

    /** The page this one opened from; null on the first. */
    private final @Nullable Screen back;
    private final boolean all;
    // kept while the game runs; server and family id
    private static final java.util.Set<String> opened = new java.util.HashSet<>();
    private String query = "", filter = "";

    public GamesPage(@Nullable Screen before) { this(before, null, false); }

    /** Every listed game, opened over Game Profiles. */
    public static GamesPage all(@Nullable Screen before) {
        GamesPage games = new GamesPage(before);
        return new GamesPage(before, games, true);
    }

    private GamesPage(@Nullable Screen before, @Nullable Screen back, boolean all) {
        super(before, Texts.text(all ? "bindings.games.title" : "bindings.tab"));
        this.back = back;
        this.all = all;
    }

    /** The names of the rows that pick a profile, in order. */
    public List<String> listed() {
        return rows.stream().map(row -> row instanceof Binding binding ? binding.slot.what().getString()
                : row instanceof FamilyRow group ? group.family.name() : null).filter(java.util.Objects::nonNull).toList();
    }

    /** The middle of a family's fold arrow, by its name; null when not shown. */
    public int @Nullable [] fold(String name) {
        for (Row row : rows) if (row instanceof FamilyRow group && group.family.name().equals(name)) return group.foldSpot();
        return null;
    }

    /** The middle of a row's choice, by its name; null when not shown. */
    /** The middle of the Base filter's tab for {@code base}, "" for all. */
    public int @Nullable [] filterSpot(String base) {
        for (Row row : rows) if (row instanceof Filter filter) return filter.control.middle(filter.bases.indexOf(base));
        return null;
    }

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
        if (back == null && Games.anyListed())
            addHead(new Widget.Pill(Texts.text("bindings.games.title").copy().append("..."), Widget.Pill.Kind.PLAIN,
                    () -> go(new GamesPage(before, this, true))));
    }

    @Override
    void leave() { go(back != null ? back : before); }

    @Override
    @Nullable Runnable back() { return back == null ? null : this::onClose; }

    public boolean menuOpen() { return dropdownOpen(); }

    @Override
    void build() {
        if (all) {
            games();
            return;
        }
        String here = Link.server();
        if (!Profiles.listed().isEmpty()) add(new Follow(here));
        Games.eras(here).forEach(slot -> add(new Binding(slot, null)));
        GameContext now = Minecraft.getInstance().level == null ? null : Link.context();
        if (now != null) {
            add(new Caption(Texts.text("bindings.current")));
            GameContext listed = Bindings.known(here).stream().filter(game -> game.id().equals(now.id())).findFirst().orElse(now);
            add(new Binding(Games.game(here, now, null), List.of(listed)));
        }
    }

    private void games() {
        List<String> bases = new ArrayList<>(List.of(""));
        bases.addAll(Games.SECTIONS);
        add(new Filter(bases));
        boolean offline = Minecraft.getInstance().level == null, any = false;
        for (String known : Games.servers()) {
            Map<String, List<GameContext>> groups = Games.groups(Bindings.known(known), query, filter);
            if (groups.isEmpty()) continue;
            if (offline) add(new Caption(Component.literal(Bindings.label(known))));
            for (List<GameContext> group : groups.values()) {
                GameContext.Family of = Games.family(group);
                if (of == null) {
                    add(new Binding(Games.game(known, group.getFirst(), null), group));
                    continue;
                }
                List<GameContext> modes = opened.contains(known + "/" + of.id()) ? Games.modes(known, of) : List.of();
                add(new FamilyRow(known, of, group, modes.size()));
                for (GameContext mode : modes) add(new Binding(Games.game(known, mode, of), null).indented());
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

        /** The games whose base shows after the name. */
        @Nullable List<GameContext> tagged() { return null; }

        int indent;

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control()); }

        @Override
        void place() {
            AbstractWidget control = control();
            if (!(control instanceof Controls.Switch)) control.setWidth(controlWidth(w));
            control.setPosition(x + w - 6 - control.getWidth(), y + (height() - control.getHeight()) / 2);
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            List<GameContext> tagged = tagged();
            String era = tagged == null ? null : Games.era(tagged);
            Component tag = era == null ? null : Games.base(era);
            int tagWidth = tag == null ? 0 : Ui.tagWidth(tag) + 6;
            int nx = x + 10 + indent;
            Component name = ui.fit(name(), w - controlWidth(w) - 24 - indent - tagWidth);
            ui.text(name, nx, y + 6, Theme.TEXT);
            if (tag == null) return;
            ui.tag(tag, nx + Ui.width(name) + 6, y + 4, Theme.era(era, tagged.getFirst().color()));
        }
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
        private final List<String> bases;

        Filter(List<String> bases) {
            this.bases = bases;
            control = new Controls.Choices(bases.stream().map(Games::shortBase).toList(), () -> bases.indexOf(filter), i -> {
                filter = bases.get(i);
                top();
                rebuild();
            }).kept("games.filter");
            control.fills = Theme.fills(bases);
        }

        @Override
        Component name() { return Texts.text("bindings.filter"); }

        @Override
        AbstractWidget control() { return control; }

        @Override
        void place() {
            int left = x + 20 + Ui.width(name());
            control.setWidth(x + w - 6 - left);
            control.setPosition(left, y + 3);
        }

        @Override
        void draw(Ui ui, boolean hovered) { ui.text(name(), x + 10, y + 6, Theme.TEXT); }
    }

    private final class Binding extends Line {

        private final Games.Slot slot;
        private final @Nullable List<GameContext> tagged;
        private final Controls.Select select;

        Binding(Games.Slot slot, @Nullable List<GameContext> tagged) {
            this.slot = slot;
            this.tagged = tagged;
            Controls.Select[] self = new Controls.Select[1];
            select = self[0] = new Controls.Select(slot.what(), slot::shown, Ui.Icon.DOWN, () -> openOverlay(new Menu(self[0], choices(slot))));
        }

        @Override
        @Nullable List<GameContext> tagged() { return tagged; }

        Binding indented() {
            indent = 22;
            return this;
        }

        // drawn on its family's panel
        @Override
        boolean card() { return indent == 0; }

        @Override
        void draw(Ui ui, boolean hovered) {
            if (indent > 0 && hovered) ui.box(x + 18, y, w - 18, height(), Theme.rowHover());
            super.draw(ui, hovered);
        }

        @Override
        Component name() { return slot.what(); }

        @Override
        AbstractWidget control() { return select; }

        @Override
        @Nullable Component hint(Ui ui) { return slot.hint(); }
    }

    /** A family of modes: what every mode uses; its arrow folds the modes out below. */
    private final class FamilyRow extends Line {

        private final GameContext.Family family;
        private final List<GameContext> group;
        private final String key;
        private final Controls.Select select;
        private final Widget fold;

        private final int modes;

        FamilyRow(String server, GameContext.Family family, List<GameContext> group, int modes) {
            this.family = family;
            this.group = group;
            this.modes = modes;
            key = server + "/" + family.id();
            Games.Slot every = Games.every(server, family);
            Controls.Select[] self = new Controls.Select[1];
            select = self[0] = new Controls.Select(Component.literal(family.name()), () -> Games.familyShown(server, family, group), Ui.Icon.DOWN,
                    () -> openOverlay(new Menu(self[0], choices(every))));
            fold = new Widget(0, 20, Component.literal(family.name())) {
                @Override
                void draw(Ui ui, boolean hovered) {}

                @Override
                void click(double mouseX, double mouseY) {
                    if (!opened.remove(key)) opened.add(key);
                    rebuild();
                }
            };
        }

        @Override
        Component name() { return Component.literal(family.name()); }

        @Override
        @Nullable List<GameContext> tagged() { return group; }

        @Override
        AbstractWidget control() { return select; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(fold, select); }

        @Override
        void place() {
            super.place();
            indent = 12;
            fold.setWidth(select.getX() - 4 - x);
            fold.setPosition(x, y);
        }

        @Override
        boolean card() { return false; }

        @Override
        int extent() { return height() + modes * (height() + GAP); }

        @Override
        void draw(Ui ui, boolean hovered) {
            int whole = extent();
            ui.box(x, y, w, whole, Theme.row());
            if (hovered) ui.box(x, y, w, height(), Theme.rowHover());
            if (modes > 0) ui.fill(x + 10, y + height() + 2, x + 11, y + whole - 6, Theme.edge());
            ui.icon(opened.contains(key) ? Ui.Icon.DOWN : Ui.Icon.RIGHT, x + 7, y + 6, hovered ? Theme.TEXT : Theme.MUTED, 1);
            super.draw(ui, hovered);
        }

        @Override
        @Nullable Component hint(Ui ui) { return Games.familyHint(group); }

        int[] foldSpot() { return new int[] {fold.getX() + 10, fold.getY() + 10}; }
    }

    /** Every profile a row can switch to, by kind; the current one checked. */
    private List<Menu.Item> choices(Games.Slot slot) {
        List<Menu.Item> items = new ArrayList<>();
        Base.Kind section = null;
        for (Games.Choice choice : Games.choices(slot)) {
            if (choice.section() != section && choice.section() != null) items.add(Menu.Item.caption(Texts.source(choice.section())));
            section = choice.section();
            items.add(Menu.Item.of(choice.name(), Games.current(slot, choice), choice.hint(), () -> {
                slot.choose(choice.base());
                rebuild();
            }));
        }
        return items;
    }
}
