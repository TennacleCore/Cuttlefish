package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.platform.Lighting;
import io.github.term4.cuttlefish.Setting;
import org.jspecify.annotations.Nullable;

/** 1.8 lit inventory blocks from other angles, and lit the nether like the overworld. */
public final class Shading {

    private static @Nullable Boolean applied;

    private Shading() {}

    public static boolean legacy() { return !Setting.SHADING.value().equals("modern"); }

    /** True when the inventory's block light changed, so drawn items are stale. */
    public static boolean refresh(Lighting lighting) {
        boolean legacy = legacy();
        if (applied != null && applied == legacy) return false;
        applied = legacy;
        ((Lights) lighting).cuttlefish$items3d(legacy);
        return true;
    }

    public interface Lights {
        void cuttlefish$items3d(boolean legacy);
    }
}
