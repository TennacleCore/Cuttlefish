package io.github.term4.cuttlefish.legacy;

import java.util.Set;

/** A position from the server: each axis that is not relative stops dead. */
public final class Teleport {

    private Teleport() {}

    /** @param to x y z, then yaw if it turns the player; {@code relative} names the parts added to what the player has */
    public static void apply(Body b, double[] to, Set<String> relative) {
        double x = to[0], y = to[1], z = to[2];
        if (relative.contains("X")) x += b.x;
        else b.motionX = 0;
        if (relative.contains("Y")) y += b.y;
        else b.motionY = 0;
        if (relative.contains("Z")) z += b.z;
        else b.motionZ = 0;
        if (to.length > 3) b.yaw = (float) to[3] + (relative.contains("Y_ROT") ? b.yaw : 0);
        b.yaw %= 360.0F;
        b.place(x, y, z);
    }
}
