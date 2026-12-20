package io.github.term4.cuttlefish.check;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;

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
