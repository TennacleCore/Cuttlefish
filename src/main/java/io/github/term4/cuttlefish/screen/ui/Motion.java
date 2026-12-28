package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;

/** A value eased toward its target by the frame clock; it jumps under Reduce Motion. */
final class Motion {

    private double value = Double.NaN;
    private long last;

    double to(double target) { return to(target, 18); }

    double to(double target, double rate) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1e9);
        last = now;
        // unseen for a while: a stale spot, not one to glide from
        if (Double.isNaN(value) || !on() || dt >= 0.1) return value = target;
        value += (target - value) * (1 - Math.exp(-dt * rate));
        if (Math.abs(target - value) < 0.01) value = target;
        return value;
    }

    /** Starts from {@code value}, now. */
    void at(double value) {
        this.value = value;
        last = System.nanoTime();
    }

    /** Starts over from wherever the next target is. */
    void forget() { value = Double.NaN; }

    static boolean on() { return !Setting.REDUCE_MOTION.on(); }

    /** 0 at {@code start}, eased out to 1 once {@code ms} have passed. */
    static double since(long start, double ms) {
        if (!on()) return 1;
        double t = Math.clamp((System.nanoTime() - start) / 1e6 / ms, 0.0, 1.0);
        return 1 - Math.pow(1 - t, 3);
    }
}
