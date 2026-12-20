package io.github.term4.cuttlefish.legacy;

/** A player between two steps of a tick. */
public final class Body {

    public static final float WIDTH = 0.6F;
    public static final float HEIGHT = 1.8F;

    public double x, y, z;
    public double motionX, motionY, motionZ;
    /** The authority on where it is: the position is read off it after a move. */
    public Box box;
    public float yaw;

    public boolean onGround, hitWall, hitFloorOrCeiling, inWater, inWeb;
    public float fall;

    public boolean sprinting, sneaking, jumping, using;
    public boolean flying, mayFly;
    /** Sideways and forward keys, after sneaking and item use slowed them. */
    public float strafe, forward;

    public float walkSpeed = 0.1F;
    public float flySpeed = 0.05F;
    /** 1.8 sets it at the end of a tick, so it lags the sprint by one. */
    public float airSpeed = 0.02F;
    public boolean living = true;
    public float stepHeight = 0.6F;
    /** Levels of Jump Boost. */
    public int jumpBoost;
    /** Levels; a newer server may send a fraction. */
    public float depthStrider;
    public int food = 20;
    public boolean blind;

    public int jumpDelay;

    public void place(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        double half = WIDTH / 2.0F;
        box = new Box(x - half, y, z - half, x + half, y + HEIGHT, z + half);
    }

    void follow(Box box) {
        this.box = box;
        x = (box.minX() + box.maxX()) / 2.0;
        y = box.minY();
        z = (box.minZ() + box.maxZ()) / 2.0;
    }

    static int floor(double value) { return (int) Math.floor(value); }

    /** 1.8 takes square roots down to a float. */
    static float root(double value) { return (float) Math.sqrt(value); }
}
