package io.github.term4.cuttlefish.legacy;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;

/** A fishing hook as the 1.8 client flies it between two positions from the server. */
public final class Hook {

    private static final float SIZE = 0.25F;
    private static final double BUOYANCY = 0.03999999910593033;
    private static final int SLICES = 5;
    private static final double REACH = 0.3F;

    /** Adds the boxes of whoever is near. A hook flies on through them, but then no block behind stops it this tick. */
    public interface Others {
        void near(Box area, int ticksFlown, List<Box> out);
    }

    public final Body body = new Body();
    private double sentX, sentY, sentZ;
    private double targetX, targetY, targetZ;
    private int steps, flown;
    private boolean stuck;

    public Hook() {
        body.living = false;
        body.stepHeight = 0;
    }

    public void place(double x, double y, double z) {
        double half = SIZE / 2.0F;
        body.x = x;
        body.y = y;
        body.z = z;
        body.box = new Box(x - half, y, z - half, x + half, y + SIZE, z + half);
    }

    /** A velocity from the server, which every position after it starts over from. */
    public void velocity(double x, double y, double z) {
        body.motionX = sentX = x;
        body.motionY = sentY = y;
        body.motionZ = sentZ = z;
    }

    /** A position from the server, taken over three ticks. */
    public void moveTo(double x, double y, double z) {
        targetX = x;
        targetY = y;
        targetZ = z;
        steps = 3;
        body.motionX = sentX;
        body.motionY = sentY;
        body.motionZ = sentZ;
    }

    public void tick(Terrain world, Others others, DoubleSupplier random) {
        Body b = body;
        Fluids.water(b, world, Fluids.CURRENT);
        if (steps > 0) {
            place(b.x + (targetX - b.x) / steps, b.y + (targetY - b.y) / steps, b.z + (targetZ - b.z) / steps);
            steps--;
            return;
        }
        if (stuck) {
            stuck = false;
            b.motionX *= (float) random.getAsDouble() * 0.2F;
            b.motionY *= (float) random.getAsDouble() * 0.2F;
            b.motionZ *= (float) random.getAsDouble() * 0.2F;
            flown = 0;
        } else {
            flown++;
        }
        double[] from = {b.x, b.y, b.z};
        double[] hit = Sight.hit(world, from, new double[]{b.x + b.motionX, b.y + b.motionY, b.z + b.motionZ});
        if (hit != null && !passes(others, from, hit)) {
            stuck = true;
            return;
        }
        Collision.move(b, world);

        float drag = b.onGround || b.hitWall ? 0.5F : 0.92F;
        double wet = wet(b.box, world);
        b.motionY += BUOYANCY * (wet * 2.0 - 1.0);
        if (wet > 0) {
            drag = (float) (drag * 0.9);
            b.motionY *= 0.8;
        }
        b.motionX *= drag;
        b.motionY *= drag;
        b.motionZ *= drag;
        place(b.x, b.y, b.z);
    }

    private boolean passes(Others others, double[] from, double[] to) {
        List<Box> near = new ArrayList<>();
        others.near(body.box.sweep(body.motionX, body.motionY, body.motionZ).grow(1, 1, 1), flown, near);
        for (Box box : near) if (Sight.meet(box.grow(REACH, REACH, REACH), from, to) != null) return true;
        return false;
    }

    /** How much of it is under water, in fifths. */
    private static double wet(Box box, Terrain world) {
        double wet = 0;
        double height = box.maxY() - box.minY();
        for (int i = 0; i < SLICES; i++) {
            double bottom = box.minY() + height * i / SLICES, top = box.minY() + height * (i + 1) / SLICES;
            if (Fluids.touchesWater(new Box(box.minX(), bottom, box.minZ(), box.maxX(), top, box.maxZ()), world)) wet += 1.0 / SLICES;
        }
        return wet;
    }
}
