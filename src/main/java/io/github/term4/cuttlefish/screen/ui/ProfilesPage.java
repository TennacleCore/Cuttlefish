package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.CodeScreen;
import io.github.term4.cuttlefish.screen.NameScreen;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Every profile as a card: the player's, the server's and the built-in ones. */
public final class ProfilesPage extends Frame {

    static final String KEY = "profiles";

    private static @Nullable String selected;

    private Widget.Pill use, rename, delete;

    public ProfilesPage(@Nullable Screen before) { super(before, Texts.text("profiles.tab")); }

    @Override
    Object page() { return KEY; }

    @Override
    void header() {
        addHead(new Widget.Pill(Texts.text("profiles.code"), Widget.Pill.Kind.PLAIN, () -> go(new CodeScreen(this))));
        // only a loan is the server's to keep; a game's switch is the player's own binding
        if (Setting.borrowed() && !Profiles.lender().isEmpty()) addFoot(new Widget.Pill(Texts.text("profiles.keep"), Widget.Pill.Kind.PLAIN, () -> {
            Profiles.keep();
            go(new ProfilesPage(before));
        }));
        delete = addFoot(new Widget.Pill(Texts.text("profiles.delete"), Widget.Pill.Kind.DANGER, this::confirmDelete));
        rename = addFoot(new Widget.Pill(Texts.text("profiles.rename"), Widget.Pill.Kind.PLAIN, this::rename));
        use = addFoot(new Widget.Pill(Texts.text("profiles.use"), Widget.Pill.Kind.MAIN, () -> {
            Choice chosen = chosen();
            if (chosen != null) Profiles.use(chosen.base);
            rebuild();
        }));
    }

    @Override
    void build() {
        List<Choice> all = choices();
        if (all.stream().noneMatch(c -> c.id.equals(selected))) selected = all.stream().filter(Choice::inUse).map(c -> c.id).findFirst().orElse(null);
        int columns = cw >= 250 ? 2 : 1;
        List<Controls.Card> cards = new ArrayList<>();
        add(new Caption(Texts.text("profiles.source.yours")));
        for (Choice choice : all) if (choice.base.kind() == Base.Kind.SAVED) cards.add(card(choice));
        cards.add(new Controls.Card(Texts.text("profiles.new"), Component.empty(), null, 0, true, () -> false, () -> {}, this::create));
        grid(cards, columns);
        if (!Profiles.listed().isEmpty()) {
            add(new Caption(Texts.text("profiles.source.server")));
            grid(all.stream().filter(c -> c.base.kind() == Base.Kind.SERVER).map(this::card).toList(), columns);
        }
        add(new Caption(Texts.text("profiles.source.built_in")));
        grid(all.stream().filter(c -> c.base.kind() == Base.Kind.ERA).map(this::card).toList(), columns);
    }

    private List<Choice> choices() {
        List<Choice> out = new ArrayList<>();
        for (String name : Profiles.saved()) out.add(new Choice("saved:" + name, Component.literal(name), differs(Profiles.differences(Profiles.load(name))), name));
        for (var listed : Profiles.listed())
            out.add(new Choice("server:" + listed.name(), Component.literal(listed.name()), Texts.text("profiles.listed.detail"), null));
        for (String era : Profiles.ERAS)
            out.add(new Choice("era:" + era, Texts.value(era), Texts.text("profiles.era." + era + ".detail"), null));
        return out;
    }

    private Controls.Card card(Choice choice) {
        boolean inUse = choice.inUse();
        Component tag = inUse ? Texts.text("profiles.in_use") : choice.base.kind() == Base.Kind.ERA ? Component.empty() : null;
        return new Controls.Card(choice.name, choice.detail, tag, inUse ? Theme.accent() : 0, false, () -> choice.id.equals(selected),
                () -> selected = choice.id, () -> {
                    selected = choice.id;
                    if (!choice.inUse()) Profiles.use(choice.base);
                    rebuild();
                });
    }

    private void grid(List<Controls.Card> cards, int columns) {
        for (int i = 0; i < cards.size(); i += columns) add(new Cards(cards.subList(i, Math.min(cards.size(), i + columns)), columns));
    }

    private static Component differs(int n) {
        return n == 1 ? Texts.text("profiles.saved.detail.one") : Component.translatable(Texts.key("profiles.saved.detail"), n);
    }

    private @Nullable Choice chosen() { return choices().stream().filter(c -> c.id.equals(selected)).findFirst().orElse(null); }

    @Override
    public void tick() {
        super.tick();
        Choice chosen = chosen();
        if (use == null) return;
        use.active = chosen != null && !chosen.inUse();
        delete.active = rename.active = chosen != null && chosen.saved != null;
    }

    @Override
    @Nullable Component hint() {
        if (!Setting.borrowed()) return null;
        String lender = Profiles.lender(), game = Profiles.boundFor();
        if (!lender.isEmpty()) return Component.translatable(Texts.key("profiles.borrowed"), lender);
        Component profile = Texts.base(Profiles.base());
        return game.isEmpty() ? Component.translatable(Texts.key("profiles.visit"), profile) : Component.translatable(Texts.key("profiles.bound"), profile, game);
    }

    private void create() {
        Choice chosen = chosen();
        Base from = chosen == null ? Profiles.base() : chosen.base;
        go(new NameScreen(this, Component.translatable(Texts.key("profiles.new.title"), Texts.base(from)), "",
                name -> Profiles.saved().stream().anyMatch(name::equalsIgnoreCase), name -> {
                    if (!Profiles.create(name, from)) return false;
                    selected = "saved:" + name;
                    return true;
                }));
    }

    private void rename() {
        Choice chosen = chosen();
        if (chosen == null || chosen.saved == null) return;
        String from = chosen.saved;
        go(new NameScreen(this, Component.translatable(Texts.key("profiles.rename.title"), from), from,
                to -> !to.equalsIgnoreCase(from) && Profiles.saved().stream().anyMatch(to::equalsIgnoreCase),
                to -> {
                    if (!to.equals(from) && !Profiles.rename(from, to)) return false;
                    selected = "saved:" + to;
                    return true;
                }));
    }

    private void confirmDelete() {
        Choice chosen = chosen();
        if (chosen == null || chosen.saved == null) return;
        String name = chosen.saved;
        go(new ConfirmScreen(yes -> {
            if (yes) Profiles.delete(name);
            go(this);
        }, Component.translatable(Texts.key("profiles.delete.question"), name), Texts.text("profiles.delete.warning")));
    }

    private record Choice(String id, Component name, Component detail, Base base, @Nullable String saved) {

        Choice(String id, Component name, Component detail, @Nullable String saved) {
            this(id, name, detail, Objects.requireNonNull(Base.decode(id)), saved);
        }

        // the base, with nothing changed
        boolean inUse() { return base.equals(Profiles.base()) && Profiles.changes() == 0; }
    }

    /** One line of cards. */
    private static final class Cards extends Row {

        private final List<Controls.Card> cards;
        private final int columns;

        Cards(List<Controls.Card> cards, int columns) {
            this.cards = cards;
            this.columns = columns;
        }

        @Override
        int height() { return 30; }

        @Override
        boolean card() { return false; }

        @Override
        List<? extends AbstractWidget> widgets() { return cards; }

        @Override
        void place() {
            int each = (w - GAP * (columns - 1)) / columns;
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).setWidth(each);
                cards.get(i).setPosition(x + i * (each + GAP), y);
            }
        }
    }
}
