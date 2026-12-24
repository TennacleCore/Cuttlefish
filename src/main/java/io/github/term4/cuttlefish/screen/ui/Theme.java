package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;

/** The new style's colors: one accent the player picks, and a dark or glass panel. */
public final class Theme {

    private Theme() {}

    public static final int TEXT = 0xFFE6E9F0, MUTED = 0xFFA9B0BF, FAINT = 0xFF6C7385, ON_ACCENT = 0xFF0D1A1A, CHANGED = 0xFFF2B24C,
            DANGER = 0xFFF08A7F, LINE = 0xFF2A2F3B;

    public static boolean glass() { return Setting.GLASS.on(); }

    public static int accent() { return accent(Setting.ACCENT.value()); }

    public static int accent(String name) {
        return switch (name) {
            case "blue" -> 0xFF5B9BF5;
            case "purple" -> 0xFF9D7FF0;
            case "pink" -> 0xFFF07FB8;
            case "orange" -> 0xFFF2A04C;
            case "green" -> 0xFF5FCF6E;
            default -> 0xFF3FC9C1;
        };
    }

    /** What the server set: purple, or gold when the accent is purple. */
    public static int server() { return Setting.ACCENT.value().equals("purple") ? 0xFFF2B24C : 0xFF9D7FF0; }

    /** In GUI units. */
    public static int radius() {
        return switch (Setting.CORNERS.value()) {
            case "square" -> 0;
            case "small" -> 2;
            case "large" -> 7;
            default -> 4;
        };
    }

    private static int panel(int color) { return fade(color, Setting.OPACITY.number()); }

    static int fade(int color, double by) { return (int) Math.round((color >>> 24) * by) << 24 | color & 0xFFFFFF; }

    public static int window() { return panel(glass() ? 0xB0141820 : 0xF2111419); }

    public static int sidebar() { return panel(glass() ? 0x50080A0F : 0xFF151821); }

    public static int row() { return panel(glass() ? 0x20FFFFFF : 0xFF1D212B); }

    public static int rowHover() { return panel(glass() ? 0x30FFFFFF : 0xFF232A35); }

    /** Behind a control's choices, and the info bar. */
    public static int well() { return panel(glass() ? 0x50000000 : 0xFF0C0E13); }

    public static int edge() { return glass() ? 0x40FFFFFF : LINE; }

    /** The accent at a quarter strength over the row: a selected card. */
    public static int tint() { return (accent() & 0x00FFFFFF) | 0x40000000; }

    /** The dropdown, solid whatever the opacity: it lies over rows. */
    public static int popup() { return glass() ? 0xF01A1E27 : 0xFF181B23; }
}
