package io.github.term4.cuttlefish.legacy;

import static io.github.term4.cuttlefish.legacy.Body.floor;

/** What the keys mean: walking, starting and ending a sprint, flying. Remembers the last tick. */
public final class Control {

    private static final float RUN = 0.8F;
    /** A sprint runs out after 30 seconds, and starts again if its key is down. */
    private static final int SPRINT_TICKS = 600;

    private boolean wasJumping, wasSneaking, wasRunning;
    private int doubleTap, flyTap, sprintLeft;

    private void sprint(Body b, boolean on) {
        b.sprinting = on;
        sprintLeft = on ? SPRINT_TICKS : 0;
    }

    /** Ages the timers; before {@link #walk}. */
    public void age(Body b) {
        if (!b.sprinting) sprintLeft = 0;
        if (sprintLeft > 0 && --sprintLeft == 0) sprint(b, false);
        if (doubleTap > 0) doubleTap--;
    }

    /** Keys add up; only moving shortens a diagonal. */
    public void walk(Body b, Keys keys, double sneak, double itemUse) {
        float strafe = (keys.left() ? 1 : 0) - (keys.right() ? 1 : 0);
        float forward = (keys.forward() ? 1 : 0) - (keys.back() ? 1 : 0);
        if (keys.sneak()) {
            strafe = (float) (strafe * sneak);
            forward = (float) (forward * sneak);
        }
        if (b.using) {
            strafe *= (float) itemUse;
            forward *= (float) itemUse;
            doubleTap = 0;
        }
        b.strafe = strafe;
        b.forward = forward;
        b.jumping = keys.jump();
        b.sneaking = keys.sneak();
    }

    public void sprint(Body b, Keys keys) {
        boolean running = b.forward >= RUN;
        boolean fed = b.food > 6 || b.mayFly;
        boolean able = running && !b.sprinting && fed && !b.using && !b.blind;
        if (able && b.onGround && !wasSneaking && !wasRunning) {
            if (doubleTap <= 0 && !keys.sprint()) doubleTap = 7;
            else sprint(b, true);
        }
        if (able && !b.sprinting && keys.sprint()) sprint(b, true);
        if (b.sprinting && (!running || b.hitWall || !fed)) sprint(b, false);
        wasRunning = running;
        wasSneaking = keys.sneak();
    }

    public void fly(Body b, Keys keys) {
        if (b.mayFly && !wasJumping && keys.jump()) {
            if (flyTap == 0) {
                flyTap = 7;
            } else {
                b.flying = !b.flying;
                flyTap = 0;
            }
        }
        wasJumping = keys.jump();
        if (b.flying) {
            if (keys.sneak()) b.motionY -= b.flySpeed * 3.0F;
            if (keys.jump()) b.motionY += b.flySpeed * 3.0F;
        }
        if (flyTap > 0) flyTap--;
    }

    /** Pushes a player out of a wall it ended up in, from each corner. */
    public static void unstick(Body b, Terrain world) {
        double reach = Body.WIDTH * 0.35;
        unstick(b, world, b.x - reach, b.z + reach);
        unstick(b, world, b.x - reach, b.z - reach);
        unstick(b, world, b.x + reach, b.z - reach);
        unstick(b, world, b.x + reach, b.z + reach);
    }

    /** One corner of it. */
    public static void unstick(Body b, Terrain world, double atX, double atZ) {
        int x = floor(atX), y = floor(b.box.minY() + 0.5), z = floor(atZ);
        if (open(world, x, y, z)) return;
        double west = atX - x, north = atZ - z;
        double nearest = 9999;
        double pushX = 0, pushZ = 0;
        if (open(world, x - 1, y, z)) {
            nearest = west;
            pushX = -0.1F;
        }
        if (open(world, x + 1, y, z) && 1 - west < nearest) {
            nearest = 1 - west;
            pushX = 0.1F;
        }
        if (open(world, x, y, z - 1) && north < nearest) {
            nearest = north;
            pushX = 0;
            pushZ = -0.1F;
        }
        if (open(world, x, y, z + 1) && 1 - north < nearest) {
            pushX = 0;
            pushZ = 0.1F;
        }
        if (pushX != 0) b.motionX = pushX;
        if (pushZ != 0) b.motionZ = pushZ;
    }

    private static boolean open(Terrain world, int x, int y, int z) { return !world.cube(x, y, z) && !world.cube(x, y + 1, z); }
}
