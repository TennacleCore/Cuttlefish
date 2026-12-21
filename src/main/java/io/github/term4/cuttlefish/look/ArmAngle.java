package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;

/** 1.8 drew the bare first-person arm with the third-person model, which tilts an arm whose slot holds an item. */
public final class ArmAngle {

    private static boolean bareArm;

    private ArmAngle() {}

    public static void bareArm(boolean drawing) { bareArm = drawing; }

    // the slot already holds the new item while the empty hand is still on screen
    public static void tilt(ModelPart arm) {
        if (!bareArm || Setting.ARM_ANGLE.value().equals("modern")) return;
        var player = Minecraft.getInstance().player;
        if (player != null && !player.getMainHandItem().isEmpty()) arm.xRot = (float) (-Math.PI / 10);
    }
}
