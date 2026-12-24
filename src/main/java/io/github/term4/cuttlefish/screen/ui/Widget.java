package io.github.term4.cuttlefish.screen.ui;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

/** A control the new style draws itself. A frame clips it to the scrolled area, clicks included. */
public abstract class Widget extends AbstractWidget {

    int clipTop = Integer.MIN_VALUE, clipBottom = Integer.MAX_VALUE;
    boolean doubled;

    Widget(int width, int height, Component message) { super(0, 0, width, height, message); }

    abstract void draw(Ui ui, boolean hovered);

    void click(double mouseX, double mouseY) {}

    //? if >=26.4 {
    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        Ui ui = new Ui(graphics, graphics.mouseX(), graphics.mouseY());
        draw(ui, active && isMouseOver(ui.mouseX, ui.mouseY));
    }
    //?} else if >=26.1 {
    /*@Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        draw(new Ui(graphics, mouseX, mouseY), active && isMouseOver(mouseX, mouseY));
    }
    *///?} else {
    /*@Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        draw(new Ui(graphics, mouseX, mouseY), active && isMouseOver(mouseX, mouseY));
    }
    *///?}

    @Override
    public void onClick(MouseButtonEvent event, boolean doubled) {
        this.doubled = doubled;
        click(event.x(), event.y());
    }

    @Override
    public boolean isMouseOver(double x, double y) { return y >= clipTop && y < clipBottom && super.isMouseOver(x, y); }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }

    void shown(boolean shown) {
        //? if >=26.4 {
        setVisible(shown);
        //?} else {
        /*visible = shown;
        *///?}
    }

    /** A rounded button: filled with the accent when it is the main action, red text for deleting. */
    public static final class Pill extends Widget {

        public enum Kind { PLAIN, MAIN, DANGER, ON }

        private final Runnable action;
        Kind kind;

        Pill(Component text, Kind kind, Runnable action) {
            super(0, 14, text);
            this.kind = kind;
            this.action = action;
            setWidth(width(text));
        }

        static int width(Component text) { return net.minecraft.client.Minecraft.getInstance().font.width(text) + 12; }

        @Override
        void draw(Ui ui, boolean hovered) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean main = kind == Kind.MAIN;
            int fill = !active ? Theme.well() : main ? Theme.accent() : hovered ? Theme.rowHover() : Theme.row();
            ui.box(x, y, w, h, fill);
            if (kind == Kind.ON) ui.border(x, y, w, h, Theme.accent());
            else if (!main) ui.border(x, y, w, h, Theme.edge());
            int color = !active ? Theme.FAINT : main ? Theme.ON_ACCENT : kind == Kind.DANGER ? Theme.DANGER : kind == Kind.ON ? Theme.TEXT : Theme.MUTED;
            if (hovered && !main && kind != Kind.DANGER) color = Theme.TEXT;
            ui.centered(getMessage(), x + w / 2, y + (h - 8) / 2, color);
        }

        @Override
        void click(double mouseX, double mouseY) { action.run(); }
    }

    /** Just an icon, for close and reset. */
    public static final class IconButton extends Widget {

        private final Ui.Icon icon;
        private final Runnable action;
        int color = Theme.MUTED;

        IconButton(Ui.Icon icon, Component narration, Runnable action) {
            super(14, 14, narration);
            this.icon = icon;
            this.action = action;
        }

        @Override
        void draw(Ui ui, boolean hovered) {
            if (hovered) ui.box(getX(), getY(), getWidth(), getHeight(), Theme.rowHover());
            ui.icon(icon, getX() + 3, getY() + 3, hovered ? Theme.TEXT : color, 1);
        }

        @Override
        void click(double mouseX, double mouseY) { action.run(); }
    }
}
