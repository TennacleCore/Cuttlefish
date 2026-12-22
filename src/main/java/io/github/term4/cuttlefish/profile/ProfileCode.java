package io.github.term4.cuttlefish.profile;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import org.jspecify.annotations.Nullable;

/** Looks as text to paste anywhere: {@code cf1:} and the deflated {@code id=value} lines, base64url; {@code #name=} names it. */
public final class ProfileCode {

    private static final String PREFIX = "cf1:";
    private static final int MAX = 1 << 16;

    // a client from before reads it as a setting it doesn't have, and skips it
    private static final String NAME = "#name";

    private ProfileCode() {}

    public record Shared(@Nullable String name, Map<String, String> looks) {}

    public static String encode(Map<String, String> looks) { return encode(null, looks); }

    public static String encode(@Nullable String name, Map<String, String> looks) {
        StringBuilder lines = new StringBuilder();
        if (name != null && !name.isBlank()) lines.append(NAME).append('=').append(name.replaceAll("[\\r\\n]", " ").strip()).append('\n');
        looks.forEach((id, value) -> lines.append(id).append('=').append(value).append('\n'));
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        deflater.setInput(lines.toString().getBytes(StandardCharsets.UTF_8));
        deflater.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[512];
        while (!deflater.finished()) out.write(buf, 0, deflater.deflate(buf));
        deflater.end();
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    /** Null when it isn't one. */
    public static @Nullable Shared decode(String code) {
        code = code.strip();
        if (!code.startsWith(PREFIX)) return null;
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(Base64.getUrlDecoder().decode(code.substring(PREFIX.length())));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[512];
            while (!inflater.finished()) {
                int n = inflater.inflate(buf);
                if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) return null;
                out.write(buf, 0, n);
                if (out.size() > MAX) return null;
            }
            String name = null;
            Map<String, String> looks = new LinkedHashMap<>();
            for (String line : out.toString(StandardCharsets.UTF_8).split("\n")) {
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String id = line.substring(0, eq), value = line.substring(eq + 1);
                if (id.equals(NAME)) name = value.isBlank() ? null : value;
                else if (!id.startsWith("#")) looks.put(id, value);
            }
            return new Shared(name, looks);
        } catch (IllegalArgumentException | DataFormatException e) {
            return null;
        } finally {
            inflater.end();
        }
    }
}
