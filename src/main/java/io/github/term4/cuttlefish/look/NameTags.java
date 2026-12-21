package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;

/** 1.8 name tags: drawn at 1.6/60 of a block per pixel, faint text through walls and while sneaking. */
public final class NameTags {

    /** Over modern's 0.025. */
    public static final float GROWTH = 0.016666668F * 1.6F / 0.025F;
    public static final int FAINT_TEXT = 0x20FFFFFF;

    private NameTags() {}

    public static boolean legacy() { return !Setting.NAME_TAGS.value().equals("modern"); }
}
