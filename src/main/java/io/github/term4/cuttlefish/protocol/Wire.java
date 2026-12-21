package io.github.term4.cuttlefish.protocol;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** Minecraft's own encodings, without Minecraft, so both sides can be tested on the same bytes. */
public final class Wire {

    private Wire() {}

    public static final class Writer {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        public Writer varInt(int value) {
            while ((value & ~0x7F) != 0) {
                out.write(value & 0x7F | 0x80);
                value >>>= 7;
            }
            out.write(value);
            return this;
        }

        public Writer string(String value) {
            byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
            varInt(bytes.length);
            out.writeBytes(bytes);
            return this;
        }

        public Writer bool(boolean value) {
            out.write(value ? 1 : 0);
            return this;
        }

        public Writer float64(double value) {
            out.writeBytes(ByteBuffer.allocate(8).putDouble(value).array());
            return this;
        }

        public byte[] bytes() { return out.toByteArray(); }
    }

    public static final class Reader {
        private final ByteBuffer in;

        public Reader(byte[] data) { this.in = ByteBuffer.wrap(data); }

        public int varInt() {
            int value = 0;
            for (int shift = 0; shift < 35; shift += 7) {
                byte b = in.get();
                value |= (b & 0x7F) << shift;
                if (b >= 0) return value;
            }
            throw new IllegalArgumentException("varint too long");
        }

        /** A count of things that take at least a byte each. */
        public int count() {
            int n = varInt();
            if (n < 0 || n > in.remaining()) throw new IllegalArgumentException("count " + n);
            return n;
        }

        public String string() {
            byte[] bytes = new byte[count()];
            in.get(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }

        public boolean more() { return in.hasRemaining(); }

        public boolean bool() { return in.get() != 0; }

        public short int16() { return in.getShort(); }

        public float float32() { return in.getFloat(); }

        public double float64() { return in.getDouble(); }
    }
}
