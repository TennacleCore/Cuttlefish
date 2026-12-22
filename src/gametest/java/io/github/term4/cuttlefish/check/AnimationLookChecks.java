package io.github.term4.cuttlefish.check;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.joml.Vector3f;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.geom.ModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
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
        cape();
        ownSneak();
        blockingArm();
        server("clear @a");
        server("kill @e[type=zombie]");
        server("gamemode creative @a");
    }

    // 1.8 LayerCape: 2 pixels behind the model, tilted 6 (+25 sneaking), dropped 2 along the tilt when sneaking
    private void cape() {
        context.runOnClient(client -> Setting.CAPE.set("1.8"));
        capeAt("1.8 standing", false, 6, 0, 0, 2);
        double tilt = Math.toRadians(31);
        capeAt("1.8 sneaking", true, 31, 0, 2 * Math.cos(tilt), 2 + 2 * Math.sin(tilt));
        context.runOnClient(client -> Setting.CAPE.set("modern"));
    }

    private void capeAt(String what, boolean crouching, double degrees, double x, double y, double z) {
        float[] got = context.computeOnClient(client -> {
            PlayerCapeModel model = new PlayerCapeModel(client.getEntityModels().bakeLayer(ModelLayers.PLAYER_CAPE));
            AvatarRenderState state = new AvatarRenderState();
            state.isCrouching = crouching;
            model.setupAnim(state);
            PoseStack pose = new PoseStack();
            ModelPart body = model.root().getChild("body");
            body.translateAndRotate(pose);
            body.getChild("cape").translateAndRotate(pose);
            Vector3f top = pose.last().pose().transformPosition(new Vector3f()).mul(16);
            Vector3f down = pose.last().pose().transformDirection(new Vector3f(0, 1, 0));
            return new float[] {top.x, top.y, top.z, down.y, down.z};
        });
        double tilt = Math.toRadians(degrees);
        near(what + " top x", x, got[0]);
        near(what + " top y", y, got[1]);
        near(what + " top z", z, got[2]);
        near(what + " hangs down", Math.cos(tilt), got[3]);
        near(what + " hangs back", Math.sin(tilt), got[4]);
    }

    private void ownSneak() {
        near("modern own sneak", -0.125, ownSneakOffset(true));
        near("modern other's sneak", -0.125, ownSneakOffset(false));
        context.runOnClient(client -> Setting.OWN_SNEAK.set("1.8"));
        near("1.8 own sneak", 0, ownSneakOffset(true));
        near("1.8 other's sneak", -0.125, ownSneakOffset(false));
        context.runOnClient(client -> Setting.OWN_SNEAK.set("modern"));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private double ownSneakOffset(boolean own) {
        return context.computeOnClient(client -> {
            AvatarRenderState state = new AvatarRenderState();
            state.isCrouching = true;
            state.scale = 1;
            state.id = own ? client.player.getId() : client.player.getId() + 1000;
            AvatarRenderer renderer = (AvatarRenderer) client.getEntityRenderDispatcher().getRenderer(client.player);
            return renderer.getRenderOffset(state).y;
        });
    }

    // 1.8 ModelBiped: x halved minus 0.94, y -30 degrees, whatever the head does
    private void blockingArm() {
        atLeast("modern blocking arm follows the head", 1, Math.round(Math.abs(blockingArm(40, 20)[0] - blockingArm(-40, -20)[0]) * 100));
        context.runOnClient(client -> Setting.HELD_ITEM.set("1.8"));
        for (int[] look : new int[][] {{40, 20}, {-40, -20}, {0, 0}}) {
            float[] arm = blockingArm(look[0], look[1]);
            near("1.8 blocking arm x, head " + look[0], -0.9424779F, arm[0]);
            near("1.8 blocking arm y, head " + look[1], -0.5235988F, arm[1]);
        }
        context.runOnClient(client -> Setting.HELD_ITEM.set("modern"));
    }

    private float[] blockingArm(float pitch, float yaw) {
        return context.computeOnClient(client -> {
            PlayerModel model = new PlayerModel(client.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
            AvatarRenderState state = new AvatarRenderState();
            state.rightArmPose = HumanoidModel.ArmPose.BLOCK;
            state.xRot = pitch;
            state.yRot = yaw;
            model.setupAnim(state);
            return new float[] {model.rightArm.xRot, model.rightArm.yRot};
        });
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
