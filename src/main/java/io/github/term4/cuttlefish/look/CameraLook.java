package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

/** 1.8 sat the first-person camera 0.1 behind the eyes and stopped the third-person one on any block outline. */
public final class CameraLook {

    private CameraLook() {}

    public static boolean legacy() { return !Setting.CAMERA.value().equals("modern"); }

    public static float zoom(Level level, Entity entity, Vec3 eye, Vector3fc forwards, float distance) {
        Vec3 back = new Vec3(forwards.x(), forwards.y(), forwards.z()).scale(-distance);
        float zoom = distance;
        for (int i = 0; i < 8; i++) {
            double x = ((i & 1) * 2 - 1) * 0.1;
            double y = ((i >> 1 & 1) * 2 - 1) * 0.1;
            double z = ((i >> 2 & 1) * 2 - 1) * 0.1;
            // 1.8's ray end takes the z jitter on x as well
            Vec3 to = eye.add(back).add(x + z, y, z);
            HitResult hit = level.clip(new ClipContext(eye.add(x, y, z), to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity));
            if (hit.getType() != HitResult.Type.MISS) zoom = Math.min(zoom, (float) hit.getLocation().distanceTo(eye));
        }
        return zoom;
    }
}
