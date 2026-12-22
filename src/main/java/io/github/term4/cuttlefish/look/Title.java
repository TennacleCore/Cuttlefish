package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** 1.8's title screen: a nodding, blurred panorama washed white at the top and dark at the bottom. */
public final class Title {

    /** The splash's center, from the middle of the screen; modern's is 123, 69. */
    public static final float SPLASH_X = 90, SPLASH_Y = 70;
    public static final int TOP_WASH = 0x80FFFFFF, BOTTOM_WASH = 0x80000000;

    private static float lastSpin = Float.NaN;
    private static double ticks;

    private Title() {}

    private static CubeMap old;

    /** With the game's own, while textures load; registered late, its picture isn't there yet. */
    public static void registerTextures(TextureManager textures) {
        if (old == null) old = new CubeMap(Identifier.fromNamespaceAndPath("cuttlefish", "textures/gui/title/background/panorama"));
        old.registerTextures(textures);
    }

    /** 1.8's pictures in place of {@code cube}'s when the player wants them. */
    public static CubeMap panorama(CubeMap cube) {
        return old != null && Setting.PANORAMA.value().equals("1.8") ? old : cube;
    }

    public static boolean legacy() { return !Setting.TITLE.value().equals("modern"); }

    /** {@code spin} wraps every 360 degrees, a tenth of one a tick; the nod's period doesn't divide that. */
    public static float pitch(float spin) {
        if (!Float.isNaN(lastSpin)) ticks += Mth.wrapDegrees(lastSpin - spin) * 10;
        lastSpin = spin;
        return Mth.sin((float) (ticks / 400)) * 25 + 20;
    }
}
