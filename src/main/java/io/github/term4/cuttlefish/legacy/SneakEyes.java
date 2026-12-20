package io.github.term4.cuttlefish.legacy;

import org.jspecify.annotations.Nullable;

/** The player's two eyes: the one that aims is the server's to set, the one that sees the player's. */
public interface SneakEyes {

    /** {@code null}: the game's own. */
    @Nullable EyeGlide cuttlefish$aim();

    /** {@code null}: the game's own. */
    @Nullable EyeGlide cuttlefish$camera();
}
