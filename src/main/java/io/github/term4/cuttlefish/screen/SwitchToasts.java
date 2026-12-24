package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.api.CuttlefishApi;
import io.github.term4.cuttlefish.profile.Profiles;
import net.minecraft.client.Minecraft;
import io.github.term4.cuttlefish.screen.ui.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Says when a game switches the profile, and when leaving it switches back. */
public final class SwitchToasts {

    private static final Object ID = new Object();

    private SwitchToasts() {}

    public static void register() {
        CuttlefishApi.CHANGED.register((before, now) -> {
            if (!Setting.SWITCH_TOASTS.on() || before.profile().equals(now.profile()) || ours(screen())) return;
            boolean switched = now.profile().switchedFor().isPresent();
            if (!switched && before.profile().switchedFor().isEmpty()) return;
            Component name = Texts.base(Profiles.base());
            Component line = switched ? Component.translatable(Texts.key("toast.switched.for"), now.profile().switchedFor().get())
                    : Texts.text("toast.switched.back");
            Toast.show(toasts(), ID, Component.translatable(Texts.key("toast.switched"), name), line);
        });
    }

    public static boolean shown() { return Toast.showing(toasts(), ID); }

    public static ToastManager toasts() {
        //? if >=26.2 {
        return Minecraft.getInstance().gui.toastManager();
        //?} else {
        /*return Minecraft.getInstance().getToastManager();
        *///?}
    }

    // the player's own pick, made on one of these screens
    private static boolean ours(Screen screen) { return screen != null && screen.getClass().getPackageName().startsWith(SwitchToasts.class.getPackageName()); }

    private static Screen screen() {
        //? if >=26.1 {
        return Minecraft.getInstance().gui.screen();
        //?} else {
        /*return Minecraft.getInstance().screen;
        *///?}
    }
}
