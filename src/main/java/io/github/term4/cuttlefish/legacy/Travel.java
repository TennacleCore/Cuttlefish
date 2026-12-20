package io.github.term4.cuttlefish.legacy;

import static io.github.term4.cuttlefish.legacy.Body.floor;
import static io.github.term4.cuttlefish.legacy.Body.root;

/** From keys to motion: jumping, walking, ladders, flying. */
public final class Travel {

    /** Less than this left on an axis is dropped. */
    public static final double CUTOFF = 0.005;
    public static final float JUMP = 0.42F;
    private static final double CLIMB_SPEED = 0.15F;

    private Travel() {}

    public static float airSpeed(boolean sprinting) { return (float) (0.02F + (sprinting ? 0.02F * 0.3 : 0)); }

    public static float groundSpeed(float walkSpeed, float grip) { return walkSpeed * (0.16277136F / (grip * grip * grip)); }

    public static double cut(double motion, double below) { return Math.abs(motion) < below ? 0 : motion; }

    public static void jump(Body b, float up) {
        b.motionY = up;
        if (b.jumpBoost > 0) b.motionY += b.jumpBoost * 0.1F;
        if (b.sprinting) {
            float yaw = b.yaw * 0.017453292F;
            b.motionX -= Sine.sin(yaw) * 0.2F;
            b.motionZ += Sine.cos(yaw) * 0.2F;
        }
    }

    /** Adds the keys' push, turned to where it looks. */
    public static void push(Body b, float speed) {
        float strafe = b.strafe, forward = b.forward;
        float length = strafe * strafe + forward * forward;
        if (length < 1.0E-4F) return;
        length = speed / Math.max(root(length), 1.0F);
        strafe *= length;
        forward *= length;
        float yaw = b.yaw * (float) Math.PI / 180.0F;
        float sin = Sine.sin(yaw), cos = Sine.cos(yaw);
        b.motionX += strafe * cos - forward * sin;
        b.motionZ += forward * cos + strafe * sin;
    }

    public static void travel(Body b, Terrain world) {
        if (b.flying) {
            double up = b.motionY;
            float air = b.airSpeed;
            b.airSpeed = b.flySpeed * (b.sprinting ? 2 : 1);
            walk(b, world);
            b.airSpeed = air;
            b.motionY = up * 0.6;
        } else if (b.inWater) {
            Fluids.travelWater(b, world, Collision::move);
        } else if (Fluids.inLava(b, world)) {
            Fluids.travelLava(b, world, Collision::move);
        } else {
            walk(b, world);
        }
    }

    private static void walk(Body b, Terrain world) {
        float grip = b.onGround ? slipperiness(b, world) * 0.91F : 0.91F;
        push(b, b.onGround ? groundSpeed(b.walkSpeed, grip) : b.airSpeed);
        if (onLadder(b, world)) climb(b);
        Collision.move(b, world);
        if (b.hitWall && onLadder(b, world)) b.motionY = 0.2;

        if (world.loaded(floor(b.x) >> 4, floor(b.z) >> 4)) b.motionY -= 0.08;
        else b.motionY = b.y > 0 ? -0.1 : 0;
        b.motionY *= 0.9800000190734863;
        b.motionX *= grip;
        b.motionZ *= grip;
    }

    /** Of the block a whole block under its feet. */
    public static float slipperiness(Body b, Terrain world) { return world.slipperiness(floor(b.x), floor(b.y) - 1, floor(b.z)); }

    public static boolean onLadder(Body b, Terrain world) { return world.kind(floor(b.x), floor(b.y), floor(b.z)).climbable(); }

    public static void climb(Body b) {
        b.motionX = Math.clamp(b.motionX, -CLIMB_SPEED, CLIMB_SPEED);
        b.motionZ = Math.clamp(b.motionZ, -CLIMB_SPEED, CLIMB_SPEED);
        b.fall = 0;
        if (b.motionY < -0.15) b.motionY = -0.15;
        if (b.sneaking && b.motionY < 0) b.motionY = 0;
    }
}
