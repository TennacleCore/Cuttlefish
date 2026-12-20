package io.github.term4.cuttlefish.legacy;

import java.util.List;

/** The world as a 1.8 player needs it. */
public interface Terrain {

    /** Adds the boxes at this block that touch the area. */
    void boxes(int x, int y, int z, Box area, List<Box> out);

    /** Adds what you aim at in this block, measured from its corner. */
    void outline(int x, int y, int z, List<Box> out);

    /** Adds the boxes of solid entities, such as boats, that touch the area. */
    default void entities(Box area, List<Box> out) {}

    /** Chunk coordinates. */
    default boolean loaded(int x, int z) { return true; }

    Kind kind(int x, int y, int z);

    float slipperiness(int x, int y, int z);

    /** 0 is a source, 1 to 7 thinner with each, 8 and up falling; -1 without water. */
    int water(int x, int y, int z);

    boolean lava(int x, int y, int z);

    /** A whole opaque block, the kind a player is pushed out of. */
    boolean cube(int x, int y, int z);

    /** Stops water from flowing in. */
    boolean blocks(int x, int y, int z);

    boolean ice(int x, int y, int z);

    enum Kind {
        AIR, PLAIN,
        LADDER, VINE,
        SOUL_SAND, SLIME, WEB,
        /** Taller than its block: a fence, a wall or a gate. */
        TALL;

        public boolean climbable() { return this == LADDER || this == VINE; }
    }
}
