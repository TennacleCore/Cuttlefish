package io.github.term4.cuttlefish.legacy;

/** 1.8's lookup: it rounds down where newer versions round otherwise. */
public final class Sine {

    private static final float[] TABLE = new float[65536];

    static {
        for (int i = 0; i < TABLE.length; i++) TABLE[i] = (float) Math.sin(i * Math.PI * 2.0 / 65536.0);
    }

    private Sine() {}

    public static float sin(float radians) { return TABLE[(int) (radians * 10430.378F) & 65535]; }

    public static float cos(float radians) { return TABLE[(int) (radians * 10430.378F + 16384.0F) & 65535]; }
}
