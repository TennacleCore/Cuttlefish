package io.github.term4.cuttlefish.link;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The last motion the native handler got, as another mod hooking it would see it. */
public final class HandlerSaw {

    public static volatile @Nullable Vec3 motion;

    private HandlerSaw() {}
}
