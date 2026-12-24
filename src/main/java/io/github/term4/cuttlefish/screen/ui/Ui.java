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
    private static final float RADIUS = 3;

    //? if >=26.1 {
    Ui(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    //?} else {
    /*Ui(GuiGraphics graphics, int mouseX, int mouseY) {
    *///?}
        this.graphics = graphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    void fill(int x0, int y0, int x1, int y1, int color) { graphics.fill(x0, y0, x1, y1, color); }

    void box(int x, int y, int w, int h, int color) { rounded(x, y, w, h, color, 0); }

    void border(int x, int y, int w, int h, int color) { rounded(x, y, w, h, color, Math.max(1, scale / 2)); }

    /** Drawn in screen pixels, so corners stay round and edges soft at any GUI scale; {@code ring} 0 fills. No pixel is drawn twice. */
    private void rounded(int gx, int gy, int gw, int gh, int color, int ring) {
        int x = gx * scale, y = gy * scale, w = gw * scale, h = gh * scale;
        if (w <= 0 || h <= 0) return;
        int r = Math.min(Math.round(RADIUS * scale), Math.min(w, h) / 2);
        graphics.pose().pushMatrix();
        graphics.pose().scale(1f / scale, 1f / scale);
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
        graphics.pose().popMatrix();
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
        }
        else {
            int stop = Math.min(w / 2, (int) Math.round(in));
            if (stop > full) {
                fill(x + full, y, x + stop, y + 1, color);
                fill(x + w - stop, y, x + w - full, y + 1, color);
            }
        }
        double covered = full - out;
        if (full > 0 && covered > 0.05 && w >= 2 * full) {
            int faded = (int) ((color >>> 24) * covered) << 24 | color & 0xFFFFFF;
            fill(x + full - 1, y, x + full, y + 1, faded);
            fill(x + w - full, y, x + w - full + 1, y + 1, faded);
        }
    }

    void text(Component text, int x, int y, int color) {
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

    void centered(Component text, int centerX, int y, int color) { text(text, centerX - font.width(text) / 2, y, color); }

    /** The text cut to {@code width} with "..." when it doesn't fit. */
    Component fit(Component text, int width) {
        if (font.width(text) <= width) return text;
        String cut = font.plainSubstrByWidth(text.getString(), Math.max(0, width - font.width("..."))).stripTrailing();
        return Component.literal(cut + "...").withStyle(text.getStyle());
    }

    /** Up to {@code lines} lines, the last cut with "...". */
    void wrapped(Component text, int x, int y, int width, int lines, int color) {
        List<FormattedCharSequence> split = font.split(text, width);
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

    void clip(int x0, int y0, int x1, int y1) { graphics.enableScissor(x0, y0, x1, y1); }

    void unclip() { graphics.disableScissor(); }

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

    /** An 8x8 picture: {@code #} in {@code color}, {@code b} in the server's color, {@code k} dark. */
    void icon(Icon icon, int x, int y, int color, int scale) {
        for (int row = 0; row < icon.rows.length; row++) {
            String line = icon.rows[row];
            for (int col = 0; col < line.length(); col++) {
                int c = switch (line.charAt(col)) {
                    case '#' -> color;
                    case 'b' -> Theme.server();
                    case 'k' -> Theme.ON_ACCENT;
                    default -> 0;
                };
                if (c != 0) fill(x + col * scale, y + row * scale, x + (col + 1) * scale, y + (row + 1) * scale, c);
            }
        }
    }

    public enum Icon {
        LOGO(".######.", "########", "#k####k#", "########", ".######.", "b.b..b.b", "b.b..b.b", "..b..b.."),
        HANDS("......##", ".....###", "....###.", "#..###..", ".####...", "..##....", ".#.#....", "#......."),
        CAMERA("........", ".##.....", "######..", "#....###", "#....###", "#....###", "######..", "........"),
        PLAYERS("..####..", "..####..", "..####..", "........", ".######.", ".######.", ".######.", ".##..##."),
        WORLD("........", "...##...", "..####..", ".######.", "########", "########", "########", "........"),
        HUD("........", ".##..##.", ".##..##.", "........", "########", "#.#.#.##", "########", "........"),
        MENUS("........", "########", "........", "########", "........", "########", "........", "........"),
        RULES("########", "#......#", "########", "........", "########", "#......#", "########", "........"),
        GAMES("........", ".######.", "#.####.#", "###..###", "#.####.#", ".##..##.", "........", "........"),
        INTERFACE("...##...", ".######.", ".##..##.", "###..###", "###..###", ".##..##.", ".######.", "...##..."),
        SEARCH(".####...", "#....#..", "#....#..", "#....#..", ".####...", "....##..", ".....##.", "......##"),
        CLOSE("#.....#.", ".#...#..", "..#.#...", "...#....", "..#.#...", ".#...#..", "#.....#.", "........"),
        RESET("..#.....", ".##.....", "#######.", ".##....#", "..#....#", ".......#", "..#####.", "........"),
        LOCK("..####..", ".#....#.", ".#....#.", "########", "########", "###..###", "########", "########"),
        DOWN("........", "........", "#.....#.", ".#...#..", "..#.#...", "...#....", "........", "........"),
        RIGHT("..#.....", "...#....", "....#...", ".....#..", "....#...", "...#....", "..#.....", "........");

        final String[] rows;

        Icon(String... rows) { this.rows = rows; }
    }
}
