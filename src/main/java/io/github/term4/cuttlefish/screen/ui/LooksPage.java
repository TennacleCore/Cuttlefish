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
        if (group != Setting.Group.INTERFACE) {
            last = group;
            landing = group;
        }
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

    /** The middle of the Advanced fold, or null without one. */
    public int @Nullable [] fold() {
        for (Row row : rows) if (row instanceof Fold fold) return middle(fold.toggle);
        return null;
    }

    private static int[] middle(AbstractWidget widget) { return new int[] {widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2}; }

    @Override
    Object page() { return query.isEmpty() ? group : "search"; }

    @Override
    Component heading() { return query.isEmpty() ? title : Texts.text("ui.search"); }

    @Override
    @Nullable Component headingTag() {
        if (!query.isEmpty()) return null;
        return inProfiles(group) ? Component.translatable(Texts.key("ui.in_profile"), Texts.base(Profiles.base())) : Texts.text("ui.every_profile");
    }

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
    }

    @Override
    void build() {
        listed = Link.listed();
        choices = Link.choices();
        if (!query.isEmpty()) {
            search();
            return;
        }
        if (inProfiles(group)) add(new EraLine());
        List<Setting> more = new ArrayList<>();
        for (Setting setting : group.settings()) {
            if (setting.advanced()) more.add(setting);
            else add(new Line(setting));
        }
        List<Map.Entry<Rule, String>> moreRules = new ArrayList<>();
        boolean heading = false;
        for (Rule rule : Rule.values()) {
            if (!listed.contains(rule.id())) continue;
            for (String key : rule.keysOn(group)) {
                if (rule.advanced(key)) {
                    moreRules.add(Map.entry(rule, key));
                    continue;
                }
                if (!heading) add(new Caption(serverCaption()));
                heading = true;
                add(new ServerLine(rule, key));
            }
        }
        if (more.isEmpty() && moreRules.isEmpty()) return;
        add(new Fold(more));
        if (!advanced) return;
        for (Setting setting : more) add(new Line(setting));
        if (!moreRules.isEmpty()) add(new Caption(serverCaption()));
        for (Map.Entry<Rule, String> entry : moreRules) add(new ServerLine(entry.getKey(), entry.getValue()));
    }

    private static Component serverCaption() { return Texts.text(Link.local() ? "rules.local" : "customize.server"); }

    /** Opens and closes the page's fine tuning; marked when one of it differs from the profile. */
    private final class Fold extends Row {

        private final List<Setting> settings;
        private final Widget toggle;

        Fold(List<Setting> settings) {
            this.settings = settings;
            toggle = new Widget(0, 16, Texts.text("customize.advanced")) {
                @Override
                void draw(Ui ui, boolean hovered) {}

                @Override
                void click(double mouseX, double mouseY) {
                    advanced = !advanced;
                    rebuild();
                }
            };
        }

        @Override
        int height() { return 16; }

        @Override
        boolean card() { return false; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(toggle); }

        @Override
        void place() {
            toggle.setWidth(w);
            toggle.setPosition(x, y);
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int color = hovered ? Theme.TEXT : Theme.MUTED;
            if (hovered) ui.box(x, y, w, 16, Theme.row());
            ui.icon(advanced ? Ui.Icon.DOWN : Ui.Icon.RIGHT, x + 4, y + 4, color, 1);
            Component name = Texts.text("customize.advanced");
            ui.text(name, x + 16, y + 4, color);
            if (settings.stream().anyMatch(Profiles::modified)) ui.box(x + 20 + Ui.width(name), y + 6, 4, 4, Theme.CHANGED);
        }

        @Override
        @Nullable Component hint(Ui ui) { return Texts.text("customize.advanced.fold.hint"); }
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
    private static final String CUSTOM = "custom";

    private static int controlWidth(int w) { return Math.clamp(w - 170, 96, 210); }

    /** One setting: its name, its choices, and a way back to how it was. */
    private final class Line extends Row {

        private final Setting setting;
        private final List<String> options;
        private final Widget control;
        private final Widget.IconButton reset;
        private final @Nullable String overlap;
        /** For a two-way look: the option the switch turns on. */
        private final @Nullable String other;

        Line(Setting setting) {
            this.setting = setting;
            overlap = Overlaps.by(setting);
            Setting.Range range = setting.range();
            List<String> order = range != null ? List.of() : SettingsScreen.order(setting);
            if (setting.colors()) {
                order = new ArrayList<>(order);
                order.add(CUSTOM);
            }
            options = order;
            other = options.size() == 2 && options.contains("modern") && !setting.options().contains("server")
                    ? options.get(options.get(0).equals("modern") ? 1 : 0) : null;
            if (range != null) {
                control = new Controls.Slider(Texts.name(setting), () -> (setting.number() - range.min()) / (range.max() - range.min()),
                        v -> Profiles.edit(setting, String.valueOf(range.min() + v * (range.max() - range.min()))),
                        setting == Setting.OPACITY ? () -> Math.round(setting.number() * 100) + "%" : setting::value);
            } else if (options.equals(List.of("false", "true"))) {
                control = new Controls.Switch(Texts.name(setting), setting::on, on -> Profiles.edit(setting, String.valueOf(on)));
            } else if (other != null) {
                control = new Controls.Switch(Texts.name(setting), () -> setting.value().equals(other), on -> Profiles.edit(setting, on ? other : "modern"));
            } else {
                Controls.Choices choices = new Controls.Choices(options.stream().map(o -> SettingsScreen.segmentName(setting, o)).toList(),
                        this::chosen, this::choose);
                if (setting.colors()) {
                    choices.colors = new int[options.size()];
                    choices.custom = true;
                }
                control = choices;
            }
            reset = new Widget.IconButton(Ui.Icon.RESET, Texts.text("customize.revert"), () -> Profiles.edit(setting, session.value(setting)));
        }

        private Component label() { return SettingsScreen.segmentName(setting, other); }

        private boolean serverSettable() { return setting.options().contains("server"); }

        private int chosen() {
            int i = options.indexOf(setting.value());
            return i < 0 && setting.colors() ? options.size() - 1 : i;
        }

        private void choose(int i) {
            if (options.get(i).equals(CUSTOM)) openOverlay(new ColorPicker(setting, control));
            else Profiles.edit(setting, options.get(i));
            // pills and choices are sized for the font
            if (setting == Setting.FONT) rebuildWidgets();
        }

        @Override
        int height() { return 20; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control, reset); }

        private int cw;

        /** The usual width, or what the choices need, short of squeezing the name. */
        private int width() {
            if (control instanceof Controls.Switch) return control.getWidth() + (other == null ? 0 : Ui.width(label()) + 5);
            int base = controlWidth(w);
            if (!(control instanceof Controls.Choices choices) || choices.colors != null) return base;
            int room = w - 4 - RESET - 2 - 6 - 10 - (setting.parent() != null ? 10 : 0) - Ui.width(Texts.name(setting));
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
            if (control instanceof Controls.Choices choices && choices.colors != null)
                for (int i = 0; i < options.size(); i++) choices.colors[i] = Theme.color(setting, options.get(i).equals(CUSTOM) ? setting.value() : options.get(i));
            boolean changed = session.changed(setting);
            reset.shown(changed);
            if (serverSettable()) ui.fill(x, y + 3, x + 2, y + 17, Theme.server());
            if (changed) ui.box(x + 4, y + 8, 4, 4, Theme.CHANGED);
            int indent = setting.parent() != null ? 10 : 0, textX = x + 10 + indent;
            int limit = x + w - 4 - RESET - 2 - cw - 6 - textX;
            ui.text(ui.fit(Texts.name(setting), limit), textX, y + 6, overlap == null ? Theme.TEXT : Theme.CHANGED);
            if (other == null) return;
            Component label = label();
            ui.text(label, control.getX() - 5 - Ui.width(label), y + 6, setting.value().equals(other) ? Theme.TEXT : Theme.FAINT);
        }

        @Override
        @Nullable Component hint(Ui ui) {
            Component hint = Texts.hint(setting);
            if (control instanceof Controls.Choices choices && choices.isMouseOver(ui.mouseX, ui.mouseY)) {
                int i = choices.at(ui.mouseX);
                if (i >= 0) hint = options.get(i).equals(CUSTOM) ? Texts.text("ui.custom.hint") : Texts.hint(setting, options.get(i));
            }
            if (other != null && ui.over(control.getX() - 5 - Ui.width(label()), y, x + w - control.getX() + 5 + Ui.width(label()), height()))
                hint = Texts.hint(setting, setting.value().equals(other) ? "modern" : other);
            if (serverSettable()) hint = hint.copy().append(" ").append(Texts.text("customize.server_settable"));
            if (overlap != null) hint = hint.copy().append(" ").append(Component.translatable(Texts.key("customize.overlap"), overlap));
            return Why.hint(hint, Why.look(setting));
        }
    }

    /** Every look on the page as one era had it; none lit while they are mixed. */
    private final class EraLine extends Row {

        private final List<String> eras = Eras.of(group);
        private final Controls.Choices control = new Controls.Choices(eras.stream().map(era -> Eras.name(group, era)).toList(),
                () -> eras.indexOf(Eras.current(group)), i -> Eras.use(group, eras.get(i)));

        @Override
        int height() { return 20; }

        @Override
        boolean card() { return false; }

        @Override
        List<? extends AbstractWidget> widgets() { return List.of(control); }

        @Override
        void place() {
            int cw = Math.min(controlWidth(w), control.needed() + 24);
            control.setWidth(cw);
            control.setPosition(x + w - 4 - RESET - 2 - cw, y + 3);
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            ui.box(x, y, w, height(), Theme.tint());
            ui.text(Texts.text("ui.era.page"), x + 10, y + 6, Theme.TEXT);
            Component state = Eras.state(group);
            ui.text(ui.fit(state, control.getX() - x - 22 - Ui.width(Texts.text("ui.era.page"))), x + 16 + Ui.width(Texts.text("ui.era.page")), y + 6, Theme.MUTED);
        }

        @Override
        @Nullable Component hint(Ui ui) { return Texts.text("ui.era.hint"); }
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
