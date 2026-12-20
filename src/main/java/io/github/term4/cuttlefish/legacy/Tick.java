package io.github.term4.cuttlefish.legacy;

import java.util.function.Function;

/** One whole 1.8 player tick: every section in its order. */
public final class Tick {

    private final Terrain world;
    private final Control control = new Control();

    public Tick(Terrain world) { this.world = world; }

    /** @param walkSpeed the speed attribute, for sprinting or not */
    public void run(Body b, Keys keys, Function<Boolean, Float> walkSpeed) {
        Fluids.water(b, world, Fluids.CURRENT);
        if (Fluids.inLava(b, world)) b.fall *= 0.5F;

        control.age(b);
        control.walk(b, keys, 0.3, 0.2F);
        Control.unstick(b, world);
        control.sprint(b, keys);
        control.fly(b, keys);
        b.walkSpeed = walkSpeed.apply(b.sprinting);

        if (b.jumpDelay > 0) b.jumpDelay--;
        b.motionX = Travel.cut(b.motionX, Travel.CUTOFF);
        b.motionY = Travel.cut(b.motionY, Travel.CUTOFF);
        b.motionZ = Travel.cut(b.motionZ, Travel.CUTOFF);
        if (!b.jumping) {
            b.jumpDelay = 0;
        } else if (b.inWater || Fluids.inLava(b, world)) {
            Fluids.swimUp(b);
        } else if (b.onGround && b.jumpDelay == 0) {
            Travel.jump(b, Travel.JUMP);
            b.jumpDelay = 10;
        }

        b.strafe *= 0.98F;
        b.forward *= 0.98F;
        Travel.travel(b, world);
        b.airSpeed = Travel.airSpeed(b.sprinting);
        if (b.onGround) b.flying = false;
    }
}
