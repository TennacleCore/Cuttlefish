package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.link.Why;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.RulesScreen;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** The switches about servers, and the rules this one sets: picks where it offers them, locked where it holds them. */
public final class RulesPage extends Frame {

    static final String KEY = "rules";

    private List<String> shown = List.of();
    private Map<String, Map<String, List<Double>>> choices = Map.of();

    public RulesPage(@Nullable Screen before) { super(before, Texts.text("rules.tab")); }

    @Override
    Object page() { return KEY; }

    @Override
    void build() {
        shown = Link.listed();
        choices = Link.choices();
        for (Setting setting : Setting.Group.MECHANICS.settings()) add(new Toggle(setting));
        if (Minecraft.getInstance().level == null) {
            add(new Note(Texts.text("rules.open.offline"), Theme.FAINT));
            return;
        }
        if (shown.isEmpty()) {
            add(new Note(Texts.text("rules.none"), Theme.FAINT));
            return;
        }
        List<Row> picks = new ArrayList<>(), mechanics = new ArrayList<>(), visuals = new ArrayList<>();
        for (String id : shown) {
            Map<String, List<Double>> keys = choices.get(id);
            Rule rule = Rule.byId(id);
            if (keys == null) {
                if (rule != null && rule.visual() && rule.look() != null) visuals.add(new Linked(rule));
                else if (rule == null || rule.page(Picks.ON) == null) (rule != null && rule.visual() ? visuals : mechanics).add(new Held(id));
            } else keys.forEach((key, offered) -> {
                if (rule == null || rule.page(key) == null) picks.add(new Pick(id, key, offered));
            });
        }
        section(Texts.text(Link.local() ? "rules.local" : "rules.picks"), picks);
        if (Link.held() && !(mechanics.isEmpty() && visuals.isEmpty())) add(new Note(Texts.text("rules.held"), Theme.CHANGED));
        section(Texts.text("rules.mechanics"), mechanics);
        section(Texts.text("rules.visuals"), visuals);
    }

    private void section(Component name, List<Row> rows) {
        if (rows.isEmpty()) return;
        add(new Caption(name));
        rows.forEach(this::add);
    }

    @Override
    public void tick() {
        super.tick();
        if (!shown.equals(Link.listed()) || !choices.equals(Link.choices())) rebuild();
    }

    @Override
    @Nullable Component hint() { return Texts.text("rules.open.hint"); }

    private static int controlWidth(int w) { return Math.clamp(w - 150, 96, 170); }

    /** Allow Server Rules, Allow Server Looks. */
    private static final class Toggle extends Row {

        private final Setting setting;
        private final Controls.Switch control;

        Toggle(Setting setting) {
            this.setting = setting;
            control = new Controls.Switch(Texts.name(setting), setting::on, on -> Profiles.edit(setting, String.valueOf(on)));
        }

        @Override
        int height() { return 20; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control); }

        @Override
        void place() { control.setPosition(x + w - 6 - control.getWidth(), y + 4); }

        @Override
        void draw(Ui ui, boolean hovered) { ui.text(ui.fit(Texts.name(setting), w - 40), x + 10, y + 6, Theme.TEXT); }

        @Override
        @Nullable Component hint(Ui ui) { return Texts.hint(setting); }
    }

    /** A rule the player may set here. */
    private static final class Pick extends Row {

        private final String id, key;
        private final Controls.Choices control;

        Pick(String id, String key, List<Double> offered) {
            this.id = id;
            this.key = key;
            control = new Controls.Choices(offered.stream().map(v -> RulesScreen.label(id, key, v)).toList(),
                    () -> offered.indexOf(Link.picked(id, key)), i -> Link.pick(id, key, offered.get(i)));
        }

        @Override
        int height() { return 20; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control); }

        @Override
        void place() {
            control.setWidth(controlWidth(w));
            control.setPosition(x + w - 6 - control.getWidth(), y + 3);
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            ui.text(ui.fit(Texts.rule(id, key), w - controlWidth(w) - 24), x + 10, y + 6, Theme.TEXT);
        }

        @Override
        @Nullable Component hint(Ui ui) {
            String text = key.equals(Picks.ON) ? "rule." + id : "rule." + id + "." + key;
            return key.equals(Picks.ON) ? why(id, Texts.text(text + ".hint")) : Texts.text(text + ".hint");
        }
    }

    /** On while the server holds it. */
    private static final class Held extends Row {

        private final String id;

        Held(String id) { this.id = id; }

        @Override
        int height() { return 16; }

        @Override
        boolean hoverable() { return false; }

        @Override
        void draw(Ui ui, boolean hovered) {
            Component state = Texts.ruleState(id, true);
            int stateX = x + w - 18 - ui.font.width(state);
            ui.fill(x, y + 3, x + 2, y + 13, Theme.server());
            ui.text(ui.fit(Texts.rule(id, Picks.ON), stateX - x - 16), x + 10, y + 4, Theme.TEXT);
            ui.text(state, stateX, y + 4, Theme.MUTED);
            ui.icon(Ui.Icon.LOCK, x + w - 13, y + 4, Theme.FAINT, 1);
        }

        @Override
        @Nullable Component hint(Ui ui) { return why(id, Texts.text("rule." + id + ".hint")); }
    }

    /** Set by the player's own look: opens where that look is. */
    private final class Linked extends Row {

        private final Rule rule;
        private final Widget.Pill open;

        Linked(Rule rule) {
            this.rule = rule;
            Setting look = Objects.requireNonNull(rule.look());
            open = new Widget.Pill(Texts.group(look.group()).copy().append("..."), Widget.Pill.Kind.PLAIN,
                    () -> go(new LooksPage(before, look.group())));
        }

        @Override
        int height() { return 20; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(open); }

        @Override
        void place() { open.setPosition(x + w - 4 - open.getWidth(), y + 3); }

        @Override
        void draw(Ui ui, boolean hovered) {
            Component state = Texts.ruleState(rule.id(), rule.shown());
            int stateX = open.getX() - 8 - ui.font.width(state);
            ui.text(ui.fit(Texts.rule(rule.id(), Picks.ON), stateX - x - 16), x + 10, y + 6, Theme.TEXT);
            ui.text(state, stateX, y + 6, Theme.MUTED);
        }

        @Override
        @Nullable Component hint(Ui ui) {
            Setting look = Objects.requireNonNull(rule.look());
            Component hint = Texts.text("rule." + rule.id() + ".hint").copy().append(" ")
                    .append(Component.translatable(Texts.key("rules.look"), Texts.name(look), Texts.group(look.group())));
            return Why.hint(hint, Why.rule(rule));
        }
    }

    private static Component why(String id, Component hint) {
        Rule rule = Rule.byId(id);
        return rule == null ? hint : Why.hint(hint, Why.rule(rule));
    }
}
