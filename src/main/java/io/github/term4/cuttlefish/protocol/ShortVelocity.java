package io.github.term4.cuttlefish.protocol;

/** 1.8's own velocity packet: shorts of 1/8000 block per tick. */
public record ShortVelocity(int entityId, double x, double y, double z) {

    public static ShortVelocity decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        return new ShortVelocity(in.varInt(), in.int16() / 8000.0, in.int16() / 8000.0, in.int16() / 8000.0);
    }
}
