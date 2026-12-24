package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Cuttlefish;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

/** A toast that says it is Cuttlefish's: the logo, the name over the title, and a bar for the time left. */
public final class Toast implements net.minecraft.client.gui.components.toasts.Toast {

    private static final long SHOWN = 5000L;
    private static final int WIDTH = 160, HEIGHT = 36;

    private final Object token;
    private Component title, line;
    private boolean changed = true;
    private long since, left;
    private Visibility visibility = Visibility.SHOW;

    private Toast(Object token, Component title, Component line) {
        this.token = token;
        this.title = title;
        this.line = line;
    }

    /** Replaces the words of one already showing under the same token, and restarts its time. */
    public static void show(ToastManager toasts, Object token, Component title, Component line) {
        Toast shown = toasts.getToast(Toast.class, token);
        if (shown == null) toasts.addToast(new Toast(token, title, line));
        else {
            shown.title = title;
            shown.line = line;
            shown.changed = true;
        }
    }

    public static boolean showing(ToastManager toasts, Object token) { return toasts.getToast(Toast.class, token) != null; }

    @Override
    public Object getToken() { return token; }

    @Override
    public int width() { return WIDTH; }

    @Override
    public int height() { return HEIGHT; }

    @Override
    public Visibility getWantedVisibility() { return visibility; }

    @Override
    public void update(ToastManager toasts, long time) {
        if (changed) {
            since = time;
            changed = false;
        }
        long shown = (long) (SHOWN * toasts.getNotificationDisplayTimeMultiplier());
        left = Math.max(0, shown - (time - since));
        visibility = time - since < shown ? Visibility.SHOW : Visibility.HIDE;
        if (shown > 0) left = left * 1000 / shown;
    }

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long time) {
    //?} else {
    /*@Override
    public void render(GuiGraphics graphics, Font font, long time) {
    *///?}
        Ui ui = new Ui(graphics, -1, -1);
        ui.box(0, 0, WIDTH, HEIGHT, 0xF2111419);
        ui.border(0, 0, WIDTH, HEIGHT, Theme.LINE);
        ui.box(5, 6, 20, 20, Theme.tint());
        ui.icon(Ui.Icon.LOGO, 7, 8, Theme.accent(), 2);
        ui.text(Frame.caption(Component.literal(Cuttlefish.NAME)), 31, 4, Theme.accent());
        ui.text(ui.fit(title, WIDTH - 36), 31, 14, Theme.TEXT);
        ui.text(ui.fit(line, WIDTH - 36), 31, 24, Theme.MUTED);
        int bar = Mth.floor((WIDTH - 4) * left / 1000.0);
        ui.fill(2, HEIGHT - 2, 2 + bar, HEIGHT - 1, Theme.accent());
    }

}
