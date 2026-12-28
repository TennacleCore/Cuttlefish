package io.github.term4.cuttlefish.screen.ui;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** The controls a row holds: choices side by side, a switch and a slider. */
final class Controls {

    private Controls() {}

    /** Side by side in a well; the chosen one filled with the accent. */
    static final class Choices extends Widget {

        private final List<Component> labels;
        private final IntSupplier chosen;
        private final IntConsumer choose;
        private int[] edges = new int[0];
        boolean locked;
        /** Per choice, what fills it once picked; 0 for the accent. */
        int @Nullable [] fills;
        private static final java.util.Map<Object, Slide> KEPT = new java.util.HashMap<>();
        private Slide slide = new Slide();

        /** Where the highlight stands, relative to the control so scrolling doesn't drag it, and the color it fades through. */
        private static final class Slide {
            final Motion left = new Motion(), right = new Motion(), blend = new Motion();
            int from, to, shown;
            boolean colored;

            int fill(int target) {
                if (!colored) from = to = shown = target;
                colored = true;
                if (target != to) {
                    from = shown;
                    to = target;
                    blend.at(0);
                }
                return shown = Ui.mix(from, to, blend.to(1, 14));
            }
        }

        Choices(List<Component> labels, IntSupplier chosen, IntConsumer choose) {
            super(0, 14, labels.isEmpty() ? Component.empty() : labels.getFirst());
            this.labels = labels;
            this.chosen = chosen;
            this.choose = choose;
        }

        /** Each as wide, unless one's words wouldn't fit; then each fits its words and shares what is left. */
        private void split() {
            int n = labels.size(), width = getWidth() - 2;
            edges = new int[n + 1];
            int[] needs = new int[n];
            int needed = 0, widest = 0;
            for (int i = 0; i < n; i++) {
                needed += needs[i] = Ui.width(labels.get(i)) + 8;
                widest = Math.max(widest, needs[i]);
            }
            boolean even = widest <= width / n || needed > width;
            int at = getX() + 1;
            for (int i = 0; i < n; i++) {
                edges[i] = at;
                at += i == n - 1 ? getX() + 1 + width - at : even ? width / n : needs[i] + (width - needed) / n;
            }
            edges[n] = getX() + 1 + width;
        }

        /** Slides from where the last control under {@code key} stood, so a rebuilt page doesn't jump. */
        Choices kept(Object key) {
            slide = KEPT.computeIfAbsent(key, k -> new Slide());
            return this;
        }

        /** Wide enough for every label. */
        int needed() {
            int sum = 2;
            for (Component label : labels) sum += Ui.width(label) + 8;
            return sum;
        }

        int[] middle(int i) {
            split();
            return new int[] {(edges[i] + edges[i + 1]) / 2, getY() + getHeight() / 2};
        }

        int at(double mouseX) {
            for (int i = 0; i < labels.size(); i++) if (mouseX >= edges[i] && mouseX < edges[i + 1]) return i;
            return -1;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            split();
            int y = getY(), h = getHeight(), on = chosen.getAsInt();
            ui.box(getX(), y, getWidth(), h, Theme.well());
            int over = hovered ? at(ui.mouseX) : -1;
            for (int i = 0; i < labels.size(); i++) {
                if (i == on || i != over || locked) continue;
                int x0 = edges[i], x1 = edges[i + 1] - (i < labels.size() - 1 ? 1 : 0);
                ui.box(x0, y + 1, x1 - x0, h - 2, Theme.rowHover());
            }
            if (on >= 0 && on < labels.size()) {
                int x0 = edges[on], x1 = edges[on + 1] - (on < labels.size() - 1 ? 1 : 0);
                double l = getX() + slide.left.to(x0 - getX()), r = getX() + slide.right.to(x1 - getX());
                int fill = slide.fill(locked ? Theme.FAINT : fills != null && fills[on] != 0 ? fills[on] : Theme.accent());
                ui.boxAt(l, y + 1, r - l, h - 2, Theme.radius(), fill);
            } else {
                slide.left.forget();
                slide.right.forget();
            }
            for (int i = 0; i < labels.size(); i++) {
                int x0 = edges[i], x1 = edges[i + 1] - (i < labels.size() - 1 ? 1 : 0);
                int color = i == on ? Theme.ON_ACCENT : locked ? Theme.FAINT : i == over ? Theme.TEXT : Theme.MUTED;
                Component label = ui.fit(labels.get(i), x1 - x0 - 4);
                ui.centered(label, (x0 + x1) / 2, y + (h - 8) / 2, color);
            }
        }

        @Override
        void click(double mouseX, double mouseY) {
            if (locked) return;
            int i = at(mouseX);
            if (i >= 0) choose.accept(i);
        }
    }

    /** One color, named on it; a click opens the picker. */
    static final class Well extends Widget {

        private final IntSupplier color;
        private final Supplier<Component> label;
        private final Runnable open;

        Well(Component name, IntSupplier color, Supplier<Component> label, Runnable open) {
            super(80, 14, name);
            this.color = color;
            this.label = label;
            this.open = open;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight(), c = color.getAsInt();
            ui.box(x, y, w, h, c);
            // dark backgrounds vanish on the row without it
            ui.border(x, y, w, h, hovered ? Theme.TEXT : 0x40FFFFFF);
            ui.centered(ui.fit(label.get(), w - 6), x + w / 2, y + (h - 8) / 2, Ui.readable(c));
        }

        @Override
        void click(double mouseX, double mouseY) { open.run(); }
    }

    /** On and off. */
    static final class Switch extends Widget {

        private final Supplier<Boolean> on;
        private final Consumer<Boolean> set;
        boolean locked;
        /** Filled with while on; 0 for the accent. */
        int color;
        private final Motion knob = new Motion();

        Switch(Component name, Supplier<Boolean> on, Consumer<Boolean> set) {
            super(22, 12, name);
            this.on = on;
            this.set = set;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            double t = knob.to(on.get() ? 1 : 0, 22);
            int x = getX(), y = getY();
            int off = hovered ? Theme.rowHover() : Theme.well();
            ui.box(x, y, 22, 12, locked ? Theme.FAINT : Ui.mix(off, color == 0 ? Theme.accent() : color, t));
            if (t < 1) ui.border(x, y, 22, 12, Theme.fade(Theme.edge(), 1 - t));
            ui.boxAt(x + 2 + 10 * t, y + 2, 8, 8, Theme.radius(), Ui.mix(Theme.MUTED, Theme.ON_ACCENT, t));
        }

        @Override
        void click(double mouseX, double mouseY) {
            if (!locked) set.accept(!on.get());
        }
    }

    /** A track with a knob; drags as the vanilla slider does. */
    static final class Slider extends Widget {

        private final DoubleSupplier value;
        private final DoubleConsumer set;
        private final Supplier<String> shown;

        Slider(Component name, DoubleSupplier value, DoubleConsumer set, Supplier<String> shown) {
            super(0, 14, name);
            this.value = value;
            this.set = set;
            this.shown = shown;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth() - 36;
            double v = Math.clamp(value.getAsDouble(), 0.0, 1.0);
            ui.box(x, y + 5, w, 4, Theme.well());
            int filled = (int) Math.round(v * (w - 8));
            ui.box(x, y + 5, filled + 4, 4, Theme.accent());
            ui.box(x + filled, y + 1, 8, 12, hovered ? Theme.TEXT : Theme.MUTED);
            String text = shown.get();
            ui.text(text, x + getWidth() - Ui.width(text), y + 3, Theme.TEXT);
        }

        private void to(double mouseX) {
            int w = getWidth() - 36;
            set.accept(Math.clamp((mouseX - getX() - 4) / (w - 8), 0.0, 1.0));
        }

        @Override
        void click(double mouseX, double mouseY) { to(mouseX); }

        @Override
        protected void onDrag(MouseButtonEvent event, double dx, double dy) { to(event.x()); }
    }

    /** What a row uses now, opening where it is chosen. */
    static final class Select extends Widget {

        private final Supplier<Component> shown;
        private final Ui.Icon icon;
        private final Runnable open;

        Select(Component name, Supplier<Component> shown, Ui.Icon icon, Runnable open) {
            super(0, 14, name);
            this.shown = shown;
            this.icon = icon;
            this.open = open;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            ui.box(x, y, w, h, hovered ? Theme.rowHover() : Theme.well());
            ui.border(x, y, w, h, hovered ? Theme.accent() : Theme.edge());
            ui.text(ui.fit(shown.get(), w - 20), x + 6, y + (h - 8) / 2, hovered ? Theme.TEXT : Theme.MUTED);
            ui.icon(icon, x + w - 12, y + (h - 8) / 2 + 1, hovered ? Theme.TEXT : Theme.MUTED, 1);
        }

        @Override
        void click(double mouseX, double mouseY) { open.run(); }
    }

    /** A small icon a card shows on its right, for an action on it alone. */
    record Action(Ui.Icon icon, Component name, Runnable run) {}

    /** A card: a name, a line under it, a tag at the right, and action icons; a click uses it. */
    static final class Card extends Widget {

        private static final int ICON = 12;

        final Component name, detail;
        private final @Nullable Component tag;
        private final int tagColor;
        private final boolean dashed;
        private final Supplier<Boolean> current;
        private final Runnable use;
        private final List<Action> actions;
        @Nullable Component hint;

        Card(Component name, Component detail, @Nullable Component tag, int tagColor, boolean dashed, Supplier<Boolean> current, Runnable use,
             List<Action> actions) {
            super(0, 30, name);
            this.name = name;
            this.detail = detail;
            this.tag = tag;
            this.tagColor = tagColor;
            this.dashed = dashed;
            this.current = current;
            this.use = use;
            this.actions = actions;
        }

        private int actionAt(double mouseX, double mouseY) {
            int top = getY() + getHeight() - 3 - ICON;
            for (int i = 0; i < actions.size(); i++) {
                int left = getX() + getWidth() - 3 - (actions.size() - i) * (ICON + 1);
                if (mouseX >= left && mouseX < left + ICON && mouseY >= top && mouseY < top + ICON) return i;
            }
            return -1;
        }

        /** The hovered action's name, else the card's hint. */
        @Nullable Component hint(double mouseX, double mouseY) {
            int i = actionAt(mouseX, mouseY);
            return i >= 0 ? actions.get(i).name() : hint;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            if (dashed) {
                int line = hovered ? Theme.MUTED : Theme.edge();
                for (int dx = 4; dx < w - 4; dx += 4) {
                    ui.fill(x + dx, y, x + dx + 2, y + 1, line);
                    ui.fill(x + dx, y + h - 1, x + dx + 2, y + h, line);
                }
                for (int dy = 4; dy < h - 4; dy += 4) {
                    ui.fill(x, y + dy, x + 1, y + dy + 2, line);
                    ui.fill(x + w - 1, y + dy, x + w, y + dy + 2, line);
                }
                ui.centered(name, x + w / 2, y + (h - 8) / 2, hovered ? Theme.TEXT : Theme.FAINT);
                return;
            }
            boolean on = current.get();
            ui.box(x, y, w, h, on ? Theme.tint() : hovered ? Theme.rowHover() : Theme.row());
            ui.border(x, y, w, h, on ? Theme.accent() : Theme.edge());
            int tagWidth = 0;
            if (tag != null) {
                if (tagColor == 0) {
                    ui.icon(Ui.Icon.LOCK, x + w - 13, y + 5, Theme.FAINT, 1);
                    tagWidth = 10;
                } else {
                    tagWidth = Ui.width(tag) + 6;
                    ui.box(x + w - 5 - tagWidth, y + 4, tagWidth, 11, Math.min(Theme.radius(), 3), tagColor);
                    ui.text(tag, x + w - 2 - tagWidth, y + 6, Theme.ON_ACCENT);
                }
            }
            ui.text(ui.fit(name, w - 14 - tagWidth), x + 6, y + 6, Theme.TEXT);
            int icons = hovered && !actions.isEmpty() ? actions.size() * (ICON + 1) + 2 : 0;
            ui.text(ui.fit(detail, w - 12 - icons), x + 6, y + 18, Theme.MUTED);
            if (icons == 0) return;
            int over = actionAt(ui.mouseX, ui.mouseY), top = y + h - 3 - ICON;
            for (int i = 0; i < actions.size(); i++) {
                int left = x + w - 3 - (actions.size() - i) * (ICON + 1);
                if (i == over) ui.box(left, top, ICON, ICON, Theme.rowHover());
                ui.icon(actions.get(i).icon(), left + 2, top + 2, i == over ? Theme.TEXT : Theme.MUTED, 1);
            }
        }

        @Override
        void click(double mouseX, double mouseY) {
            int i = actionAt(mouseX, mouseY);
            if (i >= 0) actions.get(i).run().run();
            else use.run();
        }
    }
}
