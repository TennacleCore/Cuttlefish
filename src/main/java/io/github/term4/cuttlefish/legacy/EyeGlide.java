package io.github.term4.cuttlefish.legacy;

/** An eye on its way to a height: down in one tick, up by a share of what is left. Drawn between ticks. */
public final class EyeGlide {

    private float before = Float.NaN;
    private float now = Float.NaN;

    public void tick(float target, double ease) {
        boolean snaps = ease <= 0 || Float.isNaN(now);
        before = snaps ? target : now;
        now = snaps || target <= now ? target : (float) (target - (target - now) * Math.min(ease, 1));
    }

    public float before() { return before; }

    public float now() { return now; }

    public float at(float partial) { return before + (now - before) * partial; }
}
