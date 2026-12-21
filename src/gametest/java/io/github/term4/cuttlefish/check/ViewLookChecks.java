package io.github.term4.cuttlefish.check;

import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.network.chat.Component;
import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

import java.awt.image.BufferedImage;

/** Where the camera sits, and the crosshair. */
public final class ViewLookChecks extends Checks {

    @Override
    protected void run() {
        server("clear @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(10);
        firstPerson();
        thirdPerson();
        crosshair();
        nameTags();
        server("fill -8 100 -8 8 104 8 air");
        toasts();
        loading();
    }

    private void toasts() {
        equal("a modern tutorial toast", true, shown());
        context.runOnClient(client -> Setting.TOASTS.set("1.8"));
        equal("no 1.8 tutorial toast", false, shown());
        context.runOnClient(client -> Setting.TOASTS.set("modern"));
    }

    private boolean shown() {
        context.runOnClient(client -> toasts(client).addToast(new TutorialToast(client.font,
                TutorialToast.Icons.MOUSE, Component.literal("Cuttlefish"), null, false)));
        context.waitTicks(3);
        boolean shown = context.computeOnClient(client -> toasts(client).getToast(TutorialToast.class, Toast.NO_TOKEN) != null);
        context.runOnClient(client -> toasts(client).clear());
        return shown;
    }

    private void loading() {
        context.runOnClient(client -> {
            Setting.LOADING.set("1.8");
            client.reloadResourcePacks();
        });
        context.waitTicks(15);
        if (context.computeOnClient(client -> overlay(client) != null)) {
            BufferedImage shot = shot("view", "loading-1.8");
            int white = 0, red = 0;
            for (int x = 0; x < shot.getWidth(); x++) {
                for (int y = 0; y < shot.getHeight(); y++) {
                    int rgb = shot.getRGB(x, y) & 0xFFFFFF;
                    if (rgb == 0xFFFFFF) white++;
                    else if ((rgb >> 16 & 0xFF) > 180 && (rgb >> 8 & 0xFF) < 120 && (rgb & 0xFF) < 120) red++;
                }
            }
            atLeast("a white 1.8 loading screen", shot.getWidth() * shot.getHeight() / 2, white);
            atLeast("a red 1.8 logo", 200, red);
        } else fail("the reload showed no loading screen");
        context.waitFor(client -> overlay(client) == null);
        context.runOnClient(client -> Setting.LOADING.set("modern"));
    }

    private void firstPerson() {
        near("modern camera at the eyes", 0, behindEyes());
        context.runOnClient(client -> Setting.CAMERA.set("1.8"));
        near("1.8 camera behind the eyes", 0.1, behindEyes());
        context.runOnClient(client -> Setting.CAMERA.set("modern"));
    }

    private double behindEyes() {
        context.waitTicks(2);
        return context.computeOnClient(client -> camera(client).distanceTo(client.player.getEyePosition()));
    }

    // a glass pane wall two blocks behind; modern's camera looks through glass
    private void thirdPerson() {
        server("fill -2 100 -2 2 102 -2 glass");
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        if (behindEyes() < 3.5) fail("modern third person stopped at glass");
        context.runOnClient(client -> Setting.CAMERA.set("1.8"));
        if (behindEyes() > 2.5) fail("1.8 third person went through glass");
        context.runOnClient(client -> Setting.CAMERA.set("modern"));
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        server("fill -2 100 -2 2 102 -2 air");
    }

    private void crosshair() {
        context.waitTicks(5);
        BufferedImage modern = shot("view", "crosshair-modern");
        context.runOnClient(client -> Setting.CROSSHAIR.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 crosshair a pixel lower", 10, changed(modern, shot("view", "crosshair-1.8")));
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        context.waitTicks(5);
        BufferedImage legacy = shot("view", "crosshair-third-1.8");
        context.runOnClient(client -> Setting.CROSSHAIR.set("modern"));
        context.waitTicks(1);
        atLeast("1.8 crosshair in third person", 10, changed(legacy, shot("view", "crosshair-third-modern")));
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }

    private void nameTags() {
        server("summon armor_stand 0.5 100 4.5 {CustomName:'Cuttlefish',CustomNameVisible:1b,Invisible:1b,NoGravity:1b}");
        context.waitTicks(10);
        BufferedImage modern = shot("view", "tag-modern");
        context.runOnClient(client -> Setting.NAME_TAGS.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 name tag", 50, changed(modern, shot("view", "tag-1.8")));
        context.runOnClient(client -> Setting.NAME_TAGS.set("modern"));
        server("kill @e[type=armor_stand]");
    }

    //? if >=26.2 {
    private static net.minecraft.client.gui.components.toasts.ToastManager toasts(Minecraft client) { return client.gui.toastManager(); }

    private static net.minecraft.client.gui.screens.Overlay overlay(Minecraft client) { return client.gui.overlay(); }
    //?} else {
    /*private static net.minecraft.client.gui.components.toasts.ToastManager toasts(Minecraft client) { return client.getToastManager(); }

    private static net.minecraft.client.gui.screens.Overlay overlay(Minecraft client) { return client.getOverlay(); }
    *///?}

    private static net.minecraft.world.phys.Vec3 camera(Minecraft client) {
        //? if >=26.2 {
        return client.gameRenderer.mainCamera().position();
        //?} else {
        /*return client.gameRenderer.getMainCamera().position();
        *///?}
    }
}
