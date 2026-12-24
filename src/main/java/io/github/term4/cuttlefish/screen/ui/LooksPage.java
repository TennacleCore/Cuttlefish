package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.link.Why;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.Overlaps;
import io.github.term4.cuttlefish.screen.RulesScreen;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A category of settings, or every setting a search matches. */
public final class LooksPage extends Frame {

    // kept while the game runs, so reopening lands where the player was
    static Setting.Group last = Setting.Group.HANDS;
    private static boolean advanced;
    private static String query = "";

    private final Setting.Group group;
    private List<String> listed = List.of();
    private Map<String, Map<String, List<Double>>> choices = Map.of();
    private Widget.Pill undo;

    public LooksPage(@Nullable Screen before) { this(before, last); }

    public LooksPage(@Nullable Screen before, Setting.Group group) {
        super(before, Texts.group(group));
        this.group = group;
        if (group != Setting.Group.INTERFACE) last = group;
    }

    public Setting.Group group() { return group; }

    /** The settings the page shows, in order. */
    public List<Setting> listed() { return rows.stream().filter(Line.class::isInstance).map(row -> ((Line) row).setting).toList(); }

    /** The middle of one of a setting's choices as drawn, or of its reset arrow for null; null when not shown. */
    public int @Nullable [] spot(Setting setting, @Nullable String option) {
        for (Row row : rows) {
            if (!(row instanceof Line line) || line.setting != setting) continue;
            if (option == null) return middle(line.reset);
            if (line.control instanceof Controls.Choices choices) {
                int i = line.options.indexOf(option);
                return i < 0 ? null : choices.middle(i);
            }
            return middle(line.control);
        }
        return null;
    }

    private static int[] middle(AbstractWidget widget) { return new int[] {widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2}; }

    @Override
    Object page() { return query.isEmpty() ? group : "search"; }

    @Override
    Component heading() { return query.isEmpty() ? title : Texts.text("ui.search"); }

    @Override
    void header() {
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
        undo = addHead(new Widget.Pill(Texts.text("customize.revert"), Widget.Pill.Kind.PLAIN, () -> Profiles.undo(session)));
        Widget.Pill[] more = new Widget.Pill[1];
        more[0] = addHead(new Widget.Pill(Texts.text("customize.advanced"), kind(), () -> {
            advanced = !advanced;
            more[0].kind = kind();
            rebuild();
        }));
    }

    private static Widget.Pill.Kind kind() { return advanced ? Widget.Pill.Kind.ON : Widget.Pill.Kind.PLAIN; }

    @Override
    void build() {
        listed = Link.listed();
        choices = Link.choices();
        if (!query.isEmpty()) {
            search();
            return;
        }
        for (Setting setting : group.settings())
            if (!setting.advanced() || advanced || session.changed(setting)) add(new Line(setting));
        boolean heading = false;
        for (Rule rule : Rule.values()) {
            if (!listed.contains(rule.id())) continue;
            for (String key : rule.keysOn(group)) {
                if (rule.advanced(key) && !advanced) continue;
                if (!heading) add(new Caption(Texts.text(Link.local() ? "rules.local" : "customize.server")));
                heading = true;
                add(new ServerLine(rule, key));
            }
        }
    }

    private void search() {
        String wanted = query.toLowerCase(Locale.ROOT);
        boolean any = false;
        for (Setting.Group each : Setting.Group.values()) {
            List<Setting> found = new ArrayList<>();
            for (Setting setting : each.settings())
                if (Texts.name(setting).getString().toLowerCase(Locale.ROOT).contains(wanted)
                        || Texts.hint(setting).getString().toLowerCase(Locale.ROOT).contains(wanted)) found.add(setting);
            if (found.isEmpty()) continue;
            add(new Caption(Texts.group(each)));
            for (Setting setting : found) add(new Line(setting));
            any = true;
        }
        if (!any) add(new Note(Texts.text("ui.search.none"), Theme.FAINT));
    }

    @Override
    public void tick() {
        super.tick();
        if (!session.holds()) session = Profiles.mark();
        if (undo != null) undo.active = session.changes() > 0;
        if (!listed.equals(Link.listed()) || !choices.equals(Link.choices())) rebuild();
    }

    // ---- rows

    private static final int RESET = 14;

    private static int controlWidth(int w) { return Math.clamp(w - 170, 96, 210); }

    /** One setting: its name, its choices, and a way back to how it was. */
    private final class Line extends Row {

        private final Setting setting;
        private final List<String> options;
        private final Widget control;
        private final Widget.IconButton reset;
        private final @Nullable String overlap;

        Line(Setting setting) {
            this.setting = setting;
            overlap = Overlaps.by(setting);
            Setting.Range range = setting.range();
            options = range != null ? List.of() : SettingsScreen.order(setting);
            if (range != null) {
                control = new Controls.Slider(Texts.name(setting), () -> (setting.number() - range.min()) / (range.max() - range.min()),
                        v -> Profiles.edit(setting, String.valueOf(range.min() + v * (range.max() - range.min()))),
                        setting == Setting.OPACITY ? () -> Math.round(setting.number() * 100) + "%" : setting::value);
            } else if (options.equals(List.of("false", "true"))) {
                control = new Controls.Switch(Texts.name(setting), setting::on, on -> Profiles.edit(setting, String.valueOf(on)));
            } else {
                Controls.Choices choices = new Controls.Choices(options.stream().map(o -> SettingsScreen.segmentName(setting, o)).toList(),
                        () -> options.indexOf(setting.value()), i -> Profiles.edit(setting, options.get(i)));
                if (setting == Setting.ACCENT) choices.colors = options.stream().mapToInt(Theme::accent).toArray();
                control = choices;
            }
            reset = new Widget.IconButton(Ui.Icon.RESET, Texts.text("customize.revert"), () -> Profiles.edit(setting, session.value(setting)));
        }

        @Override
        int height() { return 20; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control, reset); }

        private int cw;

        /** The usual width, or what the choices need, short of squeezing the name. */
        private int width() {
            int base = controlWidth(w);
            if (!(control instanceof Controls.Choices choices) || choices.colors != null) return base;
            int room = w - 4 - RESET - 2 - 6 - 10 - (setting.parent() != null ? 10 : 0) - net.minecraft.client.Minecraft.getInstance().font.width(Texts.name(setting));
            return Math.max(base, Math.min(choices.needed(), room));
        }

        @Override
        void place() {
            cw = width();
            int right = x + w - 4 - RESET - 2;
            if (control instanceof Controls.Switch) control.setPosition(right - control.getWidth(), y + 4);
            else {
                control.setWidth(cw);
                control.setPosition(right - cw, y + 3);
            }
            reset.setPosition(x + w - 3 - RESET, y + 3);
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            boolean changed = session.changed(setting);
            reset.shown(changed);
            if (changed) ui.box(x + 3, y + 8, 4, 4, Theme.CHANGED);
            int indent = setting.parent() != null ? 10 : 0, textX = x + 10 + indent;
            int limit = x + w - 4 - RESET - 2 - cw - 6 - textX;
            ui.text(ui.fit(Texts.name(setting), limit), textX, y + 6, overlap == null ? Theme.TEXT : Theme.CHANGED);
        }

        @Override
        @Nullable Component hint(Ui ui) {
            Component hint = Texts.hint(setting);
            if (control instanceof Controls.Choices choices && choices.isMouseOver(ui.mouseX, ui.mouseY)) {
                int i = choices.at(ui.mouseX);
                if (i >= 0) hint = Texts.hint(setting, options.get(i));
            }
            if (overlap != null) hint = hint.copy().append(" ").append(Component.translatable(Texts.key("customize.overlap"), overlap));
            return Why.hint(hint, Why.look(setting));
        }
    }

    /** A rule's key the server sets on this page: a pick where it offers one, else held. */
    private final class ServerLine extends Row {

        private final Rule rule;
        private final String key, text;
        private final @Nullable List<Double> offered;
        private final Controls.Choices control;

        ServerLine(Rule rule, String key) {
            this.rule = rule;
            this.key = key;
            this.text = key.equals(Picks.ON) ? "rule." + rule.id() : "rule." + rule.id() + "." + key;
            this.offered = choices.getOrDefault(rule.id(), Map.of()).get(key);
            if (offered != null) {
                control = new Controls.Choices(offered.stream().map(v -> RulesScreen.label(rule.id(), key, v)).toList(),
                        () -> offered.indexOf(Link.picked(rule.id(), key)), i -> Link.pick(rule.id(), key, offered.get(i)));
            } else {
                control = new Controls.Choices(List.of(held()), () -> 0, i -> {});
                control.locked = true;
            }
        }

        private Component held() {
            return key.equals(Picks.ON) ? Texts.ruleState(rule.id(), rule.on()) : RulesScreen.label(rule.id(), key, rule.get(key));
        }

        @Override
        int height() { return 20; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control); }

        @Override
        void place() {
            int cw = controlWidth(w);
            control.setWidth(cw);
            control.setPosition(x + w - 4 - RESET - 2 - cw, y + 3);
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            ui.fill(x, y + 3, x + 2, y + 17, Theme.server());
            int limit = w - 4 - RESET - 2 - controlWidth(w) - 6 - 10;
            ui.text(ui.fit(Texts.rule(rule.id(), key), limit), x + 10, y + 6, Theme.TEXT);
            if (offered == null) {
                if (control.isMouseOver(ui.mouseX, ui.mouseY)) return;
                ui.icon(Ui.Icon.LOCK, x + w - 3 - RESET + 3, y + 6, Theme.FAINT, 1);
            }
        }

        @Override
        @Nullable Component hint(Ui ui) {
            Component hint = Texts.text(text + ".hint");
            if (offered == null) hint = hint.copy().append(" ").append(Texts.text("customize.server.hint"));
            return key.equals(Picks.ON) ? Why.hint(hint, Why.rule(rule)) : hint;
        }
    }
}
