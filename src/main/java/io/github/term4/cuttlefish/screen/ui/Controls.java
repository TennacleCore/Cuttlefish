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
        /** Drawn as color boxes instead of words. */
        int @Nullable [] colors;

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
                needed += needs[i] = net.minecraft.client.Minecraft.getInstance().font.width(labels.get(i)) + 8;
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
                int x0 = edges[i], x1 = edges[i + 1] - (i < labels.size() - 1 ? 1 : 0);
                boolean picked = i == on;
                if (colors != null) {
                    int mid = (x0 + x1) / 2;
                    if (picked) ui.box(mid - 6, y + 1, 12, h - 2, Theme.TEXT);
                    else if (i == over) ui.box(mid - 6, y + 1, 12, h - 2, Theme.rowHover());
                    ui.box(mid - 4, y + 3, 8, h - 6, colors[i]);
                    continue;
                }
                if (picked) ui.box(x0, y + 1, x1 - x0, h - 2, locked ? Theme.FAINT : Theme.accent());
                else if (i == over && !locked) ui.box(x0, y + 1, x1 - x0, h - 2, Theme.rowHover());
                int color = picked ? Theme.ON_ACCENT : locked ? Theme.FAINT : i == over ? Theme.TEXT : Theme.MUTED;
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

    /** On and off. */
    static final class Switch extends Widget {

        private final Supplier<Boolean> on;
        private final Consumer<Boolean> set;
        boolean locked;

        Switch(Component name, Supplier<Boolean> on, Consumer<Boolean> set) {
            super(22, 12, name);
            this.on = on;
            this.set = set;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            boolean value = on.get();
            int x = getX(), y = getY();
            ui.box(x, y, 22, 12, locked ? Theme.FAINT : value ? Theme.accent() : hovered ? Theme.rowHover() : Theme.well());
            if (!value) ui.border(x, y, 22, 12, Theme.edge());
            int knob = value ? x + 12 : x + 2;
            ui.box(knob, y + 2, 8, 8, value ? Theme.ON_ACCENT : Theme.MUTED);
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
            ui.text(text, x + getWidth() - ui.font.width(text), y + 3, Theme.TEXT);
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

    /** A selectable card: a name, a line under it, and a tag at the right. */
    static final class Card extends Widget {

        final Component name, detail;
        private final @Nullable Component tag;
        private final int tagColor;
        private final boolean dashed;
        private final Supplier<Boolean> selected;
        private final Runnable select, use;
        @Nullable Component hint;

        Card(Component name, Component detail, @Nullable Component tag, int tagColor, boolean dashed, Supplier<Boolean> selected,
             Runnable select, Runnable use) {
            super(0, 30, name);
            this.name = name;
            this.detail = detail;
            this.tag = tag;
            this.tagColor = tagColor;
            this.dashed = dashed;
            this.selected = selected;
            this.select = select;
            this.use = use;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            if (dashed) {
                for (int dx = 2; dx < w - 2; dx += 4) {
                    ui.fill(x + dx, y, x + dx + 2, y + 1, hovered ? Theme.MUTED : Theme.edge());
                    ui.fill(x + dx, y + h - 1, x + dx + 2, y + h, hovered ? Theme.MUTED : Theme.edge());
                }
                for (int dy = 2; dy < h - 2; dy += 4) {
                    ui.fill(x, y + dy, x + 1, y + dy + 2, hovered ? Theme.MUTED : Theme.edge());
                    ui.fill(x + w - 1, y + dy, x + w, y + dy + 2, hovered ? Theme.MUTED : Theme.edge());
                }
                ui.centered(name, x + w / 2, y + (h - 8) / 2, hovered ? Theme.TEXT : Theme.FAINT);
                return;
            }
            boolean picked = selected.get();
            ui.box(x, y, w, h, picked ? Theme.tint() : hovered ? Theme.rowHover() : Theme.row());
            ui.border(x, y, w, h, picked ? Theme.accent() : Theme.edge());
            int tagWidth = 0;
            if (tag != null) {
                tagWidth = ui.font.width(tag) + 6;
                if (tagColor == 0) ui.icon(Ui.Icon.LOCK, x + w - 13, y + 5, Theme.FAINT, 1);
                else {
                    ui.box(x + w - 5 - tagWidth, y + 4, tagWidth, 11, tagColor);
                    ui.text(tag, x + w - 2 - tagWidth, y + 6, Theme.ON_ACCENT);
                }
                if (tagColor == 0) tagWidth = 10;
            }
            ui.text(ui.fit(name, w - 14 - tagWidth), x + 6, y + 6, Theme.TEXT);
            ui.text(ui.fit(detail, w - 12), x + 6, y + 18, Theme.MUTED);
        }

        @Override
        void click(double mouseX, double mouseY) {
            if (dashed || doubled) use.run();
            else select.run();
        }
    }
}
