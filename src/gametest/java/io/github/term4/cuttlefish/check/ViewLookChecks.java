package io.github.term4.cuttlefish.check;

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

    private static net.minecraft.world.phys.Vec3 camera(Minecraft client) {
        //? if >=26.2 {
        return client.gameRenderer.mainCamera().position();
        //?} else {
        /*return client.gameRenderer.getMainCamera().position();
        *///?}
    }
}
