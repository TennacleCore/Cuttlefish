package io.github.term4.cuttlefish.legacy;

import static io.github.term4.cuttlefish.legacy.Body.floor;
import static io.github.term4.cuttlefish.legacy.Body.root;

/** Being in water or lava: flat drag, a push of one strength wherever water flows, no depth. */
public final class Fluids {

    public static final double CURRENT = 0.014;
    private static final double SWIM_UP = 0.03999999910593033;
    private static final int[][] SIDES = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    private Fluids() {}

    /** How it moves against the world, which need not be 1.8's way. */
    public interface Mover {
        void move(Body b, Terrain world);
    }

    /** Updates {@code inWater} and lets the current push. */
    public static void water(Body b, Terrain world, double current) {
        Box low = b.box.grow(0, -0.4000000059604645, 0);
        // a low one turns over
        Box box = new Box(low.minX(), Math.min(low.minY(), low.maxY()), low.minZ(),
                low.maxX(), Math.max(low.minY(), low.maxY()), low.maxZ()).shrink(0.001);
        int top = floor(box.maxY() + 1);
        boolean in = false;
        double flowX = 0, flowY = 0, flowZ = 0;
        for (int x = floor(box.minX()); x < floor(box.maxX() + 1); x++) {
            for (int y = floor(box.minY()); y < top; y++) {
                for (int z = floor(box.minZ()); z < floor(box.maxZ() + 1); z++) {
                    int level = world.water(x, y, z);
                    if (level < 0 || top < (double) (y + 1 - missing(level))) continue;
                    in = true;
                    double[] flow = flow(world, x, y, z, level);
                    flowX += flow[0];
                    flowY += flow[1];
                    flowZ += flow[2];
                }
            }
        }
        if (root(flowX * flowX + flowY * flowY + flowZ * flowZ) > 0 && !b.flying) {
            double[] push = unit(flowX, flowY, flowZ);
            b.motionX += push[0] * current;
            b.motionY += push[1] * current;
            b.motionZ += push[2] * current;
        }
        if (in) b.fall = 0;
        b.inWater = in;
    }

    public static boolean inLava(Body b, Terrain world) {
        Box box = b.box.grow(-0.10000000149011612, -0.4000000059604645, -0.10000000149011612);
        for (int x = floor(box.minX()); x < floor(box.maxX() + 1); x++)
            for (int y = floor(box.minY()); y < floor(box.maxY() + 1); y++)
                for (int z = floor(box.minZ()); z < floor(box.maxZ() + 1); z++)
                    if (world.lava(x, y, z)) return true;
        return false;
    }

    /** Deeper levels reach lower, and one that falls fills its block. */
    static boolean touchesWater(Box box, Terrain world) {
        for (int x = floor(box.minX()); x < floor(box.maxX() + 1); x++) {
            for (int y = floor(box.minY()); y < floor(box.maxY() + 1); y++) {
                for (int z = floor(box.minZ()); z < floor(box.maxZ() + 1); z++) {
                    int level = world.water(x, y, z);
                    if (level >= 0 && (level < 8 ? y + 1 - level / 8.0 : y + 1) >= box.minY()) return true;
                }
            }
        }
        return false;
    }

    public static void swimUp(Body b) { b.motionY += SWIM_UP; }

    public static void travelWater(Body b, Terrain world, Mover mover) {
        double y = b.y;
        float drag = 0.8F;
        float speed = 0.02F;
        float strider = Math.min(b.depthStrider, 3.0F);
        if (!b.onGround) strider *= 0.5F;
        if (strider > 0) {
            drag += (0.54600006F - drag) * strider / 3.0F;
            speed += (b.walkSpeed - speed) * strider / 3.0F;
        }
        Travel.push(b, speed);
        mover.move(b, world);
        b.motionX *= drag;
        b.motionY *= 0.800000011920929;
        b.motionZ *= drag;
        b.motionY -= 0.02;
        hopOut(b, world, y);
    }

    public static void travelLava(Body b, Terrain world, Mover mover) {
        double y = b.y;
        Travel.push(b, 0.02F);
        mover.move(b, world);
        b.motionX *= 0.5;
        b.motionY *= 0.5;
        b.motionZ *= 0.5;
        b.motionY -= 0.02;
        hopOut(b, world, y);
    }

    private static void hopOut(Body b, Terrain world, double startY) {
        if (!b.hitWall) return;
        Box ahead = b.box.offset(b.motionX, b.motionY + 0.6000000238418579 - b.y + startY, b.motionZ);
        if (!Collision.walls(world, ahead).isEmpty()) return;
        for (int x = floor(ahead.minX()); x <= floor(ahead.maxX()); x++)
            for (int y = floor(ahead.minY()); y <= floor(ahead.maxY()); y++)
                for (int z = floor(ahead.minZ()); z <= floor(ahead.maxZ()); z++)
                    if (world.water(x, y, z) >= 0 || world.lava(x, y, z)) return;
        b.motionY = 0.30000001192092896;
    }

    private static float missing(int level) { return ((level >= 8 ? 0 : level) + 1) / 9.0F; }

    private static int decay(Terrain world, int x, int y, int z) {
        int level = world.water(x, y, z);
        return level >= 8 ? 0 : level;
    }

    private static double[] flow(Terrain world, int x, int y, int z, int level) {
        int here = level >= 8 ? 0 : level;
        double flowX = 0, flowY = 0, flowZ = 0;
        for (int[] side : SIDES) {
            int there = decay(world, x + side[0], y, z + side[1]);
            int slope = 0;
            if (there >= 0) {
                slope = there - here;
            } else if (!world.blocks(x + side[0], y, z + side[1])) {
                there = decay(world, x + side[0], y - 1, z + side[1]);
                if (there >= 0) slope = there - (here - 8);
            }
            flowX += side[0] * slope;
            flowZ += side[1] * slope;
        }
        if (level >= 8) {
            for (int[] side : SIDES) {
                if (!holds(world, x + side[0], y, z + side[1]) && !holds(world, x + side[0], y + 1, z + side[1])) continue;
                double[] flat = unit(flowX, flowY, flowZ);
                flowX = flat[0];
                flowY = flat[1] - 6.0;
                flowZ = flat[2];
                break;
            }
        }
        return unit(flowX, flowY, flowZ);
    }

    private static boolean holds(Terrain world, int x, int y, int z) {
        return world.water(x, y, z) < 0 && !world.ice(x, y, z) && world.blocks(x, y, z);
    }

    private static double[] unit(double x, double y, double z) {
        double length = root(x * x + y * y + z * z);
        return length < 1.0E-4 ? new double[3] : new double[]{x / length, y / length, z / length};
    }
}
