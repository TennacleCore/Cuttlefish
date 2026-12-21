package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.look.ArmAngle;
import net.minecraft.client.CameraType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

/** Walking bob while sneaking, bow arms, the bare arm's tilt, and dying mobs. */
public final class AnimationLookChecks extends Checks {

    @Override
    protected void run() {
        server("clear @a");
        server("gamemode survival @a");
        server("fill -8 99 -8 8 99 8 stone");
        server("fill -8 100 -8 8 104 8 air");
        home();
        sneakBob();
        bowArm();
        armAngle();
        dying();
        server("clear @a");
        server("kill @e[type=zombie]");
        server("gamemode creative @a");
    }

    private void home() {
        server("tp @a 0.5 100 0.5 0 0");
        context.waitTicks(10);
    }

    private void sneakBob() {
        near("modern sneak walk", 1, Math.signum(sneakWalk()));
        context.runOnClient(client -> Setting.HAND_BOB.set("1.8"));
        near("1.8 sneak walk", 0, sneakWalk());
        context.runOnClient(client -> Setting.HAND_BOB.set("modern"));
    }

    private float sneakWalk() {
        home();
        context.getInput().holdKey(o -> o.keyShift);
        context.waitTicks(5);
        float before = context.computeOnClient(client -> client.player.avatarState().getInterpolatedWalkDistance(1));
        context.getInput().holdKey(o -> o.keyUp);
        context.waitTicks(20);
        context.getInput().releaseKey(o -> o.keyUp);
        context.getInput().releaseKey(o -> o.keyShift);
        return context.computeOnClient(client -> client.player.avatarState().getInterpolatedWalkDistance(1)) - before;
    }

    private void bowArm() {
        home();
        server("item replace entity @a hotbar.0 with bow");
        server("item replace entity @a hotbar.8 with arrow 64");
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
        context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        context.getInput().holdKey(o -> o.keyShift);
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(20);
        BufferedImage modern = shot("anim", "bow-modern");
        context.runOnClient(client -> Setting.BOW_ARM.set("1.8"));
        context.waitTicks(1);
        atLeast("1.8 bow arms while sneaking", 200, changed(modern, shot("anim", "bow-1.8")));
        context.getInput().releaseKey(o -> o.keyUse);
        context.getInput().releaseKey(o -> o.keyShift);
        context.runOnClient(client -> Setting.BOW_ARM.set("modern"));
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        server("clear @a");
        server("kill @e[type=arrow]");
        context.waitTicks(5);
    }

    private void armAngle() {
        server("item replace entity @a hotbar.0 with stone");
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
        context.waitTicks(2);
        near("modern bare arm", 0, bareArm());
        context.runOnClient(client -> Setting.ARM_ANGLE.set("1.8"));
        near("1.8 bare arm with an item in the slot", -Math.PI / 10, bareArm());
        context.runOnClient(client -> Setting.ARM_ANGLE.set("modern"));
        server("clear @a");
    }

    private float bareArm() {
        return context.computeOnClient(client -> {
            ModelPart arm = new ModelPart(List.of(), Map.of());
            ArmAngle.bareArm(true);
            ArmAngle.tilt(arm);
            ArmAngle.bareArm(false);
            return arm.xRot;
        });
    }

    private void dying() {
        context.runOnClient(client -> Setting.DEATH_LIMBS.set("1.8"));
        if (zombieLegs() <= 0) fail("1.8 dying legs still");
        context.runOnClient(client -> Setting.DEATH_LIMBS.set("modern"));
        near("modern dying legs", 0, zombieLegs());

        BufferedImage toppled = dyingShot("topple");
        context.runOnClient(client -> Setting.DEATH_TOPPLE.set("false"));
        atLeast("upright death", 500, changed(toppled, dyingShot("upright")));
        context.runOnClient(client -> Setting.DEATH_TOPPLE.set("true"));
    }

    // a zombie walking at the player, killed mid-stride
    private float zombieLegs() {
        home();
        server("summon zombie 0.5 100 6.5 {Rotation:[180f,0f],Silent:1b}");
        context.waitTicks(30);
        server("kill @e[type=zombie]");
        context.waitTicks(2);
        float speed = context.computeOnClient(client -> {
            for (Entity entity : client.level.entitiesForRendering()) {
                if (entity instanceof Zombie zombie) return zombie.walkAnimation.speed();
            }
            return -1F;
        });
        context.waitTicks(40);
        return speed;
    }

    private BufferedImage dyingShot(String name) {
        home();
        server("summon zombie 0.5 100 3.5 {NoAI:1b,Silent:1b,Rotation:[180f,0f]}");
        context.waitTicks(10);
        server("kill @e[type=zombie]");
        context.waitTicks(12);
        BufferedImage shot = shot("anim", "dying-" + name);
        context.waitTicks(40);
        return shot;
    }
}
