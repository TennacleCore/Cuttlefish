package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.term4.cuttlefish.Setting;

/** The player's own size and spot for the first-person item. */
public final class HandItem {

    private HandItem() {}

    /** Right is outward, so the left hand mirrors it. */
    public static void apply(PoseStack pose, boolean left) {
        float x = (float) Setting.ITEM_X.number(), y = (float) Setting.ITEM_Y.number(), z = (float) Setting.ITEM_Z.number();
        float scale = (float) Setting.ITEM_SCALE.number();
        if (x != 0 || y != 0 || z != 0) pose.translate(left ? -x : x, y, z);
        if (scale != 1) pose.scale(scale, scale, scale);
    }
}
