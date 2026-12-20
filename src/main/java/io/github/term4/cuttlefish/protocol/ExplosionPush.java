package io.github.term4.cuttlefish.protocol;

/** What 1.8's explosion packet adds to your motion, in blocks per tick. */
public record ExplosionPush(float x, float y, float z) {

    public static ExplosionPush decode(byte[] data) {
        Wire.Reader in = new Wire.Reader(data);
        return new ExplosionPush(in.float32(), in.float32(), in.float32());
    }
}
