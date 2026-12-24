package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.link.Why;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.rule.Picks;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Customize: a rail of categories, and a row per setting with what it does and a reset to how it was when the screen opened. */
public final class SettingsScreen extends Screen {

    private static final int RAIL = 96, GAP = 6, ROW = 24, RESET = 20, WHITE = 0xFFFFFFFF, NOTE = 0xFF9A9A9A, OVERLAP = 0xFFFFAA55;

    // kept while the game runs, so reopening lands where the player was
    private static Setting.Group last = Setting.Group.HANDS;
    private static boolean advanced;

    private final @Nullable Screen before;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 33);
    /** Null lists every changed look. */
    private Setting.@Nullable Group page;
    private final Map<Setting.Group, Button> rail = new EnumMap<>(Setting.Group.class);
    private Button games, more, revert, profiles;
    private Profiles.Mark opened = Profiles.mark();
    private Rows rows;
    private int changes = -1;
    private List<String> listed = List.of();
    private Map<String, Map<String, List<Double>>> choices = Map.of();

    public SettingsScreen(@Nullable Screen before) { this(before, last); }

    public SettingsScreen(@Nullable Screen before, Setting.@Nullable Group page) {
        super(Component.literal(io.github.term4.cuttlefish.Cuttlefish.NAME));
        this.before = before;
        this.page = page == null ? last : page;
    }

    public static void open(@Nullable Screen screen) {
        //? if >=26.1 {
        Minecraft.getInstance().gui.setScreen(screen);
        //?} else {
        /*Minecraft.getInstance().setScreen(screen);
        *///?}
    }

    public Setting.@Nullable Group page() { return page; }

    /** The settings the list shows, in order. */
    public List<Setting> listed() {
        return rows.children().stream().filter(SettingRow.class::isInstance).map(row -> ((SettingRow) row).setting).toList();
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);
        rows = addRenderableWidget(new Rows());
        for (Setting.Group group : Setting.Group.values())
            rail.put(group, addRenderableWidget(Button.builder(Texts.group(group), b -> show(group)).size(RAIL, 16).build()));
        games = addRenderableWidget(Button.builder(Texts.text("bindings.tab").copy().append("..."), b -> open(new BindingsScreen(this))).size(RAIL, 16)
                .tooltip(Tooltip.create(Texts.text("profiles.games.hint"))).build());
        more = addRenderableWidget(Button.builder(Component.empty(), b -> {
            advanced = !advanced;
            fill();
        }).size(RAIL, 16).tooltip(Tooltip.create(Texts.text("customize.advanced.hint"))).build());

        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(4));
        profiles = footer.addChild(Button.builder(Component.empty(), b -> open(new ProfilesScreen(this))).width(150)
                .tooltip(Tooltip.create(Texts.text("profiles.open.hint"))).build());
        revert = footer.addChild(Button.builder(Texts.text("customize.revert"), b -> Profiles.undo(opened)).width(74)
                .tooltip(Tooltip.create(Texts.text("customize.revert.hint"))).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(74).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        fill();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        int top = layout.getHeaderHeight(), y = top;
        for (Button button : rail.values()) {
            button.setPosition(GAP, y);
            y += 18;
        }
        games.setPosition(GAP, y);
        more.setPosition(GAP, y + 18);
        if (rows != null) rows.updateSizeAndPosition(width - RAIL - 2 * GAP, layout.getContentHeight(), RAIL + 2 * GAP, top);
    }

    // rows read their state as they draw; only the counts, and the changed list's rows, need redoing
    @Override
    public void tick() {
        if (!Setting.MENU_STYLE.value().equals("vanilla")) {
            open(new io.github.term4.cuttlefish.screen.ui.LooksPage(before, Setting.Group.INTERFACE));
            return;
        }
        if (!listed.equals(Link.listed()) || !choices.equals(Link.choices())) {
            fill();
            return;
        }
        if (!opened.holds()) opened = Profiles.mark();
        int now = opened.changes();
        if (now == changes) return;
        changes = now;
        labels();
    }

    @Override
    public void onClose() { open(before); }

    private void show(Setting.@Nullable Group group) {
        page = group;
        if (group != null) last = group;
        fill();
        rows.setScrollAmount(0);
    }

    private void fill() {
        listed = Link.listed();
        choices = Link.choices();
        labels();
        double scroll = rows.scrollAmount();
        rows.fill();
        rows.setScrollAmount(scroll);
    }

    private void labels() {
        if (!opened.holds()) opened = Profiles.mark();
        changes = opened.changes();
        rail.forEach((group, button) -> button.active = group != page);
        more.setMessage(CommonComponents.optionNameValue(Texts.text("customize.advanced"), advanced ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF));
        profiles.setMessage(Component.translatable(Texts.key("profiles.current"), current()).append("..."));
        revert.active = changes > 0;
    }

    static Component current() {
        Component name = baseName();
        int changes = Profiles.changes();
        return changes == 0 ? name : Component.translatable(Texts.key("profiles.changed"), name, changes);
    }

    private static Component baseName() {
        Base base = Profiles.base();
        return Texts.base(base);
    }

    private final class Rows extends ContainerObjectSelectionList<Row> {

        Rows() { super(Minecraft.getInstance(), SettingsScreen.this.width, layout.getContentHeight(), layout.getHeaderHeight(), ROW); }

        void fill() {
            clearEntries();
            addEntry(new Heading(Texts.group(page), page));
            for (Setting setting : page.settings())
                if (!setting.advanced() || advanced || opened.changed(setting)) addEntry(new SettingRow(setting));
            boolean heading = false;
            for (Rule rule : Rule.values()) {
                if (!listed.contains(rule.id())) continue;
                for (String key : rule.keysOn(page)) {
                    if (rule.advanced(key) && !advanced) continue;
                    if (!heading) addEntry(new Note(Texts.text(Link.local() ? "rules.local" : "customize.server")));
                    heading = true;
                    addEntry(new ServerRow(rule, key));
                }
            }
            if (page == Setting.Group.MECHANICS) addEntry(new RulesRow());
        }

        @Override
        public int getRowWidth() { return getWidth() - 14; }

        @Override
        protected int scrollBarX() { return getRight() - 6; }
    }

    private abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {

        abstract List<AbstractWidget> widgets();

        abstract void draw(Paint paint, boolean hovered);

        @Override
        public List<? extends GuiEventListener> children() { return widgets(); }

        @Override
        public List<? extends NarratableEntry> narratables() { return widgets(); }

        //? if >=26.4 {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) { draw(new Paint(graphics, graphics.mouseX(), graphics.mouseY(), 0), hovered); }
        //?} else if >=26.1 {
        /*@Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) { draw(new Paint(graphics, mouseX, mouseY, delta), hovered); }
        *///?} else {
        /*@Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) { draw(new Paint(graphics, mouseX, mouseY, delta), hovered); }
        *///?}
    }

    /** A category's name, and a reset of all of it. */
    private final class Heading extends Row {

        private final Component name;
        private final Setting.@Nullable Group group;
        private final Button reset;

        Heading(Component name, Setting.@Nullable Group group) {
            this.name = name.copy().withStyle(ChatFormatting.BOLD);
            this.group = group;
            reset = Button.builder(Texts.text(group == null ? "customize.revert" : "customize.reset_group"), b -> {
                if (group == null) Profiles.undo(opened);
                else Profiles.edit(group.settings().stream().filter(Setting::look).collect(java.util.stream.Collectors.toMap(s -> s, opened::value)));
            }).size(100, 20).build();
            shown(reset, group != Setting.Group.MECHANICS && group != Setting.Group.INTERFACE);
        }

        @Override
        List<AbstractWidget> widgets() { return List.of(reset); }

        @Override
        void draw(Paint paint, boolean hovered) {
            reset.active = group == null ? changes > 0 : group.settings().stream().anyMatch(opened::changed);
            paint.text(font, name, getContentX() + 2, getContentY() + 6, WHITE);
            reset.setPosition(getContentRight() - reset.getWidth(), getContentY());
            paint.widget(reset);
        }
    }

    /** A line of text with nothing to press. */
    private final class Note extends Row {

        private final Component text;

        Note(Component text) { this.text = text; }

        @Override
        List<AbstractWidget> widgets() { return List.of(); }

        @Override
        void draw(Paint paint, boolean hovered) { paint.text(font, text, getContentX() + 2, getContentY() + 6, NOTE); }
    }

    /** What the server turned on, a page away. */
    private final class RulesRow extends Row {

        private final Button open;

        RulesRow() {
            open = Button.builder(Texts.text("rules.tab").copy().append("..."), b -> SettingsScreen.open(new RulesScreen(SettingsScreen.this))).size(150, 20).build();
            open.active = Minecraft.getInstance().level != null;
            open.setTooltip(Tooltip.create(Texts.text(open.active ? "rules.open.hint" : "rules.open.offline")));
        }

        @Override
        List<AbstractWidget> widgets() { return List.of(open); }

        @Override
        void draw(Paint paint, boolean hovered) {
            open.setPosition(getContentRight() - RESET - 4 - open.getWidth(), getContentY());
            paint.widget(open);
        }
    }

    private final class SettingRow extends Row {

        private final Setting setting;
        private final List<String> options;
        private final List<AbstractWidget> control = new ArrayList<>();
        private final List<AbstractWidget> widgets = new ArrayList<>();
        private final Button reset;
        private final @Nullable String overlap;
        private String resetTo = "";

        SettingRow(Setting setting) {
            this.setting = setting;
            overlap = Overlaps.by(setting);
            Setting.Range range = setting.range();
            options = range != null ? List.of() : order(setting);
            if (range != null) {
                Slider slider = new Slider(setting, range);
                slider.setTooltip(Tooltip.create(Texts.hint(setting)));
                control.add(slider);
            }
            for (String option : options) {
                // color names don't fit six to a row
                boolean swatch = setting == Setting.ACCENT;
                Component label = swatch ? Component.literal("\u25A0").withColor(io.github.term4.cuttlefish.screen.ui.Theme.accent(option) & 0xFFFFFF)
                        : segmentName(setting, option);
                control.add(Button.builder(label, b -> Profiles.edit(setting, option)).size(20, 20)
                        .tooltip(Tooltip.create(swatch ? Texts.value(option) : Texts.hint(setting, option))).build());
            }
            reset = Button.builder(Component.literal("\u21BA"), b -> Profiles.edit(setting, opened.value(setting))).size(RESET, 20).build();
            widgets.addAll(control);
            widgets.add(reset);
        }

        @Override
        List<AbstractWidget> widgets() { return widgets; }

        @Override
        void draw(Paint paint, boolean hovered) {
            boolean modified = opened.changed(setting);
            int y = getContentY(), right = getContentRight();
            int controlX = controlX(this);
            if (options.isEmpty()) {
                AbstractWidget only = control.getFirst();
                only.setPosition(controlX, y);
                only.setWidth(right - RESET - 4 - controlX);
            } else segments(control, controlX, y, right - RESET - 4 - controlX);
            Component hint = overlap == null ? Texts.hint(setting)
                    : Texts.hint(setting).copy().append("\n\n").append(Component.translatable(Texts.key("customize.overlap"), overlap));
            hint = Why.hint(hint, Why.look(setting));
            label(paint, hovered, this, Texts.name(setting), hint, modified, setting.parent() != null ? 10 : 0, controlX, overlap == null ? WHITE : OVERLAP);
            if (control.getFirst() instanceof Slider slider) slider.follow();
            for (AbstractWidget widget : control) paint.widget(widget);
            int index = options.indexOf(setting.value());
            if (index >= 0) {
                AbstractWidget on = control.get(index);
                paint.outline(on.getX(), on.getY(), on.getWidth(), on.getHeight(), WHITE);
            }
            shown(reset, modified);
            if (modified) {
                String back = opened.value(setting);
                if (!back.equals(resetTo)) {
                    resetTo = back;
                    reset.setTooltip(Tooltip.create(Component.translatable(Texts.key("customize.reset.hint"), segmentName(setting, back))));
                }
                reset.setPosition(right - RESET, y);
                paint.widget(reset);
            }
        }
    }

    /** A rule's key the server sets: live where it offers a pick, grayed where it holds it. */
    private final class ServerRow extends Row {

        private final Rule rule;
        private final String key, text;
        private final @Nullable List<Double> offered;
        private final List<AbstractWidget> control = new ArrayList<>();

        ServerRow(Rule rule, String key) {
            this.rule = rule;
            this.key = key;
            this.text = key.equals(Picks.ON) ? "rule." + rule.id() : "rule." + rule.id() + "." + key;
            this.offered = choices.getOrDefault(rule.id(), Map.of()).get(key);
            Tooltip hint = Tooltip.create(Texts.text(text + ".hint"));
            if (offered != null) {
                for (double value : offered)
                    control.add(Button.builder(RulesScreen.label(rule.id(), key, value), b -> Link.pick(rule.id(), key, value)).size(20, 20).tooltip(hint).build());
            } else {
                Button held = Button.builder(Component.empty(), b -> {}).size(20, 20).tooltip(Tooltip.create(Texts.text("customize.server.hint"))).build();
                held.active = false;
                control.add(held);
            }
        }

        @Override
        List<AbstractWidget> widgets() { return control; }

        @Override
        void draw(Paint paint, boolean hovered) {
            int controlX = controlX(this), y = getContentY();
            if (offered == null) control.getFirst().setMessage(key.equals(Picks.ON)
                    ? Texts.ruleState(rule.id(), rule.on())
                    : RulesScreen.label(rule.id(), key, rule.get(key)));
            segments(control, controlX, y, getContentRight() - RESET - 4 - controlX);
            Component hint = Texts.text(text + ".hint");
            label(paint, hovered, this, Texts.rule(rule.id(), key), key.equals(Picks.ON) ? Why.hint(hint, Why.rule(rule)) : hint, false, 0, controlX, WHITE);
            for (AbstractWidget widget : control) paint.widget(widget);
            if (offered != null) {
                int index = offered.indexOf(Link.picked(rule.id(), key));
                if (index >= 0) {
                    AbstractWidget on = control.get(index);
                    paint.outline(on.getX(), on.getY(), on.getWidth(), on.getHeight(), WHITE);
                }
            }
        }
    }

    private static int controlX(Row row) {
        return row.getContentRight() - RESET - 4 - Math.clamp(row.getContentWidth() - 150, 100, 160);
    }

    /** A row's name; what it does shows on hover. */
    private void label(Paint paint, boolean hovered, Row row, Component name, Component hint, boolean modified, int indent, int controlX, int color) {
        int x = row.getContentX(), y = row.getContentY();
        int textX = x + 8 + indent, textWidth = controlX - 6 - textX;
        paint.text(font, Component.literal(fit(name.getString(), textWidth)), textX, y + 6, color);
        boolean overText = paint.mouseX >= textX && paint.mouseX < controlX && paint.mouseY >= y && paint.mouseY < y + 22;
        // wrapped to fit right of the cursor, or vanilla flips it left over the rail
        if (hovered && overText) paint.tooltip(font, font.split(hint, Math.clamp(width - paint.mouseX - 28, 120, 220)));
    }

    /** Side by side, all as wide; when one's words wouldn't fit, each fits its words and shares what is left. */
    private void segments(List<AbstractWidget> control, int x, int y, int width) {
        int[] needs = new int[control.size()];
        int needed = 0, widest = 0;
        for (int i = 0; i < needs.length; i++) {
            needed += needs[i] = font.width(control.get(i).getMessage()) + 8;
            widest = Math.max(widest, needs[i]);
        }
        int spare = width - needed;
        boolean even = widest <= width / control.size() || spare < 0;
        int at = x, left = width;
        for (int i = 0; i < control.size(); i++) {
            AbstractWidget segment = control.get(i);
            int w = i == control.size() - 1 ? left : even ? width / control.size() : needs[i] + spare / control.size();
            segment.setPosition(at, y);
            segment.setWidth(w);
            at += w;
            left -= w;
        }
    }

    /** Off before on; else the setting's own order, the default first. */
    public static List<String> order(Setting setting) {
        List<String> options = setting.options();
        if (options.size() == 2 && options.contains("true") && options.contains("false")) return List.of("false", "true");
        // listed by size; the first option is the default
        if (setting == Setting.CORNERS) return List.of("square", "small", "medium", "large");
        return options;
    }

    /** "1.8 & 1.7" where 1.7 looked as 1.8 did, "Modern & 1.8" where 1.8 looked as modern does. */
    public static Component segmentName(Setting setting, String option) {
        Component name = Texts.value(option);
        if (setting.options().contains("true") || !setting.look()) return name;
        if (option.equals("1.8") && !setting.options().contains("1.7") && setting.era("1.7").equals("1.8")) return Component.literal("1.8 & 1.7");
        if (option.equals("modern") && !setting.options().contains("1.8") && setting.era("1.8").equals("modern"))
            return name.copy().append(" & 1.8");
        return name;
    }

    private static void shown(AbstractWidget widget, boolean shown) {
        //? if >=26.4 {
        widget.setVisible(shown);
        //?} else {
        /*widget.visible = shown;
        *///?}
    }

    private String fit(String text, int width) {
        if (font.width(text) <= width) return text;
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))).stripTrailing() + "...";
    }

    private static final class Slider extends AbstractSliderButton {

        private final Setting setting;
        private final Setting.Range range;
        private String shown = "";

        Slider(Setting setting, Setting.Range range) {
            super(0, 0, 150, 20, Component.empty(), (setting.number() - range.min()) / (range.max() - range.min()));
            this.setting = setting;
            this.range = range;
            updateMessage();
        }

        /** Catches up with a reset or a profile. */
        void follow() {
            if (shown.equals(setting.value())) return;
            value = (setting.number() - range.min()) / (range.max() - range.min());
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            shown = setting.value();
            setMessage(Component.literal(shown));
        }

        @Override
        protected void applyValue() {
            Profiles.edit(setting, String.valueOf(range.min() + value * (range.max() - range.min())));
            shown = setting.value();
        }
    }
}
