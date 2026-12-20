package io.github.term4.cuttlefish.legacy;

import io.github.term4.cuttlefish.legacy.Terrain.Kind;

import java.util.ArrayList;
import java.util.List;

import static io.github.term4.cuttlefish.legacy.Body.floor;

/** Moving against the world: down first, then X, then Z, whichever is larger. */
public final class Collision {

    /** A shallower drop does not stop a sneaking player. */
    public static final double EDGE_DROP = 1.0;
    private static final double EDGE_STEP = 0.05;

    private Collision() {}

    /** Moves by its motion, then applies what it landed on and went through. */
    public static void move(Body b, Terrain world) {
        double x = b.motionX, y = b.motionY, z = b.motionZ;
        if (b.inWeb) {
            b.inWeb = false;
            x *= 0.25;
            y *= 0.05000000074505806;
            z *= 0.25;
            b.motionX = b.motionY = b.motionZ = 0;
        }
        boolean atEdge = b.onGround && b.sneaking;
        if (atEdge) {
            double[] kept = holdEdge(b.box, world, x, z, EDGE_DROP);
            x = kept[0];
            z = kept[1];
        }

        Step step = collide(b.box, world, x, y, z, b.onGround, b.stepHeight);
        b.follow(step.box);
        b.hitWall = x != step.x || z != step.z;
        b.hitFloorOrCeiling = y != step.y;
        b.onGround = b.hitFloorOrCeiling && y < 0;

        // stepping into water counts at once, so its current pushes a second time this tick
        if (b.living && !b.inWater) Fluids.water(b, world, Fluids.CURRENT);
        if (b.onGround) b.fall = 0;
        else if (step.y < 0) b.fall = (float) (b.fall - step.y);

        if (x != step.x) b.motionX = 0;
        if (z != step.z) b.motionZ = 0;
        Kind floor = floorKind(b, world);
        if (y != step.y) land(b, floor);
        if (!b.flying && !atEdge && b.onGround) walkOn(b, floor);
        soulSand(b, world);
        web(b, world);
    }

    /** What it stands on, looked for 0.2 under its feet. */
    public static Kind floorKind(Body b, Terrain world) {
        int x = floor(b.x), y = floor(b.y - 0.20000000298023224), z = floor(b.z);
        Kind floor = world.kind(x, y, z);
        return floor == Kind.AIR && world.kind(x, y - 1, z) == Kind.TALL ? Kind.TALL : floor;
    }

    public static void land(Body b, Kind floor) {
        if (floor != Kind.SLIME || b.sneaking) b.motionY = 0;
        else if (b.motionY < 0) b.motionY = -b.motionY;
    }

    public static void walkOn(Body b, Kind floor) {
        if (floor != Kind.SLIME || b.sneaking || Math.abs(b.motionY) >= 0.1) return;
        double drag = 0.4 + Math.abs(b.motionY) * 0.2;
        b.motionX *= drag;
        b.motionZ *= drag;
    }

    /** One {@code box} moved as far as it goes: what it moved by on each axis, and where it ended. */
    public record Step(double x, double y, double z, Box box) {

        double reach() { return x * x + z * z; }
    }

    public static Step collide(Box from, Terrain world, double x, double y, double z, boolean onGround, float stepHeight) {
        Step flat = slide(walls(world, from.sweep(x, y, z)), from, from, x, y, z);
        boolean landed = onGround || y != flat.y && y < 0;
        if (stepHeight <= 0 || !landed || x == flat.x && z == flat.z) return flat;

        List<Box> walls = walls(world, from.sweep(x, stepHeight, z));
        Step wide = slide(walls, from.sweep(x, 0, z), from, x, stepHeight, z);
        Step tall = slide(walls, from, from, x, stepHeight, z);
        Step up = wide.reach() > tall.reach() ? wide : tall;
        double down = Box.clipY(walls, up.box, -up.y);
        return flat.reach() >= up.reach() ? flat : new Step(up.x, down, up.z, up.box.offset(0, down, 0));
    }

    private static Step slide(List<Box> walls, Box under, Box box, double x, double y, double z) {
        y = Box.clipY(walls, under, y);
        box = box.offset(0, y, 0);
        x = Box.clipX(walls, box, x);
        box = box.offset(x, 0, 0);
        z = Box.clipZ(walls, box, z);
        return new Step(x, y, z, box.offset(0, 0, z));
    }

    /** Shortens a sneaking player's step until there is ground under it. */
    public static double[] holdEdge(Box box, Terrain world, double x, double z, double drop) {
        while (x != 0 && walls(world, box.offset(x, -drop, 0)).isEmpty()) x = back(x);
        while (z != 0 && walls(world, box.offset(0, -drop, z)).isEmpty()) z = back(z);
        while (x != 0 && z != 0 && walls(world, box.offset(x, -drop, z)).isEmpty()) {
            x = back(x);
            z = back(z);
        }
        return new double[]{x, z};
    }

    private static double back(double by) {
        if (by < EDGE_STEP && by >= -EDGE_STEP) return 0;
        return by > 0 ? by - EDGE_STEP : by + EDGE_STEP;
    }

    public static List<Box> walls(Terrain world, Box area) {
        List<Box> walls = new ArrayList<>();
        for (int x = floor(area.minX()); x < floor(area.maxX() + 1); x++)
            for (int z = floor(area.minZ()); z < floor(area.maxZ() + 1); z++)
                // a fence reaches up from the block below
                for (int y = floor(area.minY()) - 1; y < floor(area.maxY() + 1); y++)
                    world.boxes(x, y, z, area, walls);
        world.entities(area, walls);
        return walls;
    }

    /** Slows once for every block of it, not once for all. */
    public static void soulSand(Body b, Terrain world) {
        for (int n = touching(b, world, Kind.SOUL_SAND); n > 0; n--) {
            b.motionX *= 0.4;
            b.motionZ *= 0.4;
        }
    }

    public static boolean inWeb(Body b, Terrain world) { return touching(b, world, Kind.WEB) > 0; }

    private static void web(Body b, Terrain world) {
        if (!inWeb(b, world)) return;
        b.inWeb = true;
        b.fall = 0;
    }

    private static int touching(Body b, Terrain world, Kind kind) {
        Box in = b.box.shrink(0.001);
        int blocks = 0;
        for (int x = floor(in.minX()); x <= floor(in.maxX()); x++)
            for (int y = floor(in.minY()); y <= floor(in.maxY()); y++)
                for (int z = floor(in.minZ()); z <= floor(in.maxZ()); z++)
                    if (world.kind(x, y, z) == kind) blocks++;
        return blocks;
    }
}
