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
    /** Where the menus reopen: the overview or a looks page, kept while the game runs. */
    static Object landing = OverviewPage.KEY;
    private static long openedAt, pageAt;
    // a new Frame per page: kept here so the highlight slides between them
    private static final Motion picked = new Motion();
    private static @Nullable Object shownPage;

    final @Nullable Screen before;
    int wx, wy, ww, wh, cx, cy, cw, ch;
    final List<Row> rows = new ArrayList<>();
    private final List<AbstractWidget> rowWidgets = new ArrayList<>();
    private final List<Nav> nav = new ArrayList<>();
    private final List<AbstractWidget> head = new ArrayList<>();
    private final List<AbstractWidget> foot = new ArrayList<>();
    private int looksCaption, serverCaption, generalCaption;
    // eased toward target each frame
    private double scroll, target;
    private long lastFrame;
    private int total;
    private @Nullable Overlay overlay, closing;
    private long closedAt;
    private Widget.@Nullable IconButton backButton;

    Frame(@Nullable Screen before, Component title) {
        super(title);
        this.before = before;
    }

    /** The middle of the profile chip. */
    public int[] chip() {
        AbstractWidget chip = nav.getFirst();
        return new int[] {chip.getX() + chip.getWidth() / 2, chip.getY() + chip.getHeight() / 2};
    }

    public boolean dropdownOpen() { return overlay instanceof Menu; }

    public boolean pickerOpen() { return overlay instanceof ColorPicker; }

    /** The middle of the open picker's saved color {@code i}, or null. */
    public int @Nullable [] savedSpot(int i) { return overlay instanceof ColorPicker picker ? picker.saved(i) : null; }

    /** Called where the menus open from outside them. */
    public static void begin() {
        session = Profiles.mark();
        openedAt = System.nanoTime();
    }

    public static Screen looks(@Nullable Screen before) {
        return landing instanceof Setting.Group group ? new LooksPage(before, group) : new OverviewPage(before);
    }

    /** The side menu item this page lights up. */
    abstract Object page();

    abstract void build();

    void header() {}

    @Nullable Component hint() { return null; }

    Component heading() { return title; }

    /** Where the arrow left of the heading goes; null shows none. */
    @Nullable Runnable back() { return null; }

    /** A small label after the heading. */
    @Nullable Component headingTag() { return null; }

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
        if (!page().equals(shownPage)) {
            shownPage = page();
            pageAt = System.nanoTime();
        }
        menu();
        header();
        addHead(new Widget.IconButton(Ui.Icon.CLOSE, Component.translatable("gui.done"), this::onClose));
        Runnable back = back();
        backButton = back == null ? null : addWidget(new Widget.IconButton(Ui.Icon.LEFT, Component.translatable("gui.back"), back));
        if (backButton != null) backButton.setPosition(cx - 3, wy + 4);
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
                () -> {
                    boolean open = overlay instanceof Menu;
                    closeOverlay();
                    if (!open) overlay = profiles();
                }, true)));
        nav.add(addWidget(new Nav(Ui.Icon.GAMES, () -> Texts.text("bindings.tab"), null, GamesPage.KEY, () -> go(new GamesPage(before)), false)));
        nav.add(addWidget(new Nav(Ui.Icon.GRID, () -> Texts.text("ui.overview"), null, OverviewPage.KEY, () -> go(new OverviewPage(before)), false)));
        List<Setting.Group> looks = new ArrayList<>(), general = new ArrayList<>();
        for (Setting.Group group : Setting.Group.values()) {
            if (group == Setting.Group.MECHANICS) continue;
            (inProfiles(group) ? looks : general).add(group);
        }
        for (Setting.Group group : looks) nav.add(addWidget(page(group)));
        nav.add(addWidget(new Nav(Ui.Icon.RULES, () -> Texts.text("rules.tab"), () -> Link.listed().size(), RulesPage.KEY,
                () -> go(new RulesPage(before)), false)));
        for (Setting.Group group : general) nav.add(addWidget(page(group)));

        int x = wx + 5, w = SIDE - 10, items = nav.size() - 1;
        nav.getFirst().setRectangle(w, 18, x, wy + 32);
        int top = wy + 53, bottom = wy + wh - 6;
        int itemHeight = Math.clamp((bottom - top - 3 * CAPTION) / items, 12, 18);
        int y = top;
        nav.get(1).setRectangle(w, itemHeight, x, y);
        y += itemHeight;
        looksCaption = y + 6;
        y += CAPTION;
        for (int i = 2; i < 3 + looks.size(); i++, y += itemHeight) nav.get(i).setRectangle(w, itemHeight, x, y);
        serverCaption = y + 6;
        y += CAPTION;
        nav.get(3 + looks.size()).setRectangle(w, itemHeight, x, y);
        y = Math.max(y + itemHeight + CAPTION, bottom - general.size() * itemHeight);
        generalCaption = y - CAPTION + 6;
        for (int i = nav.size() - general.size(); i < nav.size(); i++, y += itemHeight) nav.get(i).setRectangle(w, itemHeight, x, y);
    }

    private static final int CAPTION = 17;

    /** Whether a page's settings are saved to the profile, rather than the same in every one. */
    static boolean inProfiles(Setting.Group group) { return group.settings().stream().anyMatch(Setting::look); }

    private Nav page(Setting.Group group) { return new Nav(icon(group), () -> Texts.group(group), null, group, () -> go(new LooksPage(before, group)), false); }

    static Ui.Icon icon(Setting.Group group) {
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
        if (overlay != null) closeOverlay();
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
        scroll += (target - scroll) * (1 - Math.exp(-dt * 16));
        if (!Motion.on() || Math.abs(target - scroll) < 0.05) scroll = target;
        // whole units here; paint shifts the rows by the rest
        int y = cy - (int) Math.floor(scroll), w = cw - (total > ch ? 5 : 0);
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
        int round = Theme.windowRadius();
        ui.box(wx, wy, ww, wh, round, Theme.window());
        if (glass) ui.glow(wx, wy, ww, wh / 3, round, 0x24FFFFFF, 0x00FFFFFF);
        // rounded on the window's side only: drawn wider and cut at the divider
        ui.clip(wx, wy, wx + SIDE, wy + wh);
        ui.box(wx, wy, SIDE + round, wh, round, Theme.sidebar());
        ui.unclip();
        ui.fill(wx + SIDE, wy + 1, wx + SIDE + 1, wy + wh - 1, Theme.edge());
        ui.border(wx, wy, ww, wh, round, Theme.edge());

        ui.icon(Ui.Icon.LOGO, wx + 9, wy + 7, Theme.accent(), 1);
        ui.text(Cuttlefish.NAME, wx + 21, wy + 7, Theme.TEXT);
        ui.text(caption(Texts.text("ui.profile")), wx + 8, wy + 22, Theme.FAINT);
        ui.text(caption(Texts.text("ui.looks")), wx + 8, looksCaption, Theme.FAINT);
        ui.text(caption(Texts.text("ui.this_server")), wx + 8, serverCaption, Theme.FAINT);
        ui.text(caption(Texts.text("ui.general")), wx + 8, generalCaption, Theme.FAINT);
        Nav on = nav.stream().filter(item -> !item.profile && item.key.equals(page())).findFirst().orElse(null);
        if (on != null) {
            double y = wy + picked.to(on.getY() - wy, 22);
            ui.boxAt(on.getX(), y, on.getWidth(), on.getHeight(), Theme.radius(), Theme.rowHover());
            ui.boxAt(on.getX(), y + 2, 2, on.getHeight() - 4, 0, Theme.accent());
        } else picked.forget();
        for (Nav item : nav) ui.widget(item);

        int headX = cx + (backButton != null ? 14 : 0), headRoom = Math.max(20, (head.isEmpty() ? cx + cw
                : head.getFirst().getX() - (head.getFirst() instanceof net.minecraft.client.gui.components.EditBox ? 14 : 0)) - headX - 6);
        if (backButton != null) ui.widget(backButton);
        Component heading = ui.fit(heading(), headRoom);
        ui.text(heading, headX, wy + 8, Theme.TEXT);
        Component tag = headingTag();
        int tagRoom = headRoom - Ui.width(heading) - 12;
        if (tag != null && tagRoom >= 40) {
            tag = ui.fit(tag, tagRoom);
            int tx = headX + Ui.width(heading) + 6;
            ui.box(tx, wy + 6, Ui.width(tag) + 6, 12, Theme.well());
            ui.text(tag, tx + 3, wy + 8, Theme.MUTED);
        }
        for (AbstractWidget widget : head) {
            if (widget instanceof net.minecraft.client.gui.components.EditBox) drawSearch(ui, widget);
            ui.widget(widget);
        }

        ui.clip(cx, cy, cx + cw, cy + ch);
        Row hovered = null;
        double entered = Motion.since(pageAt, 200);
        ui.graphics.pose().pushMatrix();
        ui.graphics.pose().translate(0, (float) (-(scroll - Math.floor(scroll)) + (1 - entered) * 10));
        for (Row row : rows) {
            if (row.y + row.extent() <= cy || row.y >= cy + ch) continue;
            boolean over = ui.over(row.x, row.y, row.w, row.height()) && ui.mouseY >= cy && ui.mouseY < cy + ch;
            if (over) hovered = row;
            double lit = row.hover.to(over && row.hoverable() ? 1 : 0);
            if (row.card()) ui.box(row.x, row.y, row.w, row.height(), Ui.mix(Theme.row(), Theme.rowHover(), lit));
            row.draw(ui, over);
            for (AbstractWidget widget : row.widgets()) ui.widget(widget);
        }
        ui.graphics.pose().popMatrix();
        if (entered < 1) ui.fill(cx, cy, cx + cw, cy + ch, Theme.fade(Theme.window(), 1 - entered));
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
        Component hint = overlay instanceof Menu menu ? menu.hint(ui.mouseX, ui.mouseY) : hovered == null ? null : hovered.hint(ui);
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
        if (overlay == null) return super.mouseClicked(event, doubled);
        if (overlay.inside(event.x(), event.y())) overlay.click(event, doubled);
        else closeOverlay();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay == null) return super.mouseDragged(event, dx, dy);
        overlay.drag(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (overlay != null) overlay.release();
        return super.mouseReleased(event);
    }

    final void openOverlay(Overlay opened) {
        closeOverlay();
        overlay = opened;
    }

    final void closeOverlay() {
        Overlay was = overlay;
        overlay = null;
        if (was == null) return;
        was.closed();
        closing = was;
        closedAt = System.nanoTime();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay != null) {
            overlay.scroll(scrollY);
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
        opening(ui, () -> {
            paint(ui);
            if (closing != null && !unroll(ui, closing, 1 - Motion.since(closedAt, 120))) closing = null;
            if (overlay != null) unroll(ui, overlay, Motion.since(overlay.opened, 140));
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (minecraft == null || minecraft.level == null) {
            super.extractBackground(graphics);
            return;
        }
        if (Theme.glass()) extractBlurredBackground(graphics);
        graphics.fill(0, 0, width, height, Theme.fade(Theme.glass() ? 0x30000000 : 0x90000000, Motion.since(openedAt, 180)));
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        Ui ui = new Ui(graphics, mouseX, mouseY);
        opening(ui, () -> {
            paint(ui);
            if (closing != null && !unroll(ui, closing, 1 - Motion.since(closedAt, 120))) closing = null;
            if (overlay != null) unroll(ui, overlay, Motion.since(overlay.opened, 140));
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (minecraft == null || minecraft.level == null) {
            super.extractBackground(graphics, mouseX, mouseY, delta);
            return;
        }
        if (Theme.glass()) extractBlurredBackground(graphics);
        graphics.fill(0, 0, width, height, Theme.fade(Theme.glass() ? 0x30000000 : 0x90000000, Motion.since(openedAt, 180)));
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        Ui ui = new Ui(graphics, mouseX, mouseY);
        opening(ui, () -> {
            paint(ui);
            if (closing != null && !unroll(ui, closing, 1 - Motion.since(closedAt, 120))) closing = null;
            if (overlay != null) unroll(ui, overlay, Motion.since(overlay.opened, 140));
        });
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (minecraft == null || minecraft.level == null) {
            super.renderBackground(graphics, mouseX, mouseY, delta);
            return;
        }
        if (Theme.glass()) renderBlurredBackground(graphics);
        graphics.fill(0, 0, width, height, Theme.fade(Theme.glass() ? 0x30000000 : 0x90000000, Motion.since(openedAt, 180)));
    }
    *///?}

    /** The window grows in from a little smaller when the menus open. */
    private void opening(Ui ui, Runnable draw) {
        Ui.resetClips();
        double t = Motion.since(openedAt, 180);
        if (t >= 1) {
            draw.run();
            return;
        }
        float scale = (float) (0.94 + 0.06 * t), mx = wx + ww / 2f, my = wy + wh / 2f;
        ui.graphics.pose().pushMatrix();
        ui.graphics.pose().translate(mx, my);
        ui.graphics.pose().scale(scale, scale);
        ui.graphics.pose().translate(-mx, -my);
        draw.run();
        ui.graphics.pose().popMatrix();
    }

    /** Drawn {@code t} of the way unrolled; false once nothing of it shows. */
    private static boolean unroll(Ui ui, Overlay overlay, double t) {
        if (t <= 0) return false;
        if (t >= 1) {
            overlay.draw(ui);
            return true;
        }
        int[] b = overlay.bounds();
        int shown = (int) Math.ceil((b[3] + 2) * t);
        if (overlay.upward()) ui.clip(b[0], b[1] + b[3] - shown, b[0] + b[2] + 1, b[1] + b[3] + 2);
        else ui.clip(b[0], b[1], b[0] + b[2] + 1, b[1] + shown);
        overlay.draw(ui);
        ui.unclip();
        return true;
    }

    // ---- rows

    /** One line of the scrolled area; it places its own widgets. */
    abstract static class Row {

        int x, y, w;
        final Motion hover = new Motion();

        abstract int height();

        /** How far down it draws, when more than its own height. */
        int extent() { return height(); }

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

    /** Drawn over the page; takes every click, and one outside closes it. */
    abstract static class Overlay {

        final long opened = System.nanoTime();

        /** x, y, w, h. */
        abstract int[] bounds();

        /** Unrolled from its bottom edge, for one opened above its control. */
        boolean upward() { return false; }

        abstract boolean inside(double mouseX, double mouseY);

        abstract void click(MouseButtonEvent event, boolean doubled);

        void drag(double mouseX, double mouseY) {}

        void release() {}

        void scroll(double by) {}

        void closed() {}

        abstract void draw(Ui ui);
    }

    /** The saved colors on top; any other: saturation and brightness in the square, hue on the bar, or typed as hex. */
    final class ColorPicker extends Overlay {

        private static final int SQUARE = 104, TALL = 58, BAR = 9, SAVED = 12;

        private final Setting setting;
        private final AbstractWidget under;
        private final int x, y, w, h;
        private final net.minecraft.client.gui.components.EditBox hex;
        private float hue, sat, val;
        private int dragging; // 1 square, 2 bar
        private long applied;
        private boolean syncing;

        ColorPicker(Setting setting, AbstractWidget under) {
            this.setting = setting;
            this.under = under;
            w = 6 + SQUARE + 5 + BAR + 6;
            h = 6 + SAVED + 6 + TALL + 6 + 14 + 6;
            x = Math.min(under.getX() + under.getWidth() - w, wx + ww - 6 - w);
            int below = under.getY() + under.getHeight() + 3;
            y = below + h <= wy + wh - 4 ? below : under.getY() - 3 - h;
            take(Theme.color(setting, setting.value()));
            hex = new net.minecraft.client.gui.components.EditBox(font, x + 28, top() + TALL + 6 + 3, w - 34, 9, Texts.text("ui.hex"));
            hex.setBordered(false);
            hex.setMaxLength(7);
            sync();
            hex.setResponder(text -> {
                if (syncing) return;
                int color = Theme.hex(text.startsWith("#") ? text : "#" + text);
                if (color == -1) return;
                take(color);
                setting.set(Theme.hex(color));
            });
            addWidget(hex);
        }

        private int color() { return Ui.rgb(hue, sat, val); }

        private void take(int color) {
            float[] hsv = Ui.hsv(color);
            hue = hsv[0];
            sat = hsv[1];
            val = hsv[2];
        }

        private int top() { return y + 6 + SAVED + 6; }

        /** The middle of a saved color's swatch. */
        int[] saved(int i) {
            int slot = (w - 12) / setting.options().size();
            return new int[] {x + 6 + slot * i + slot / 2, y + 6 + SAVED / 2};
        }

        private int savedAt(double mx, double my) {
            if (my < y + 6 || my >= y + 6 + SAVED) return -1;
            for (int i = 0; i < setting.options().size(); i++) if (Math.abs(mx - saved(i)[0]) <= SAVED / 2.0) return i;
            return -1;
        }

        @Override
        int[] bounds() { return new int[] {x, y, w, h}; }

        @Override
        boolean upward() { return y < under.getY(); }

        private void sync() {
            syncing = true;
            hex.setValue(Theme.hex(color()));
            syncing = false;
        }

        private void apply(boolean now) {
            sync();
            long time = System.currentTimeMillis();
            if (!now && time - applied < 80) return;
            applied = time;
            String value = Theme.hex(color());
            if (!value.equals(setting.value())) setting.set(value);
        }

        @Override
        boolean inside(double mouseX, double mouseY) { return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h; }

        @Override
        void click(MouseButtonEvent event, boolean doubled) {
            double mx = event.x(), my = event.y();
            if (hex.isMouseOver(mx, my)) {
                setFocused(hex);
                hex.mouseClicked(event, doubled);
                return;
            }
            int pick = savedAt(mx, my);
            if (pick >= 0) {
                String name = setting.options().get(pick);
                setting.set(name);
                take(Theme.color(setting, name));
                sync();
                return;
            }
            if (mx >= x + 6 && mx < x + 6 + SQUARE && my >= top() && my < top() + TALL) dragging = 1;
            else if (mx >= x + w - 6 - BAR && mx < x + w - 6 && my >= top() && my < top() + TALL) dragging = 2;
            else return;
            drag(mx, my);
        }

        @Override
        void drag(double mouseX, double mouseY) {
            if (dragging == 0) return;
            float down = (float) Math.clamp((mouseY - top()) / (TALL - 1), 0.0, 1.0);
            if (dragging == 1) {
                sat = (float) Math.clamp((mouseX - x - 6) / (SQUARE - 1), 0.0, 1.0);
                val = 1 - down;
            } else hue = down;
            apply(false);
        }

        @Override
        void release() {
            if (dragging != 0) apply(true);
            dragging = 0;
        }

        @Override
        void closed() {
            if (getFocused() == hex) setFocused(null);
            removeWidget(hex);
        }

        @Override
        void draw(Ui ui) {
            ui.box(x + 1, y + 2, w, h, 0x50000000);
            ui.box(x, y, w, h, Theme.popup());
            ui.border(x, y, w, h, Theme.edge());
            List<String> saved = setting.options();
            int over = savedAt(ui.mouseX, ui.mouseY);
            for (int i = 0; i < saved.size(); i++) {
                int[] at = saved(i);
                if (saved.get(i).equals(setting.value())) ui.box(at[0] - 6, at[1] - 6, 12, 12, 6, Theme.TEXT);
                else if (i == over) ui.box(at[0] - 6, at[1] - 6, 12, 12, 6, Theme.rowHover());
                ui.box(at[0] - 4, at[1] - 4, 8, 8, 4, Theme.color(setting, saved.get(i)));
                ui.border(at[0] - 4, at[1] - 4, 8, 8, 4, 0x40FFFFFF);
            }
            int sx = x + 6, sy = top(), bx = x + w - 6 - BAR;
            ui.shades(sx, sy, SQUARE, TALL, hue);
            ui.hues(bx, sy, BAR, TALL);
            int px = sx + Math.round(sat * (SQUARE - 1)), py = sy + Math.round((1 - val) * (TALL - 1));
            ui.border(px - 3, py - 3, 7, 7, 3, 0xFF000000);
            ui.border(px - 2, py - 2, 5, 5, 2, 0xFFFFFFFF);
            int hy = sy + Math.round(hue * (TALL - 1));
            ui.border(bx - 1, hy - 2, BAR + 2, 5, 1, 0xFF000000);
            ui.border(bx, hy - 1, BAR, 3, 0, 0xFFFFFFFF);
            int fy = sy + TALL + 6;
            ui.box(x + 6, fy, 16, 14, color());
            ui.box(x + 25, fy, w - 31, 14, Theme.well());
            ui.border(x + 25, fy, w - 31, 14, getFocused() == hex ? Theme.accent() : Theme.edge());
            ui.widget(hex);
        }
    }

    /** A list under a control: captions, then items with a check on the current one; a click runs one and closes the list. */
    final class Menu extends Overlay {

        private static final int ITEM = 15, CAPTION = 12, APART = 3;

        record Item(Component label, boolean caption, boolean current, boolean apart, @Nullable Component hint, Runnable run) {

            static Item caption(Component label) { return new Item(label, true, false, false, null, () -> {}); }

            static Item of(Component label, boolean current, @Nullable Component hint, Runnable run) { return new Item(label, false, current, false, hint, run); }

            Item separated() { return new Item(label, caption, current, true, hint, run); }
        }

        private final List<Item> items;
        private final AbstractWidget under;
        private final int x, y, w, h, full;
        private double offset;

        @Override
        int[] bounds() { return new int[] {x, y, w, h}; }

        @Override
        boolean upward() { return y < under.getY(); }

        Menu(AbstractWidget under, List<Item> items) {
            this.items = items;
            this.under = under;
            w = Math.max(under.getWidth(), 150);
            x = Math.min(under.getX(), wx + ww - 6 - w);
            int sum = 6;
            for (Item item : items) sum += (item.caption ? CAPTION : ITEM) + (item.apart ? APART : 0);
            full = sum;
            int below = under.getY() + under.getHeight() + 2, roomBelow = wy + wh - 6 - below, roomAbove = under.getY() - 2 - (wy + 6);
            if (full <= roomBelow || roomBelow >= roomAbove) {
                y = below;
                h = Math.min(full, roomBelow);
            } else {
                h = Math.min(full, roomAbove);
                y = under.getY() - 2 - h;
            }
        }

        @Override
        void scroll(double by) { offset = Math.clamp(offset - by * 15, 0, Math.max(0, full - h)); }

        @Override
        boolean inside(double mouseX, double mouseY) { return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h; }

        private int top(Item wanted) {
            double at = y + 3 - offset;
            for (Item item : items) {
                if (item.apart) at += APART;
                if (item == wanted) return (int) at;
                at += item.caption ? CAPTION : ITEM;
            }
            return Integer.MIN_VALUE;
        }

        private @Nullable Item at(double mouseX, double mouseY) {
            if (!inside(mouseX, mouseY)) return null;
            for (Item item : items) {
                int top = top(item);
                if (!item.caption && mouseY >= top && mouseY < top + ITEM) return item;
            }
            return null;
        }

        /** The middle of an item by its words; null when there is none. */
        int @Nullable [] spot(String label) {
            for (Item item : items) if (!item.caption && item.label.getString().equals(label)) return new int[] {x + w / 2, top(item) + ITEM / 2};
            return null;
        }

        @Nullable Component hint(double mouseX, double mouseY) {
            Item item = at(mouseX, mouseY);
            return item == null ? null : item.hint;
        }

        @Override
        void click(MouseButtonEvent event, boolean doubled) {
            Item item = at(event.x(), event.y());
            if (item == null) return;
            closeOverlay();
            item.run.run();
        }

        @Override
        void draw(Ui ui) {
            ui.box(x + 1, y + 2, w, h, 0x50000000);
            ui.box(x, y, w, h, Theme.popup());
            ui.border(x, y, w, h, Theme.edge());
            Item over = at(ui.mouseX, ui.mouseY);
            ui.clip(x + 1, y + 1, x + w - 1, y + h - 1);
            for (Item item : items) {
                int at = top(item);
                if (item.apart) ui.fill(x + 4, at - 2, x + w - 4, at - 1, Theme.edge());
                if (item.caption) {
                    ui.text(caption(item.label), x + 7, at + 3, Theme.FAINT);
                    continue;
                }
                if (item == over) ui.box(x + 3, at, w - 6, ITEM, Theme.rowHover());
                if (item.current) ui.icon(Ui.Icon.CHECK, x + w - 15, at + (ITEM - 8) / 2, Theme.accent(), 1);
                ui.text(ui.fit(item.label, w - 30), x + 9, at + (ITEM - 8) / 2 + 1, item.current || item == over ? Theme.TEXT : Theme.MUTED);
            }
            ui.unclip();
        }
    }

    /** The profile chip's list: every profile, a click uses one; then the profiles page. */
    private Menu profiles() {
        List<Menu.Item> items = new ArrayList<>();
        Base now = Profiles.base();
        section(items, Texts.source(Base.Kind.SAVED), Profiles.saved().stream().map(Base::saved).toList(), now);
        section(items, Texts.source(Base.Kind.SERVER), Profiles.listed().stream().map(listed -> Base.server(listed.name())).toList(), now);
        section(items, Texts.source(Base.Kind.ERA), Profiles.ERAS.stream().map(Base::era).toList(), now);
        items.add(Menu.Item.of(Texts.text("ui.manage"), false, null, () -> go(new ProfilesPage(before))).separated());
        return new Menu(nav.getFirst(), items);
    }

    private void section(List<Menu.Item> items, Component name, List<Base> bases, Base now) {
        if (bases.isEmpty()) return;
        items.add(Menu.Item.caption(name));
        for (Base base : bases) items.add(Menu.Item.of(Texts.base(base), now.equals(base), null, () -> {
            Profiles.use(base);
            rebuild();
        }));
    }

    /** The middle of an item in the open list, by its words; null when none is open or it has none. */
    public int @Nullable [] menuSpot(String label) { return overlay instanceof Menu menu ? menu.spot(label) : null; }

    /** A side menu item: the profile on top, then the pages. */
    final class Nav extends Widget {

        final Object key;
        private final Ui.Icon icon;
        private final Supplier<Component> label;
        private final @Nullable Supplier<Integer> badge;
        private final Runnable open;
        private final boolean profile;
        private final Motion lit = new Motion();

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
                boolean open = overlay instanceof Menu;
                ui.box(x, y, w, h, hovered || open ? Theme.rowHover() : Theme.well());
                ui.border(x, y, w, h, open ? Theme.accent() : hovered ? Theme.MUTED : Theme.edge());
                ui.text(ui.fit(label.get(), w - 20), x + 6, y + (h - 8) / 2, Theme.TEXT);
                ui.icon(Ui.Icon.DOWN, x + w - 13, y + (h - 8) / 2, open || hovered ? Theme.TEXT : Theme.MUTED, 1);
                return;
            }
            double lit = this.lit.to(hovered && !on ? 1 : 0);
            if (lit > 0) ui.box(x, y, w, h, Theme.fade(Theme.row(), lit));
            int color = on || hovered ? Theme.TEXT : Theme.MUTED;
            ui.icon(icon, x + 5, y + (h - 8) / 2, color, 1);
            int count = badge == null ? 0 : badge.get(), badgeWidth = 0;
            if (count > 0) {
                String n = String.valueOf(count);
                badgeWidth = Ui.width(n) + 6;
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
