package io.github.term4.cuttlefish.look;

import net.minecraft.util.Mth;

/** 1.8's body turning, for a body that has turned to {@code body} and wants {@code target}. */
public final class BodyTurn {

    private BodyTurn() {}

    public static float step(float body, float target, float yaw) {
        body += Mth.wrapDegrees(target - body) * 0.3F;
        float off = Mth.wrapDegrees(yaw - body);
        if (off < -75.0F) off = -75.0F;
        if (off >= 75.0F) off = 75.0F;
        body = yaw - off;
        if (off * off > 2500.0F) body += off * 0.2F;
        return body;
    }

    /** Modern turns a body walking backward to face the head; 1.8 keeps it on the walk. */
    public static float target(float given, double xd, double zd) {
        if ((float) (xd * xd + zd * zd) <= 0.0025000002F) return given;
        float walk = (float) Mth.atan2(zd, xd) * (180.0F / (float) Math.PI) - 90.0F;
        return given == walk - 180.0F ? walk : given;
    }
}
