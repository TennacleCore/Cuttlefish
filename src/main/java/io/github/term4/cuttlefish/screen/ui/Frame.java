package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.profile.Base;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.SettingsScreen;
import io.github.term4.cuttlefish.screen.Texts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** The new style's window: a side menu, a header, rows that scroll, and a bar saying what the hovered row does. */
public abstract class Frame extends Screen {

    static final int SIDE = 126, HEAD = 22, PAD = 6, INFO = 32, GAP = 3;

    // edits since the menus opened from outside, so moving between pages keeps the undo
    static Profiles.Mark session = Profiles.mark();

    final @Nullable Screen before;
    int wx, wy, ww, wh, cx, cy, cw, ch;
    final List<Row> rows = new ArrayList<>();
    private final List<AbstractWidget> rowWidgets = new ArrayList<>();
    private final List<Nav> nav = new ArrayList<>();
    private final List<AbstractWidget> head = new ArrayList<>();
    private final List<AbstractWidget> foot = new ArrayList<>();
    private int navTop, serverCaption;
    // eased toward target each frame
    private double scroll, target;
    private long lastFrame;
    private int total;
    private @Nullable Dropdown dropdown;

    Frame(@Nullable Screen before, Component title) {
        super(title);
        this.before = before;
    }

    /** The middle of the profile chip. */
    public int[] chip() {
        AbstractWidget chip = nav.getFirst();
        return new int[] {chip.getX() + chip.getWidth() / 2, chip.getY() + chip.getHeight() / 2};
    }

    public boolean dropdownOpen() { return dropdown != null; }

    /** Called where the menus open from outside them. */
    public static void begin() { session = Profiles.mark(); }

    /** The side menu item this page lights up. */
    abstract Object page();

    abstract void build();

    void header() {}

    @Nullable Component hint() { return null; }

    Component heading() { return title; }

    // ---- building

    final <T extends AbstractWidget> T addHead(T widget) {
        head.add(widget);
        return addWidget(widget);
    }

    final <T extends AbstractWidget> T addFoot(T widget) {
        foot.add(widget);
        return addWidget(widget);
    }

    final void add(Row row) {
        rows.add(row);
        for (AbstractWidget widget : row.widgets()) rowWidgets.add(addWidget(widget));
    }

    final void rebuild() {
        for (AbstractWidget widget : rowWidgets) removeWidget(widget);
        rowWidgets.clear();
        rows.clear();
        build();
        target = Math.min(target, Math.max(0, height() - ch));
        scroll = Math.min(scroll, target);
    }

    final void top() { scroll = target = 0; }

    final void go(Screen screen) { SettingsScreen.open(screen); }

    @Override
    protected void init() {
        ww = Math.min(width - 16, 520);
        wh = Math.min(height - 16, 300);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        cx = wx + SIDE + PAD + 1;
        cy = wy + HEAD + 2;
        cw = ww - SIDE - 2 * PAD - 1;
        ch = wh - HEAD - 2 - INFO - PAD - 4;
        head.clear();
        foot.clear();
        nav.clear();
        menu();
        header();
        addHead(new Widget.IconButton(Ui.Icon.CLOSE, Component.translatable("gui.done"), this::onClose));
        int x = wx + ww - PAD + 2;
        for (int i = head.size() - 1; i >= 0; i--) {
            AbstractWidget widget = head.get(i);
            boolean search = widget instanceof net.minecraft.client.gui.components.EditBox;
            // the search box's frame reaches past it: 14 left for the icon, 3 right
            x -= widget.getWidth() + (search ? 3 : 0);
            widget.setPosition(x, wy + 4 + (search ? 3 : 0));
            x -= 4 + (search ? 14 : 0);
        }
        rowWidgets.clear();
        rows.clear();
        build();
    }

    private void menu() {
        nav.add(addWidget(new Nav(Ui.Icon.DOWN, () -> Texts.base(Profiles.base()), null, ProfilesPage.KEY,
                () -> dropdown = dropdown == null ? new Dropdown() : null, true)));
        for (Setting.Group group : Setting.Group.values()) {
            if (group == Setting.Group.MECHANICS || group == Setting.Group.INTERFACE) continue;
            nav.add(addWidget(new Nav(icon(group), () -> Texts.group(group), null, group, () -> go(new LooksPage(before, group)), false)));
        }
        nav.add(addWidget(new Nav(Ui.Icon.RULES, () -> Texts.text("rules.tab"), () -> Link.listed().size(), RulesPage.KEY,
                () -> go(new RulesPage(before)), false)));
        nav.add(addWidget(new Nav(Ui.Icon.GAMES, () -> Texts.text("bindings.tab"), null, GamesPage.KEY, () -> go(new GamesPage(before)), false)));
        nav.add(addWidget(new Nav(Ui.Icon.INTERFACE, () -> Texts.group(Setting.Group.INTERFACE), null, Setting.Group.INTERFACE,
                () -> go(new LooksPage(before, Setting.Group.INTERFACE)), false)));

        int x = wx + 5, w = SIDE - 10;
        nav.getFirst().setRectangle(w, 18, x, wy + 32);
        navTop = wy + 58;
        int items = nav.size() - 2, start = navTop + 12, room = wy + wh - 6 - 18 - 8 - start - 16;
        int itemHeight = Math.clamp(room / items, 13, 18);
        int y = start;
        for (int i = 1; i < nav.size() - 1; i++) {
            if (nav.get(i).key == RulesPage.KEY) {
                y += 5;
                serverCaption = y + 1;
                y += 11;
            }
            nav.get(i).setRectangle(w, itemHeight, x, y);
            y += itemHeight;
        }
        nav.getLast().setRectangle(w, Math.max(itemHeight, 16), x, wy + wh - 6 - Math.max(itemHeight, 16));
    }

    private static Ui.Icon icon(Setting.Group group) {
        return switch (group) {
            case HANDS -> Ui.Icon.HANDS;
            case CAMERA -> Ui.Icon.CAMERA;
            case PLAYERS -> Ui.Icon.PLAYERS;
            case WORLD -> Ui.Icon.WORLD;
            case HUD -> Ui.Icon.HUD;
            case MENUS -> Ui.Icon.MENUS;
            default -> Ui.Icon.INTERFACE;
        };
    }

    @Override
    public final void onClose() {
        if (dropdown != null) dropdown = null;
        else leave();
    }

    /** Where closing goes. */
    void leave() { go(before); }

    @Override
    public void tick() {
        // a style switch made on the Interface page takes effect at once
        if (Setting.MENU_STYLE.value().equals("vanilla")) go(new SettingsScreen(before, Setting.Group.INTERFACE));
    }

    // ---- laying out and drawing

    private int height() {
        int h = 0;
        for (Row row : rows) h += row.height() + GAP;
        return Math.max(0, h - GAP);
    }

    private void layout() {
        total = height();
        target = Math.clamp(target, 0, Math.max(0, total - ch));
        long now = System.nanoTime();
        double dt = lastFrame == 0 ? 1 : Math.min(0.1, (now - lastFrame) / 1e9);
        lastFrame = now;
        scroll += (target - scroll) * (1 - Math.exp(-dt * 18));
        if (Math.abs(target - scroll) < 0.25) scroll = target;
        int y = cy - (int) scroll, w = cw - (total > ch ? 5 : 0);
        for (Row row : rows) {
            row.x = cx;
            row.y = y;
            row.w = w;
            row.place();
            boolean seen = y + row.height() > cy && y < cy + ch;
            for (AbstractWidget widget : row.widgets()) {
                if (widget instanceof Widget own) {
                    own.clipTop = cy;
                    own.clipBottom = cy + ch;
                    own.shown(seen);
                }
            }
            y += row.height() + GAP;
        }
    }

    private void paint(Ui ui) {
        layout();
        boolean glass = Theme.glass();
        ui.box(wx, wy, ww, wh, Theme.window());
        if (glass) ui.graphics.fillGradient(wx + 3, wy + 3, wx + ww - 3, wy + wh / 3, 0x24FFFFFF, 0x00FFFFFF);
        ui.box(wx + 1, wy + 1, SIDE - 1, wh - 2, Theme.sidebar());
        ui.fill(wx + SIDE, wy + 2, wx + SIDE + 1, wy + wh - 2, Theme.edge());
        ui.border(wx, wy, ww, wh, Theme.edge());
        if (glass) ui.fill(wx + 3, wy + 1, wx + ww - 3, wy + 2, 0x50FFFFFF);

        ui.icon(Ui.Icon.LOGO, wx + 9, wy + 7, Theme.accent(), 1);
        ui.text(Cuttlefish.NAME, wx + 21, wy + 7, Theme.TEXT);
        ui.text(caption(Texts.text("ui.profile")), wx + 8, wy + 22, Theme.FAINT);
        ui.text(caption(Texts.text("ui.looks")), wx + 8, navTop + 1, Theme.FAINT);
        ui.text(caption(Texts.text("ui.this_server")), wx + 8, serverCaption, Theme.FAINT);
        for (Nav item : nav) ui.widget(item);

        ui.text(ui.fit(heading(), Math.max(20, (head.isEmpty() ? cx + cw : head.getFirst().getX()) - cx - 4)), cx, wy + 8, Theme.TEXT);
        for (AbstractWidget widget : head) {
            if (widget instanceof net.minecraft.client.gui.components.EditBox) drawSearch(ui, widget);
            ui.widget(widget);
        }

        ui.clip(cx, cy, cx + cw, cy + ch);
        Row hovered = null;
        for (Row row : rows) {
            if (row.y + row.height() <= cy || row.y >= cy + ch) continue;
            boolean over = ui.over(row.x, row.y, row.w, row.height()) && ui.mouseY >= cy && ui.mouseY < cy + ch;
            if (over) hovered = row;
            if (row.card()) ui.box(row.x, row.y, row.w, row.height(), over && row.hoverable() ? Theme.rowHover() : Theme.row());
            row.draw(ui, over);
            for (AbstractWidget widget : row.widgets()) ui.widget(widget);
        }
        ui.unclip();
        if (total > ch) {
            int bar = Math.max(16, ch * ch / total), at = cy + (int) ((ch - bar) * scroll / (total - ch));
            ui.box(cx + cw - 3, at, 3, bar, Theme.edge());
        }

        int iy = wy + wh - PAD - INFO;
        if (!foot.isEmpty()) {
            ui.box(cx, iy, cw, INFO, Theme.well());
            int x = cx + cw - 4;
            for (int i = foot.size() - 1; i >= 0; i--) {
                AbstractWidget widget = foot.get(i);
                x -= widget.getWidth();
                widget.setPosition(x, iy + (INFO - widget.getHeight()) / 2);
                x -= 3;
                ui.widget(widget);
            }
            Component note = hint();
            if (note != null) ui.wrapped(note, cx + 6, iy + 6, x - cx - 10, 2, Theme.MUTED);
            return;
        }
        Component hint = hovered == null ? null : hovered.hint(ui);
        if (hint == null) hint = hint();
        ui.box(cx, iy, cw, INFO, Theme.well());
        if (hint != null) ui.wrapped(hint, cx + 6, iy + 2, cw - 12, 3, Theme.MUTED);
    }

    private static void drawSearch(Ui ui, AbstractWidget box) {
        int x = box.getX() - 14, y = box.getY() - 3;
        ui.box(x, y, box.getWidth() + 17, 14, Theme.well());
        ui.border(x, y, box.getWidth() + 17, 14, box.isFocused() ? Theme.accent() : Theme.edge());
        ui.icon(Ui.Icon.SEARCH, x + 4, y + 3, Theme.FAINT, 1);
        // the box's own hint has a shadow, which shows on glass
        if (((net.minecraft.client.gui.components.EditBox) box).getValue().isEmpty()) ui.text(Texts.text("ui.search"), box.getX(), box.getY(), Theme.FAINT);
    }

    static Component caption(Component text) { return Component.literal(text.getString().toUpperCase(Locale.ROOT)); }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (dropdown == null) return super.mouseClicked(event, doubled);
        dropdown.click(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (dropdown != null) {
            dropdown.scroll(scrollY);
            return true;
        }
        if (mouseX >= cx && mouseX < cx + cw && mouseY >= cy && mouseY < cy + ch) {
            target -= scrollY * 24;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    //? if >=26.4 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        Ui ui = new Ui(graphics, graphics.mouseX(), graphics.mouseY());
        paint(ui);
        if (dropdown != null) dropdown.draw(ui);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (minecraft == null || minecraft.level == null) {
            super.extractBackground(graphics);
            return;
        }
        if (Theme.glass()) extractBlurredBackground(graphics);
        graphics.fill(0, 0, width, height, Theme.glass() ? 0x30000000 : 0x90000000);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        Ui ui = new Ui(graphics, mouseX, mouseY);
        paint(ui);
        if (dropdown != null) dropdown.draw(ui);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (minecraft == null || minecraft.level == null) {
            super.extractBackground(graphics, mouseX, mouseY, delta);
            return;
        }
        if (Theme.glass()) extractBlurredBackground(graphics);
        graphics.fill(0, 0, width, height, Theme.glass() ? 0x30000000 : 0x90000000);
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        Ui ui = new Ui(graphics, mouseX, mouseY);
        paint(ui);
        if (dropdown != null) dropdown.draw(ui);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (minecraft == null || minecraft.level == null) {
            super.renderBackground(graphics, mouseX, mouseY, delta);
            return;
        }
        if (Theme.glass()) renderBlurredBackground(graphics);
        graphics.fill(0, 0, width, height, Theme.glass() ? 0x30000000 : 0x90000000);
    }
    *///?}

    // ---- rows

    /** One line of the scrolled area; it places its own widgets. */
    abstract static class Row {

        int x, y, w;

        abstract int height();

        List<? extends AbstractWidget> widgets() { return List.of(); }

        void place() {}

        void draw(Ui ui, boolean hovered) {}

        @Nullable Component hint(Ui ui) { return null; }

        /** Drawn on a row's background. */
        boolean card() { return true; }

        boolean hoverable() { return true; }
    }

    /** A small caps heading between rows. */
    static final class Caption extends Row {

        final Component text;

        Caption(Component text) { this.text = caption(text); }

        @Override
        int height() { return 12; }

        @Override
        boolean card() { return false; }

        @Override
        void draw(Ui ui, boolean hovered) { ui.text(text, x + 2, y + 3, Theme.FAINT); }
    }

    /** Words with nothing to press. */
    static final class Note extends Row {

        private final Component text;
        private final int color;

        Note(Component text, int color) {
            this.text = text;
            this.color = color;
        }

        @Override
        int height() { return 18; }

        @Override
        boolean hoverable() { return false; }

        @Override
        void draw(Ui ui, boolean hovered) { ui.text(ui.fit(text, w - 12), x + 6, y + 5, color); }
    }

    /** One line of cards; the hovered card's hint. */
    static final class Cards extends Row {

        private final List<Controls.Card> cards;
        private final int columns;

        Cards(List<Controls.Card> cards, int columns) {
            this.cards = cards;
            this.columns = columns;
        }

        static void grid(Frame frame, List<Controls.Card> cards, int columns) {
            for (int i = 0; i < cards.size(); i += columns) frame.add(new Cards(cards.subList(i, Math.min(cards.size(), i + columns)), columns));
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

        @Override
        @Nullable Component hint(Ui ui) {
            for (Controls.Card card : cards) if (card.isMouseOver(ui.mouseX, ui.mouseY)) return card.hint(ui.mouseX, ui.mouseY);
            return null;
        }
    }

    /** The profile chip's list: every profile, a click uses one; then the profiles page. */
    private final class Dropdown {

        private static final int ITEM = 15, CAPTION = 12;

        private record Item(Component label, @Nullable Base base, boolean caption, Runnable run) {}

        private final List<Item> items = new ArrayList<>();
        private final int x, y, w, h, full;
        private double offset;

        Dropdown() {
            section(Texts.source(Base.Kind.SAVED), Profiles.saved().stream().map(Base::saved).toList());
            section(Texts.source(Base.Kind.SERVER), Profiles.listed().stream().map(listed -> Base.server(listed.name())).toList());
            section(Texts.source(Base.Kind.ERA), Profiles.ERAS.stream().map(Base::era).toList());
            items.add(new Item(Texts.text("ui.manage"), null, false, () -> go(new ProfilesPage(before))));
            AbstractWidget chip = nav.getFirst();
            x = chip.getX();
            y = chip.getY() + chip.getHeight() + 2;
            w = Math.max(chip.getWidth(), 150);
            int sum = 6;
            for (Item item : items) sum += item.caption ? CAPTION : ITEM;
            full = sum + 3;
            h = Math.min(full, wy + wh - 6 - y);
        }

        private void section(Component name, List<Base> bases) {
            if (bases.isEmpty()) return;
            items.add(new Item(name, null, true, () -> {}));
            for (Base base : bases) items.add(new Item(Texts.base(base), base, false, () -> {
                Profiles.use(base);
                rebuild();
            }));
        }

        void scroll(double by) { offset = Math.clamp(offset - by * 15, 0, Math.max(0, full - h)); }

        private @Nullable Item at(double mouseX, double mouseY) {
            if (mouseX < x || mouseX >= x + w || mouseY < y || mouseY >= y + h) return null;
            double at = y + 3 - offset;
            for (Item item : items) {
                int size = item.caption ? CAPTION : ITEM;
                if (item == items.getLast()) at += 3;
                if (mouseY >= at && mouseY < at + size) return item.caption ? null : item;
                at += size;
            }
            return null;
        }

        void click(double mouseX, double mouseY) {
            Item item = at(mouseX, mouseY);
            if (item == null && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h) return;
            dropdown = null;
            if (item != null) item.run.run();
        }

        void draw(Ui ui) {
            ui.box(x + 1, y + 2, w, h, 0x50000000);
            ui.box(x, y, w, h, Theme.popup());
            ui.border(x, y, w, h, Theme.edge());
            Item over = at(ui.mouseX, ui.mouseY);
            Base now = Profiles.base();
            ui.clip(x + 1, y + 1, x + w - 1, y + h - 1);
            int at = y + 3 - (int) offset;
            for (Item item : items) {
                if (item.caption) {
                    ui.text(caption(item.label), x + 7, at + 3, Theme.FAINT);
                    at += CAPTION;
                    continue;
                }
                if (item == items.getLast()) {
                    ui.fill(x + 4, at + 1, x + w - 4, at + 2, Theme.edge());
                    at += 3;
                }
                if (item == over) ui.box(x + 3, at, w - 6, ITEM, Theme.rowHover());
                boolean current = now.equals(item.base);
                if (current) ui.icon(Ui.Icon.CHECK, x + w - 15, at + (ITEM - 8) / 2, Theme.accent(), 1);
                ui.text(ui.fit(item.label, w - 30), x + 9, at + (ITEM - 8) / 2 + 1, current || item == over ? Theme.TEXT : Theme.MUTED);
                at += ITEM;
            }
            ui.unclip();
        }
    }

    /** A side menu item: the profile on top, then the pages. */
    final class Nav extends Widget {

        final Object key;
        private final Ui.Icon icon;
        private final Supplier<Component> label;
        private final @Nullable Supplier<Integer> badge;
        private final Runnable open;
        private final boolean profile;

        Nav(Ui.Icon icon, Supplier<Component> label, @Nullable Supplier<Integer> badge, Object key, Runnable open, boolean profile) {
            super(0, 0, label.get());
            this.icon = icon;
            this.label = label;
            this.badge = badge;
            this.key = key;
            this.open = open;
            this.profile = profile;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean on = key.equals(page());
            if (profile) {
                boolean open = dropdown != null;
                ui.box(x, y, w, h, hovered || open ? Theme.rowHover() : Theme.well());
                ui.border(x, y, w, h, open ? Theme.accent() : hovered ? Theme.MUTED : Theme.edge());
                ui.text(ui.fit(label.get(), w - 20), x + 6, y + (h - 8) / 2, Theme.TEXT);
                ui.icon(Ui.Icon.DOWN, x + w - 13, y + (h - 8) / 2, open || hovered ? Theme.TEXT : Theme.MUTED, 1);
                return;
            }
            if (on || hovered) ui.box(x, y, w, h, on ? Theme.rowHover() : Theme.row());
            if (on) ui.fill(x, y + 2, x + 2, y + h - 2, Theme.accent());
            int color = on || hovered ? Theme.TEXT : Theme.MUTED;
            ui.icon(icon, x + 5, y + (h - 8) / 2, color, 1);
            int count = badge == null ? 0 : badge.get(), badgeWidth = 0;
            if (count > 0) {
                String n = String.valueOf(count);
                badgeWidth = ui.font.width(n) + 6;
                ui.box(x + w - 3 - badgeWidth, y + (h - 10) / 2, badgeWidth, 10, Theme.server());
                ui.text(n, x + w - badgeWidth, y + (h - 8) / 2 + 1, Theme.ON_ACCENT);
            }
            ui.text(ui.fit(label.get(), w - 22 - badgeWidth), x + 17, y + (h - 8) / 2, color);
        }

        @Override
        void click(double mouseX, double mouseY) {
            if (!key.equals(page()) || profile) open.run();
        }
    }
}
