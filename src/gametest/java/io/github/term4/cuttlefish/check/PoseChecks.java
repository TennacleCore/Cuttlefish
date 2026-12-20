package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;

import java.util.List;
import java.util.Map;

public final class PoseChecks extends Checks {

    @Override
    protected void run() {
        server("gamemode creative @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(10);

        server("fill -4 101 -4 4 101 4 stone");
        context.waitTicks(5);
        equal("modern pose in a gap of one block", Pose.SWIMMING, pose());
        rules("crawl_pose_off");
        equal("crawl_pose_off", Pose.STANDING, pose());
        rules();
        equal("back to crawling", Pose.SWIMMING, pose());

        server("fill -4 101 -4 4 101 4 stone_slab[type=top]");
        context.waitTicks(5);
        equal("modern pose under a slab", Pose.CROUCHING, pose());
        equal("modern sneaking under a slab", true, player(LocalPlayer::isCrouching));
        rules("auto_sneak_off");
        equal("auto_sneak_off", Pose.STANDING, pose());
        equal("auto_sneak_off sneaking", false, player(LocalPlayer::isCrouching));
        rules();
        server("fill -4 101 -4 4 101 4 air");

        swim();
        glide();
        sneak();
    }

    private void sneak() {
        server("fill -8 99 -8 8 99 8 stone");
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(20);
        glides("modern", false, true);
        rules("legacy_sneak_height");
        glides("legacy_sneak_height", false, false);
        for (String option : List.of("modern", "1.7")) {
            context.runOnClient(client -> Setting.SNEAK_CAMERA.set(option));
            glides("legacy_sneak_height under a " + option + " camera", false, true);
        }
        context.runOnClient(client -> {
            Rule.set(Map.of("legacy_sneak_height", Map.of("ease", 0.4)));
            Setting.SNEAK_CAMERA.set("1.8");
        });
        glides("1.7's aim under a 1.8 camera", true, false);
        context.runOnClient(client -> Setting.SNEAK_CAMERA.set("server"));
        glides("1.7's aim", true, true);
        rules();
    }

    /** Whether the aim and the camera are ever between standing and sneaking on the way up. */
    private void glides(String what, boolean aim, boolean camera) {
        context.getInput().holdKey(o -> o.keyShift);
        context.waitTicks(20);
        Eyes low = eyes();
        context.getInput().releaseKey(o -> o.keyShift);
        boolean aimed = false, seen = false;
        for (int i = 0; i < 8; i++) {
            context.waitTick();
            Eyes now = eyes();
            aimed |= between(low.aim(), now.aim());
            seen |= between(low.camera(), now.camera());
        }
        context.waitTicks(20);
        Eyes high = eyes();
        equal(what + ": aim glides", aim, aimed);
        equal(what + ": camera glides", camera, seen);
        equal(what + ": aim and camera meet low", true, Math.abs(low.aim() - low.camera()) < 1e-3);
        equal(what + ": aim and camera meet high", true, Math.abs(high.aim() - high.camera()) < 1e-3 && Math.abs(high.aim() - 1.62) < 1e-3);
    }

    private record Eyes(double aim, double camera) {}

    private static boolean between(double low, double eye) { return eye > low + 1e-3 && eye < 1.62 - 1e-3; }

    // standing still, so only the eyes move
    private Eyes eyes() {
        return context.computeOnClient(client -> new Eyes(client.player.getEyePosition(0.5f).y - client.player.getY(),
                LookChecks.camera(client).position().y - client.player.getY()));
    }

    private void swim() {
        server("fill -6 100 -6 6 104 6 glass");
        server("fill -5 100 -5 5 104 5 water");
        server("tp @a 0.5 101 -4.5 0 0");
        context.waitTicks(5);
        context.getInput().holdKey(o -> o.keyUp);
        context.getInput().holdKey(o -> o.keySprint);
        context.waitTicks(10);
        equal("modern swimming", Pose.SWIMMING, pose());
        rules("swim_pose_off");
        equal("swim_pose_off still swims", true, player(Entity::isSwimming));
        equal("swim_pose_off", Pose.STANDING, pose());
        context.getInput().releaseKey(o -> o.keySprint);
        context.getInput().releaseKey(o -> o.keyUp);
        server("fill -6 100 -6 6 104 6 air");
        rules();
    }

    private void glide() {
        server("gamemode survival @a");
        server("effect give @a resistance infinite 4 true");
        server("item replace entity @a armor.chest with elytra");
        fall();
        equal("modern gliding", true, player(LocalPlayer::isFallFlying));
        equal("modern gliding pose", Pose.FALL_FLYING, pose());
        rules("glide_pose_off");
        equal("glide_pose_off still glides", true, player(LocalPlayer::isFallFlying));
        equal("glide_pose_off", Pose.STANDING, pose());
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(10);
        rules("glide_off");
        fall();
        equal("glide_off", false, player(LocalPlayer::isFallFlying));
        server("tp @a 0.5 100 0.5 0 0");
        server("clear @a");
        server("effect clear @a");
        server("gamemode creative @a");
        context.waitTicks(10);
    }

    private void fall() {
        server("tp @a 0.5 250 0.5 0 0");
        context.waitTicks(8);
        context.getInput().holdKey(o -> o.keyJump);
        context.waitTicks(3);
        context.getInput().releaseKey(o -> o.keyJump);
    }

    private Pose pose() { return player(Entity::getPose); }
}
