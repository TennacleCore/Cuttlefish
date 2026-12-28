package io.github.term4.cuttlefish.screen.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.List;

/** One frame's drawing for the new style: rounded boxes, flat text, clipping and pixel icons. */
public final class Ui {

    //? if >=26.1 {
    final GuiGraphicsExtractor graphics;
    //?} else {
    /*final GuiGraphics graphics;
    *///?}
    final int mouseX, mouseY;
    final Font font = Minecraft.getInstance().font;
    private final int scale = Math.max(1, (int) Math.round(Minecraft.getInstance().getWindow().getGuiScale()));

    //? if >=26.1 {
    Ui(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    //?} else {
    /*Ui(GuiGraphics graphics, int mouseX, int mouseY) {
    *///?}
        this.graphics = graphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    void fill(int x0, int y0, int x1, int y1, int color) {
        if (batch != null) batch.add(x0, y0, x1, y1, color);
        else graphics.fill(x0, y0, x1, y1, color);
    }

    void box(int x, int y, int w, int h, int color) { box(x, y, w, h, Theme.radius(), color); }

    void box(int x, int y, int w, int h, int radius, int color) {
        inPixels(() -> rounded(x * scale, y * scale, w * scale, h * scale, radius * scale, color, 0));
    }

    /** At a fraction of a GUI unit, for things in motion. */
    void boxAt(double x, double y, double w, double h, int radius, int color) {
        inPixels(() -> {
            int px = (int) Math.round(x * scale), py = (int) Math.round(y * scale);
            rounded(px, py, (int) Math.round((x + w) * scale) - px, (int) Math.round((y + h) * scale) - py, radius * scale, color, 0);
        });
    }

    /** The left {@code thick} of a box the size of a card, so it follows the card's corners. */
    void edge(int x, int y, int h, int thick, int color) {
        inPixels(() -> {
            int px = x * scale, py = y * scale, ph = h * scale, t = thick * scale, r = Math.max(0, Math.min(Theme.radius() * scale, ph / 2));
            for (int i = 0; i < ph; i++) {
                int corner = i < r ? i : i >= ph - r ? ph - 1 - i : -1;
                double out = corner < 0 ? 0 : inset(corner, r);
                int full = (int) Math.ceil(out);
                if (t > full) fill(px + full, py + i, px + t, py + i + 1, color);
                double covered = full - out;
                if (full > 0 && full <= t && covered > 0.05) fill(px + full - 1, py + i, px + full, py + i + 1, Theme.fade(color, covered));
            }
        });
    }

    void border(int x, int y, int w, int h, int color) { border(x, y, w, h, Theme.radius(), color); }

    void border(int x, int y, int w, int h, int radius, int color) {
        inPixels(() -> rounded(x * scale, y * scale, w * scale, h * scale, radius * scale, color, Math.max(1, scale / 2)));
    }

    /** Fades from {@code top} to {@code bottom}; only the top corners are rounded. */
    void glow(int x, int y, int w, int h, int radius, int top, int bottom) {
        inPixels(() -> {
            int px = x * scale, py = y * scale, pw = w * scale, ph = h * scale, r = Math.min(radius * scale, Math.min(pw, ph) / 2);
            for (int i = 0; i < r; i++) row(px, py + i, pw, inset(i, r), 0, true, mix(top, bottom, i / (double) ph));
            graphics.fillGradient(px, py + r, px + pw, py + ph, mix(top, bottom, r / (double) ph), bottom);
        });
    }

    static int mix(int a, int b, double t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = a >>> shift & 0xFF, cb = b >>> shift & 0xFF;
            out |= (int) Math.round(ca + (cb - ca) * t) << shift;
        }
        return out;
    }

    /** Saturation left to right, brightness top to bottom, for one hue. */
    void shades(int x, int y, int w, int h, float hue) {
        inPixels(() -> {
            int pw = w * scale, ph = h * scale;
            for (int c = 0; c < pw; c++)
                graphics.fillGradient(x * scale + c, y * scale, x * scale + c + 1, y * scale + ph, rgb(hue, c / (float) (pw - 1), 1), 0xFF000000);
        });
    }

    /** Every hue, top to bottom. */
    void hues(int x, int y, int w, int h) {
        inPixels(() -> {
            int px = x * scale, py = y * scale, pw = w * scale, ph = h * scale;
            for (int i = 0; i < ph; i++) row(px, py + i, pw, 0, 0, true, rgb(i / (float) (ph - 1), 1, 1));
        });
    }

    static int rgb(float hue, float sat, float val) {
        float h = (hue - (float) Math.floor(hue)) * 6, f = h - (int) h;
        float p = val * (1 - sat), q = val * (1 - sat * f), t = val * (1 - sat * (1 - f));
        float r, g, b;
        switch ((int) h) {
            case 0 -> { r = val; g = t; b = p; }
            case 1 -> { r = q; g = val; b = p; }
            case 2 -> { r = p; g = val; b = t; }
            case 3 -> { r = p; g = q; b = val; }
            case 4 -> { r = t; g = p; b = val; }
            default -> { r = val; g = p; b = q; }
        }
        return 0xFF000000 | Math.round(r * 255) << 16 | Math.round(g * 255) << 8 | Math.round(b * 255);
    }

    static float[] hsv(int color) {
        float r = (color >> 16 & 0xFF) / 255f, g = (color >> 8 & 0xFF) / 255f, b = (color & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        float hue = d == 0 ? 0 : max == r ? ((g - b) / d) / 6 : max == g ? ((b - r) / d + 2) / 6 : ((r - g) / d + 4) / 6;
        if (hue < 0) hue += 1;
        return new float[] {hue, max == 0 ? 0 : d / max, max};
    }

    /** Drawn in screen pixels, so corners stay round and edges soft at any GUI scale; as one element. */
    private void inPixels(Runnable draw) {
        graphics.pose().pushMatrix();
        graphics.pose().scale(1f / scale, 1f / scale);
        Quads outer = batch;
        batch = new Quads(graphics.pose(), CLIPS.peekLast());
        draw.run();
        if (!batch.empty()) {
            var state = ((io.github.term4.cuttlefish.mixin.screen.GuiStateAccessor) graphics).cuttlefish$state();
            //? if >=26.1 {
            state.addGuiElement(batch.close());
            //?} else {
            /*state.submitGuiElement(batch.close());
            *///?}
        }
        batch = outer;
        graphics.pose().popMatrix();
    }

    private @org.jetbrains.annotations.Nullable Quads batch;
    // vanilla's scissor stack is private: ours mirrors every clip made through here
    private static final java.util.ArrayDeque<net.minecraft.client.gui.navigation.ScreenRectangle> CLIPS = new java.util.ArrayDeque<>();

    /** {@code ring} 0 fills. No pixel is drawn twice, so translucent colors stay even. */
    private void rounded(int x, int y, int w, int h, int radius, int color, int ring) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        int band = ring == 0 ? r : Math.min(Math.max(r, ring), h / 2);
        for (int i = 0; i < band; i++) {
            double out = i < r ? inset(i, r) : 0;
            boolean solid = ring == 0 || i < ring;
            double in = solid ? 0 : ring + (i - ring < r - ring ? inset(i - ring, r - ring) : 0);
            row(x, y + i, w, out, in, solid, color);
            row(x, y + h - 1 - i, w, out, in, solid, color);
        }
        if (ring == 0) fill(x, y + band, x + w, y + h - band, color);
        else {
            fill(x, y + band, x + ring, y + h - band, color);
            fill(x + w - ring, y + band, x + w, y + h - band, color);
        }
    }

    private static double inset(int row, int r) {
        double dy = r - (row + 0.5);
        return r - Math.sqrt(Math.max(0, (double) r * r - dy * dy));
    }

    /** One pixel row: from {@code out} in to the middle when solid, else to {@code in}; the outer pixel faded by how much of it is covered. */
    private void row(int x, int y, int w, double out, double in, boolean solid, int color) {
        int full = (int) Math.ceil(out);
        if (solid) {
            if (w > 2 * full) fill(x + full, y, x + w - full, y + 1, color);
        } else {
            int stop = Math.min(w / 2, (int) Math.round(in));
            if (stop > full) {
                fill(x + full, y, x + stop, y + 1, color);
                fill(x + w - stop, y, x + w - full, y + 1, color);
            }
        }
        double covered = full - out;
        if (full > 0 && covered > 0.05 && w >= 2 * full) {
            int faded = Theme.fade(color, covered);
            fill(x + full - 1, y, x + full, y + 1, faded);
            fill(x + w - full, y, x + w - full + 1, y + 1, faded);
        }
    }

    /** In the font the player picked: Inter, rasterized at this GUI scale so each texel is one screen pixel. */
    static Component styled(Component text) {
        if (!io.github.term4.cuttlefish.Setting.FONT.value().equals("smooth")) return text;
        int scale = Math.clamp(Math.round(Minecraft.getInstance().getWindow().getGuiScale()), 1, 8);
        net.minecraft.network.chat.FontDescription smooth = new net.minecraft.network.chat.FontDescription.Resource(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(io.github.term4.cuttlefish.Cuttlefish.ID, "smooth_" + scale));
        return text.copy().withStyle(style -> style.withFont(smooth));
    }

    static int width(Component text) { return Minecraft.getInstance().font.width(styled(text)); }

    static int width(String text) { return width(Component.literal(text)); }

    void text(Component text, int x, int y, int color) {
        text = styled(text);
        //? if >=26.1 {
        graphics.text(font, text, x, y, color, false);
        //?} else {
        /*graphics.drawString(font, text, x, y, color, false);
        *///?}
    }

    void text(FormattedCharSequence text, int x, int y, int color) {
        //? if >=26.1 {
        graphics.text(font, text, x, y, color, false);
        //?} else {
        /*graphics.drawString(font, text, x, y, color, false);
        *///?}
    }

    void text(String text, int x, int y, int color) { text(Component.literal(text), x, y, color); }

    void centered(Component text, int centerX, int y, int color) { text(text, centerX - width(text) / 2, y, color); }

    /** The text cut to {@code width} with "..." when it doesn't fit. */
    Component fit(Component text, int width) {
        if (width(text) <= width) return text;
        String whole = text.getString();
        int end = whole.length();
        while (end > 0 && width(Component.literal(whole.substring(0, end).stripTrailing() + "...").withStyle(text.getStyle())) > width) end--;
        return Component.literal(whole.substring(0, end).stripTrailing() + "...").withStyle(text.getStyle());
    }

    /** Up to {@code lines} lines, the last cut with "...". */
    void wrapped(Component text, int x, int y, int width, int lines, int color) {
        List<FormattedCharSequence> split = font.split(styled(text), width);
        for (int i = 0; i < Math.min(lines, split.size()); i++) {
            if (i == lines - 1 && split.size() > lines) {
                StringBuilder rest = new StringBuilder();
                for (int j = i; j < split.size(); j++) split.get(j).accept((index, style, code) -> {
                    rest.appendCodePoint(code);
                    return true;
                });
                text(fit(Component.literal(rest.toString()), width), x, y + i * 10, color);
            } else text(split.get(i), x, y + i * 10, color);
        }
    }

    /** A small label in a color, on a tint of it; as wide as it returns. */
    int tag(Component text, int x, int y, int color) {
        int w = width(text) + 6;
        box(x, y, w, 12, Math.min(Theme.radius(), 4), Theme.fade(color, 0.22));
        text(text, x + 3, y + 2, color);
        return w;
    }

    static int tagWidth(Component text) { return width(text) + 6; }

    /** A frame starts unclipped; a throw between clip and unclip must not leak into the next. */
    static void resetClips() { CLIPS.clear(); }

    void clip(int x0, int y0, int x1, int y1) {
        var rect = new net.minecraft.client.gui.navigation.ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformAxisAligned(graphics.pose());
        var last = CLIPS.peekLast();
        if (last != null) rect = java.util.Objects.requireNonNullElse(rect.intersection(last), net.minecraft.client.gui.navigation.ScreenRectangle.empty());
        CLIPS.addLast(rect);
        graphics.enableScissor(x0, y0, x1, y1);
    }

    void unclip() {
        CLIPS.pollLast();
        graphics.disableScissor();
    }

    void widget(AbstractWidget widget) {
        //? if >=26.4 {
        widget.extractRenderState(graphics);
        //?} else if >=26.1 {
        /*widget.extractRenderState(graphics, mouseX, mouseY, 0);
        *///?} else {
        /*widget.render(graphics, mouseX, mouseY, 0);
        *///?}
    }

    boolean over(int x, int y, int w, int h) { return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h; }

    /** {@code size} 1 is 8 GUI units across. Drawn from shapes on a 16-unit grid, in screen pixels. */
    void icon(Icon icon, int x, int y, int color, int size) {
        inPixels(() -> icon.draw.accept(new Pen(x * scale, y * scale, 8f * size * scale / 16, color)));
    }

    /** Draws on an icon's 16-unit grid. */
    final class Pen {

        private final int x, y, color;
        private final float unit;

        Pen(int x, int y, float unit, int color) {
            this.x = x;
            this.y = y;
            this.unit = unit;
            this.color = color;
        }

        private int at(float v) { return Math.round(v * unit); }

        void rect(float x0, float y0, float w, float h, float r) { rect(x0, y0, w, h, r, color); }

        void rect(float x0, float y0, float w, float h, float r, int color) {
            int px = x + at(x0), py = y + at(y0);
            rounded(px, py, x + at(x0 + w) - px, y + at(y0 + h) - py, at(r), color, 0);
        }

        void ring(float x0, float y0, float w, float h, float r, float t) {
            int px = x + at(x0), py = y + at(y0);
            rounded(px, py, x + at(x0 + w) - px, y + at(y0 + h) - py, at(r), color, Math.max(1, at(t)));
        }

        void dot(float cx, float cy, float d) { dot(cx, cy, d, color); }

        void dot(float cx, float cy, float d, int color) { rect(cx - d / 2, cy - d / 2, d, d, d / 2, color); }

        /** A stroke of round dabs, one per screen pixel along it. */
        void line(float x0, float y0, float x1, float y1, float t) {
            float dx = x1 - x0, dy = y1 - y0;
            int steps = Math.max(1, Math.round(Math.max(Math.abs(dx), Math.abs(dy)) * unit));
            int d = Math.max(1, at(t)), r = d / 2;
            for (int i = 0; i <= steps; i++) {
                float f = (float) i / steps;
                int px = x + Math.round((x0 + dx * f) * unit) - r, py = y + Math.round((y0 + dy * f) * unit) - r;
                fill(px, py, px + d, py + d, color);
            }
        }

        int dark() { return Theme.ON_ACCENT; }
    }

    public enum Icon {
        LOGO(p -> {
            p.rect(2, 1, 12, 9, 4.5f);
            p.dot(5.5f, 5.5f, 2.2f, p.dark());
            p.dot(10.5f, 5.5f, 2.2f, p.dark());
            for (float tx : new float[] {3.5f, 6.5f, 9.5f, 12.5f}) p.rect(tx - 0.9f, 9, 1.8f, tx == 3.5f || tx == 12.5f ? 5 : 6.5f, 0.9f, Theme.server());
        }),
        HANDS(p -> {
            p.line(4, 12, 13, 3, 2);
            p.line(2.5f, 8.5f, 7.5f, 13.5f, 2);
            p.line(2.5f, 14, 4, 12.5f, 2);
        }),
        CAMERA(p -> {
            p.rect(1, 4, 10, 8, 2);
            p.rect(11.5f, 5.5f, 3.5f, 5, 1);
        }),
        PLAYERS(p -> {
            p.dot(8, 4.5f, 6);
            p.rect(3, 9, 10, 6, 3);
        }),
        WORLD(p -> {
            p.ring(1.5f, 1.5f, 13, 13, 6.5f, 1.5f);
            p.ring(5, 1.5f, 6, 13, 3, 1.3f);
            p.rect(1.5f, 7.35f, 13, 1.3f, 0.6f);
        }),
        HUD(p -> {
            p.dot(4.5f, 5, 4.5f);
            p.dot(11.5f, 5, 4.5f);
            p.rect(1, 10, 14, 4, 1.5f);
        }),
        MENUS(p -> {
            p.ring(1, 2, 14, 12, 2, 1.5f);
            p.rect(1, 2, 14, 4, 2);
        }),
        RULES(p -> {
            p.ring(2.5f, 1, 11, 14, 2, 1.5f);
            p.rect(5, 4.5f, 6, 1.5f, 0.7f);
            p.rect(5, 7.5f, 6, 1.5f, 0.7f);
            p.rect(5, 10.5f, 4, 1.5f, 0.7f);
        }),
        GAMES(p -> {
            p.rect(1, 4, 14, 8.5f, 4);
            p.rect(3.3f, 7.5f, 4.4f, 1.5f, 0.5f, p.dark());
            p.rect(4.75f, 6.05f, 1.5f, 4.4f, 0.5f, p.dark());
            p.dot(11, 7, 1.8f, p.dark());
            p.dot(12.6f, 9.2f, 1.8f, p.dark());
        }),
        INTERFACE(p -> {
            p.dot(8, 8, 14);
            p.dot(5, 6.5f, 2.4f, p.dark());
            p.dot(8.5f, 4.3f, 2.4f, p.dark());
            p.dot(11.7f, 6.5f, 2.4f, p.dark());
            p.dot(10.3f, 10.8f, 2.8f, p.dark());
        }),
        SEARCH(p -> {
            p.ring(1.5f, 1.5f, 9, 9, 4.5f, 1.6f);
            p.line(9.5f, 9.5f, 13.5f, 13.5f, 2);
        }),
        CLOSE(p -> {
            p.line(3.5f, 3.5f, 12.5f, 12.5f, 1.8f);
            p.line(12.5f, 3.5f, 3.5f, 12.5f, 1.8f);
        }),
        RESET(p -> {
            // an arc open at the top left, its arrow turning back to the left
            float cx = 8, cy = 8.5f, r = 5;
            for (int a = 100; a > -200; a -= 15) {
                double a0 = Math.toRadians(a), a1 = Math.toRadians(a - 15);
                p.line(cx + r * (float) Math.cos(a0), cy - r * (float) Math.sin(a0), cx + r * (float) Math.cos(a1), cy - r * (float) Math.sin(a1), 1.6f);
            }
            float ex = cx + r * (float) Math.cos(Math.toRadians(100)), ey = cy - r * (float) Math.sin(Math.toRadians(100));
            p.line(ex - 2.5f, ey, ex + 0.5f, ey - 2.5f, 1.6f);
            p.line(ex - 2.5f, ey, ex + 0.5f, ey + 2.5f, 1.6f);
        }),
        LOCK(p -> {
            p.ring(4.5f, 1, 7, 9, 3.5f, 1.6f);
            p.rect(2.5f, 7, 11, 8, 2);
        }),
        DOWN(p -> {
            p.line(3.5f, 6, 8, 10.5f, 1.8f);
            p.line(8, 10.5f, 12.5f, 6, 1.8f);
        }),
        LEFT(p -> {
            p.line(10, 3.5f, 5.5f, 8, 1.8f);
            p.line(5.5f, 8, 10, 12.5f, 1.8f);
        }),
        RIGHT(p -> {
            p.line(6, 3.5f, 10.5f, 8, 1.8f);
            p.line(10.5f, 8, 6, 12.5f, 1.8f);
        }),
        CHECK(p -> {
            p.line(2.5f, 8.5f, 6, 12, 1.8f);
            p.line(6, 12, 13.5f, 4.5f, 1.8f);
        }),
        PENCIL(p -> {
            p.line(4, 12, 12, 4, 2.6f);
            p.line(2.5f, 13.5f, 3.5f, 12.5f, 1.6f);
        }),
        GRID(p -> {
            for (float gx : new float[] {1.5f, 9}) for (float gy : new float[] {1.5f, 9}) p.rect(gx, gy, 5.5f, 5.5f, 1.5f);
        }),
        TRASH(p -> {
            p.rect(2, 3, 12, 1.8f, 0.9f);
            p.rect(6, 1, 4, 2.5f, 0.8f);
            p.rect(3.5f, 5.5f, 9, 9.5f, 1.5f);
        });

        final java.util.function.Consumer<Pen> draw;

        Icon(java.util.function.Consumer<Pen> draw) { this.draw = draw; }
    }
}
