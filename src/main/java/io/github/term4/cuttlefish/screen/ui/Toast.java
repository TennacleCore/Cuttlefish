package io.github.term4.cuttlefish.screen.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=26.2 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
*///?}

/** Drawn as vanilla's own notifications are, with the Cuttlefish logo where theirs show an item. */
public final class Toast implements net.minecraft.client.gui.components.toasts.Toast {

    private static final long SHOWN = 5000L;
    private static final int WIDTH = 160, HEIGHT = 32, TITLE = 0xFFFFFF00, LINE = 0xFFFFFFFF;
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("toast/advancement");
    //? if >=26.4 {
    private static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;
    //?} else {
    /*private static final RenderPipeline TEXTURED = RenderPipelines.GUI_TEXTURED;
    *///?}

    private final Object token;
    private Component title, line;
    private boolean changed = true;
    private long since;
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
        visibility = time - since < shown ? Visibility.SHOW : Visibility.HIDE;
    }

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long time) {
    //?} else {
    /*@Override
    public void render(GuiGraphics graphics, Font font, long time) {
    *///?}
        graphics.blitSprite(TEXTURED, BACKGROUND, 0, 0, WIDTH, HEIGHT);
        Ui ui = new Ui(graphics, -1, -1);
        ui.icon(Ui.Icon.LOGO, 8, 8, Theme.accent(), 2);
        ui.text(ui.fit(title, WIDTH - 38), 30, 7, TITLE);
        ui.text(ui.fit(line, WIDTH - 38), 30, 18, LINE);
    }

}
