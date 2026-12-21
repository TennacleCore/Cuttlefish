package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.Minecraft;
import org.joml.Vector4f;

/** 1.7 and 1.8 always lay a dark blue disc at the horizon's height, under everything the world draws. */
public final class Sky {

    private static final Vector4f VOID = new Vector4f(0, 0, 0, 1);
    private static double depth;
    private static boolean below;
    /** While the dark disc is drawn again as the blue one. */
    public static boolean blue;

    private Sky() {}

    public static boolean legacy() { return Setting.SKY.value().equals("1.8"); }

    /** 1.8 draws no sky under 4 chunks, only the fog's color. */
    public static boolean hidden() { return legacy() && Minecraft.getInstance().options.renderDistance().get() < 4; }

    /** {@code depth}: the eye's height over the horizon. {@code below}: vanilla would draw its dark disc. */
    public static void extract(double depth, boolean below, float red, float green, float blue) {
        Sky.depth = depth;
        Sky.below = below;
        VOID.set(red * 0.2F + 0.04F, green * 0.2F + 0.04F, blue * 0.6F + 0.1F, 1);
    }

    public static boolean below() { return below; }

    /** Where the disc, built 16 under the eye, has to move to sit at the horizon. */
    public static float lift() { return (float) (16 - depth); }

    public static Vector4f color() { return new Vector4f(VOID); }
}
