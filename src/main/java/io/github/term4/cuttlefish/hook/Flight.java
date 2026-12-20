package io.github.term4.cuttlefish.hook;

import net.minecraft.world.phys.Vec3;

/** On every fishing hook. */
public interface Flight {

    /** A position from the server; false if the hook flies as newer versions do. */
    boolean cuttlefish$moveTo(Vec3 position);
}
