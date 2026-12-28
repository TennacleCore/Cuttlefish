package io.github.term4.cuttlefish.screen.ui;

import io.github.term4.cuttlefish.Setting;

/** The new style's colors: one accent the player picks, and a dark or glass panel. */
public final class Theme {

    private Theme() {}

    public static final int TEXT = 0xFFE6E9F0, MUTED = 0xFFA9B0BF, FAINT = 0xFF6C7385, ON_ACCENT = 0xFF0D1A1A, CHANGED = 0xFFF2B24C,
            DANGER = 0xFFF08A7F, LINE = 0xFF2A2F3B;

    public static boolean glass() { return Setting.GLASS.on(); }

    public static int accent() { return accent(Setting.ACCENT.value()); }

    public static int color(Setting setting, String option) { return setting == Setting.BACKGROUND ? background(option) : accent(option); }

    /** "#rrggbb", or -1. */
    public static int hex(String value) {
        if (!value.matches("#[0-9a-fA-F]{6}")) return -1;
        return 0xFF000000 | Integer.parseInt(value.substring(1), 16);
    }

    public static String hex(int color) { return String.format("#%06x", color & 0xFFFFFF); }

    public static int accent(String name) {
        if (hex(name) != -1) return hex(name);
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
    public static int server() {
        int a = accent(), r = a >> 16 & 0xFF, g = a >> 8 & 0xFF, b = a & 0xFF;
        return b > g && r > g ? 0xFFF2B24C : 0xFF9D7FF0;
    }

    /** In GUI units. */
    public static int radius() {
        return switch (Setting.CORNERS.value()) {
            case "square" -> 0;
            case "small" -> 3;
            case "large" -> 8;
            default -> 5;
        };
    }

    /** A little rounder than what it holds, so the corners read as round at the window's size. */
    public static int windowRadius() { return radius() == 0 ? 0 : radius() + 2; }

    public static int background(String name) {
        int color = hex(name);
        if (color != -1) return dim(color);
        return switch (name) {
            case "black" -> 0xFF0B0B0C;
            case "navy" -> 0xFF0D1427;
            case "plum" -> 0xFF1A1020;
            case "forest" -> 0xFF0E1A14;
            default -> 0xFF111419;
        };
    }

    // light text has to stay readable on it
    private static int dim(int color) {
        int r = color >> 16 & 0xFF, g = color >> 8 & 0xFF, b = color & 0xFF, top = Math.max(r, Math.max(g, b));
        if (top <= 0x30) return color;
        double by = 0x30 / (double) top;
        return 0xFF000000 | (int) (r * by) << 16 | (int) (g * by) << 8 | (int) (b * by);
    }

    private static int base() { return background(Setting.BACKGROUND.value()); }

    /** Toward white by {@code by}, keeping the hue; a negative {@code by} darkens. */
    static int lift(int color, double by) {
        int out = color & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int c = color >> shift & 0xFF;
            int v = by >= 0 ? (int) Math.round(c + (255 - c) * by) : (int) Math.round(c * (1 + by));
            out |= v << shift;
        }
        return out;
    }

    private static int panel(int color) { return fade(color, Setting.OPACITY.number()); }

    static int fade(int color, double by) { return (int) Math.round((color >>> 24) * by) << 24 | color & 0xFFFFFF; }

    private static int alpha(int color, int alpha) { return alpha << 24 | color & 0xFFFFFF; }

    public static int window() { return panel(glass() ? alpha(lift(base(), 0.01), 0xB0) : alpha(base(), 0xF2)); }

    public static int sidebar() { return panel(glass() ? alpha(lift(base(), -0.5), 0x50) : lift(base(), 0.016)); }

    public static int row() { return panel(glass() ? 0x20FFFFFF : lift(base(), 0.05)); }

    public static int rowHover() { return panel(glass() ? 0x30FFFFFF : lift(base(), 0.085)); }

    /** Behind a control's choices, and the info bar. */
    public static int well() { return panel(glass() ? 0x50000000 : lift(base(), -0.28)); }

    public static int edge() { return glass() ? 0x40FFFFFF : LINE; }

    /** The accent at a quarter strength over the row: a selected card. */
    /** A version's tag: the same on every screen. {@code custom}: the server's color, or -1. */
    public static int era(String era, int custom) {
        return switch (era) {
            case "modern" -> accent(Setting.ERA_MODERN.value());
            case "1.8" -> accent(Setting.ERA_1_8.value());
            case "1.7" -> accent(Setting.ERA_1_7.value());
            default -> custom >= 0 ? 0xFF000000 | custom : accent(Setting.ERA_OTHER.value());
        };
    }

    /** A picked choice's fill: a version's color, else 0 for the accent. */
    static int[] fills(java.util.List<String> options) {
        return options.stream().mapToInt(o -> switch (o) {
            case "modern", "1.8", "1.7", "custom" -> era(o, -1);
            default -> 0;
        }).toArray();
    }

    public static int tint() { return (accent() & 0x00FFFFFF) | 0x40000000; }

    /** The dropdown, solid whatever the opacity: it lies over rows. */
    public static int popup() { return glass() ? alpha(lift(base(), 0.04), 0xF0) : lift(base(), 0.03); }
}
