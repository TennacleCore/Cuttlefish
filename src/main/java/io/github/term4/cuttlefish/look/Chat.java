package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;

/** 1.8's chat: 28 above the bottom, 2 in from the left, with its scrollbar on the left and no message tags. */
public final class Chat {

    public static final int BOTTOM = 28;
    public static final float LEFT = 2;

    private Chat() {}

    public static boolean legacy() { return !Setting.CHAT.value().equals("modern"); }
}
