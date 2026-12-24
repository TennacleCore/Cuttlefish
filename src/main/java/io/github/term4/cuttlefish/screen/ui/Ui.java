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

    /** Corners cut two pixels deep, so translucent colors never overlap. */
    void box(int x, int y, int w, int h, int color) {
        if (w < 4 || h < 4) {
            fill(x, y, x + w, y + h, color);
            return;
        }
        fill(x + 2, y, x + w - 2, y + 1, color);
        fill(x + 1, y + 1, x + w - 1, y + 2, color);
        fill(x, y + 2, x + w, y + h - 2, color);
        fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    void border(int x, int y, int w, int h, int color) {
        fill(x + 2, y, x + w - 2, y + 1, color);
        fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        fill(x, y + 2, x + 1, y + h - 2, color);
        fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        fill(x + 1, y + 1, x + 2, y + 2, color);
        fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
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
        DOWN("........", "........", "#.....#.", ".#...#..", "..#.#...", "...#....", "........", "........");

        final String[] rows;

        Icon(String... rows) { this.rows = rows; }
    }
}
