package io.github.term4.cuttlefish.screen;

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

/** One frame's drawing calls, the same on every version. */
final class Paint {

    //? if >=26.1 {
    private final GuiGraphicsExtractor graphics;
    //?} else {
    /*private final GuiGraphics graphics;
    *///?}
    final int mouseX, mouseY;
    private final float delta;

    //? if >=26.1 {
    Paint(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    //?} else {
    /*Paint(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    *///?}
        this.graphics = graphics;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.delta = delta;
    }

    void text(Font font, Component text, int x, int y, int color) {
        //? if >=26.1 {
        graphics.text(font, text, x, y, color);
        //?} else {
        /*graphics.drawString(font, text, x, y, color);
        *///?}
    }

    void fill(int x0, int y0, int x1, int y1, int color) { graphics.fill(x0, y0, x1, y1, color); }

    void outline(int x, int y, int width, int height, int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, y + height - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, y + height - 1, color);
        fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    void widget(AbstractWidget widget) {
        //? if >=26.4 {
        widget.extractRenderState(graphics);
        //?} else if >=26.1 {
        /*widget.extractRenderState(graphics, mouseX, mouseY, delta);
        *///?} else {
        /*widget.render(graphics, mouseX, mouseY, delta);
        *///?}
    }

    void tooltip(Font font, List<FormattedCharSequence> lines) { graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY); }
}
