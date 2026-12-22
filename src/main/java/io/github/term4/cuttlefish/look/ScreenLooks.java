package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;

/** 1.8's tooltips, slot hover, buttons and lists; 1.7's debug screen and centered lists. */
public final class ScreenLooks {

    public static final int TOOLTIP = 0xF0100010, TOOLTIP_TOP = 0x505000FF, TOOLTIP_BOTTOM = 0x5028007F;
    public static final int SLOT_HOVER = 0x80FFFFFF;
    public static final int LIST_EDGE = 4;
    public static final int BUTTON = 0xE0E0E0, BUTTON_HOVER = 0xFFFFA0, BUTTON_OFF = 0xA0A0A0;

    private ScreenLooks() {}

    public interface CenteredList {
        boolean cuttlefish$centers();
    }

    public static boolean flatDebug() { return Setting.DEBUG_SCREEN.value().equals("1.7"); }

    public static boolean legacyTooltips() { return !Setting.TOOLTIPS.value().equals("modern"); }

    public static boolean legacySlots() { return !Setting.SLOT_HOVER.value().equals("modern"); }

    public static boolean legacyWidgets() { return !Setting.WIDGETS.value().equals("modern"); }

    public static boolean centeredLists() { return Setting.WIDGETS.value().equals("1.7"); }

    public static int buttonColor(boolean active, boolean hovered) { return !active ? BUTTON_OFF : hovered ? BUTTON_HOVER : BUTTON; }
}
